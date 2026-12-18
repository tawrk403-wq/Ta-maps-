package com.example.data.provider

import android.content.Context
import android.util.Log
import com.example.data.local.DownloadQuality
import com.example.data.local.DownloadStatus
import com.example.data.local.OfflinePackageDao
import com.example.data.local.OfflinePackageEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.maplibre.android.MapLibre
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.offline.OfflineManager
import org.maplibre.android.offline.OfflineRegion
import org.maplibre.android.offline.OfflineRegionError
import org.maplibre.android.offline.OfflineRegionStatus
import org.maplibre.android.offline.OfflineTilePyramidRegionDefinition
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "OfflineMapManager"
private const val OFFLINE_STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"

class OfflineMapManager(
    context: Context,
    private val packageDao: OfflinePackageDao,
    private val scope: CoroutineScope,
) {
    private val appContext = context.applicationContext
    private val activeRegions = ConcurrentHashMap<String, OfflineRegion>()

    private fun getManager(): OfflineManager {
        MapLibre.getInstance(appContext)
        return OfflineManager.getInstance(appContext)
    }

    fun startDownload(
        pkg: OfflinePackageEntity,
        quality: DownloadQuality,
        onError: (String) -> Unit,
    ) {
        scope.launch(Dispatchers.Main) {
            try {
                val manager = getManager()
                val bounds = LatLngBounds.Builder()
                    .include(LatLng(pkg.maxLat, pkg.maxLon))
                    .include(LatLng(pkg.minLat, pkg.minLon))
                    .build()
                val pixelRatio = appContext.resources.displayMetrics.density
                val minZoom = 5.0
                val maxZoom = when {
                    pkg.packageId == "pk_national" -> minOf(quality.maxZoom, 9.0)
                    else -> quality.maxZoom
                }
                val definition = OfflineTilePyramidRegionDefinition(
                    OFFLINE_STYLE_URL,
                    bounds,
                    minZoom,
                    maxZoom,
                    pixelRatio
                )
                val metadata = pkg.packageId.toByteArray(Charsets.UTF_8)

                scope.launch(Dispatchers.IO) {
                    packageDao.upsert(
                        pkg.copy(
                            status = DownloadStatus.DOWNLOADING.name,
                            quality = quality.name,
                            progress = 0.02f,
                        )
                    )
                }

                manager.createOfflineRegion(
                    definition,
                    metadata,
                    object : OfflineManager.CreateOfflineRegionCallback {
                        override fun onCreate(offlineRegion: OfflineRegion) {
                            activeRegions[pkg.packageId] = offlineRegion
                            attachObserver(pkg, quality, offlineRegion, onError)
                            offlineRegion.setDownloadState(OfflineRegion.STATE_ACTIVE)
                        }

                        override fun onError(error: String) {
                            Log.e(TAG, "createOfflineRegion error: $error")
                            scope.launch(Dispatchers.IO) {
                                packageDao.upsert(pkg.copy(status = DownloadStatus.ERROR.name))
                            }
                            onError("Offline map creation failed: $error")
                        }
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start offline download", e)
                scope.launch(Dispatchers.IO) {
                    packageDao.upsert(pkg.copy(status = DownloadStatus.ERROR.name))
                }
                onError(e.localizedMessage ?: "Failed to start offline download.")
            }
        }
    }

    private fun attachObserver(
        pkg: OfflinePackageEntity,
        quality: DownloadQuality,
        region: OfflineRegion,
        onError: (String) -> Unit,
    ) {
        region.setObserver(object : OfflineRegion.OfflineRegionObserver {
            override fun onStatusChanged(status: OfflineRegionStatus) {
                val required = status.requiredResourceCount.coerceAtLeast(1L)
                val pct = (status.completedResourceCount.toFloat() / required.toFloat()).coerceIn(0f, 1f)
                val completed = status.isComplete
                scope.launch(Dispatchers.IO) {
                    val current = packageDao.getById(pkg.packageId) ?: pkg
                    val nextStatus = when {
                        completed -> DownloadStatus.COMPLETED.name
                        status.downloadState == OfflineRegion.STATE_INACTIVE -> DownloadStatus.PAUSED.name
                        else -> DownloadStatus.DOWNLOADING.name
                    }
                    packageDao.upsert(
                        current.copy(
                            maplibreRegionId = region.id,
                            downloadedBytes = status.completedResourceSize,
                            progress = if (completed) 1f else pct,
                            status = nextStatus,
                            quality = quality.name,
                            version = current.latestVersion,
                            updatedAtMillis = System.currentTimeMillis(),
                        )
                    )
                }
                if (completed) {
                    region.setDownloadState(OfflineRegion.STATE_INACTIVE)
                }
            }

            override fun onError(error: OfflineRegionError) {
                Log.e(TAG, "OfflineRegionError: ${error.reason} - ${error.message}")
                scope.launch(Dispatchers.IO) {
                    val current = packageDao.getById(pkg.packageId) ?: pkg
                    packageDao.upsert(current.copy(status = DownloadStatus.ERROR.name))
                }
                onError("Download error: ${error.message}")
            }

            override fun mapboxTileCountLimitExceeded(limit: Long) {
                Log.w(TAG, "Tile count limit exceeded: $limit")
                region.setDownloadState(OfflineRegion.STATE_INACTIVE)
                scope.launch(Dispatchers.IO) {
                    val current = packageDao.getById(pkg.packageId) ?: pkg
                    packageDao.upsert(current.copy(status = DownloadStatus.PAUSED.name))
                }
                onError("Tile limit reached ($limit tiles). Try Standard quality or smaller region.")
            }
        })
    }

    fun pauseDownload(pkg: OfflinePackageEntity) {
        scope.launch(Dispatchers.Main) {
            activeRegions[pkg.packageId]?.setDownloadState(OfflineRegion.STATE_INACTIVE)
            scope.launch(Dispatchers.IO) {
                packageDao.upsert(pkg.copy(status = DownloadStatus.PAUSED.name))
            }
        }
    }

    fun resumeDownload(pkg: OfflinePackageEntity, onError: (String) -> Unit) {
        scope.launch(Dispatchers.Main) {
            val cachedRegion = activeRegions[pkg.packageId]
            if (cachedRegion != null) {
                val quality = DownloadQuality.entries.firstOrNull { it.name == pkg.quality } ?: DownloadQuality.STANDARD
                attachObserver(pkg, quality, cachedRegion, onError)
                cachedRegion.setDownloadState(OfflineRegion.STATE_ACTIVE)
                scope.launch(Dispatchers.IO) {
                    packageDao.upsert(pkg.copy(status = DownloadStatus.DOWNLOADING.name))
                }
                return@launch
            }
            val manager = getManager()
            manager.listOfflineRegions(object : OfflineManager.ListOfflineRegionsCallback {
                override fun onList(offlineRegions: Array<OfflineRegion>?) {
                    val found = offlineRegions?.firstOrNull { it.id == pkg.maplibreRegionId }
                    if (found != null) {
                        activeRegions[pkg.packageId] = found
                        val quality = DownloadQuality.entries.firstOrNull { it.name == pkg.quality } ?: DownloadQuality.STANDARD
                        attachObserver(pkg, quality, found, onError)
                        found.setDownloadState(OfflineRegion.STATE_ACTIVE)
                        scope.launch(Dispatchers.IO) {
                            packageDao.upsert(pkg.copy(status = DownloadStatus.DOWNLOADING.name))
                        }
                    } else {
                        val quality = DownloadQuality.entries.firstOrNull { it.name == pkg.quality } ?: DownloadQuality.STANDARD
                        startDownload(pkg, quality, onError)
                    }
                }

                override fun onError(error: String) {
                    onError("Unable to resume region: $error")
                }
            })
        }
    }

    fun deleteDownload(pkg: OfflinePackageEntity, onDone: () -> Unit = {}) {
        scope.launch(Dispatchers.Main) {
            val region = activeRegions.remove(pkg.packageId)
            if (region != null) {
                region.delete(object : OfflineRegion.OfflineRegionDeleteCallback {
                    override fun onDelete() {
                        resetLocalRow(pkg, onDone)
                    }

                    override fun onError(error: String) {
                        Log.w(TAG, "Region delete error: $error")
                        resetLocalRow(pkg, onDone)
                    }
                })
            } else if (pkg.maplibreRegionId > 0L) {
                getManager().listOfflineRegions(object : OfflineManager.ListOfflineRegionsCallback {
                    override fun onList(offlineRegions: Array<OfflineRegion>?) {
                        val found = offlineRegions?.firstOrNull { it.id == pkg.maplibreRegionId }
                        if (found != null) {
                            found.delete(object : OfflineRegion.OfflineRegionDeleteCallback {
                                override fun onDelete() = resetLocalRow(pkg, onDone)
                                override fun onError(error: String) = resetLocalRow(pkg, onDone)
                            })
                        } else {
                            resetLocalRow(pkg, onDone)
                        }
                    }

                    override fun onError(error: String) = resetLocalRow(pkg, onDone)
                })
            } else {
                resetLocalRow(pkg, onDone)
            }
        }
    }

    private fun resetLocalRow(pkg: OfflinePackageEntity, onDone: () -> Unit) {
        scope.launch(Dispatchers.IO) {
            packageDao.upsert(
                pkg.copy(
                    status = DownloadStatus.NOT_DOWNLOADED.name,
                    downloadedBytes = 0L,
                    progress = 0f,
                    maplibreRegionId = -1L,
                    updatedAtMillis = 0L,
                )
            )
            onDone()
        }
    }
}
