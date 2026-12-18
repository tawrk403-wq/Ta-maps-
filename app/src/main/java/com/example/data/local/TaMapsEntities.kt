package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DownloadStatus {
    NOT_DOWNLOADED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    UPDATE_AVAILABLE,
    ERROR
}

enum class DownloadQuality(val label: String, val maxZoom: Double, val sizeMultiplier: Double) {
    STANDARD("Standard", 12.0, 1.0),
    HD("HD", 14.0, 1.65),
    ULTRA("Ultra HD", 15.5, 2.5)
}

@Entity(tableName = "offline_packages")
data class OfflinePackageEntity(
    @PrimaryKey val packageId: String,
    val name: String,
    val region: String,
    val province: String,
    val estimatedSizeMb: Int,
    val downloadedBytes: Long = 0L,
    val progress: Float = 0f,
    val status: String = DownloadStatus.NOT_DOWNLOADED.name,
    val quality: String = DownloadQuality.STANDARD.name,
    val version: String = "2026.12",
    val latestVersion: String = "2026.12",
    val maplibreRegionId: Long = -1L,
    val minLat: Double,
    val minLon: Double,
    val maxLat: Double,
    val maxLon: Double,
    val hasOfflineRouting: Boolean = true,
    val hasSatelliteCache: Boolean = false,
    val updatedAtMillis: Long = 0L,
)

@Entity(tableName = "offline_places")
data class OfflinePlaceEntity(
    @PrimaryKey val placeId: String,
    val name: String,
    val address: String,
    val category: String,
    val province: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val description: String,
    val packageId: String,
)

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val locationKey: String,
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val temperatureC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val weatherCode: Int,
    val conditionLabel: String,
    val forecastJson: String,
    val lastUpdatedMillis: Long,
)

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val query: String,
    val provinceFilter: String = "All Pakistan",
    val timestampMillis: Long = System.currentTimeMillis(),
)
