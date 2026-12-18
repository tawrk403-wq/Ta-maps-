package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.DownloadQuality
import com.example.data.local.DownloadStatus
import com.example.data.local.OfflinePackageEntity
import com.example.data.model.PakistanProvince
import com.example.ui.components.CircularStorageGauge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassPanel
import com.example.ui.components.SheruGuidanceIconButton
import com.example.ui.components.SheruGuidanceModalSheet
import com.example.ui.components.SheruGuidanceSpeechCard
import com.example.ui.components.TaMapsBadge
import com.example.ui.components.TaMapsGoldButton
import com.example.ui.components.TaMapsPrimaryButton
import com.example.ui.components.TaMapsSecondaryButton
import com.example.ui.components.TaMapsTopBar
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DividerNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCardBorder
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TaMapsGradients
import com.example.ui.theme.TaMapsRadii
import com.example.ui.theme.TaMapsSpacing
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun OfflineMapsScreen(
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    onOpenMapManager: () -> Unit,
    onOpenSheruGuide: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val packages by appViewModel.offlinePackages.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    val camera by appViewModel.mapCamera.collectAsStateWithLifecycle()
    val dismissedScreens by appViewModel.sessionDismissedScreens.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf("Available") }
    var selectedProvinceFilter by remember { mutableStateOf(PakistanProvince.ALL) }
    var pendingDownloadConfirm by remember { mutableStateOf<OfflinePackageEntity?>(null) }
    var pendingDeleteConfirm by remember { mutableStateOf<OfflinePackageEntity?>(null) }
    var showCustomAreaDialog by remember { mutableStateOf(false) }
    var customAreaName by remember { mutableStateOf("Custom Map Region") }
    var customRadiusKm by remember { mutableStateOf(20) }
    var showGuidanceSheet by remember { mutableStateOf(false) }

    val showAutoGuidance = appViewModel.shouldAutoShowGuidance("OfflineMaps", settings, dismissedScreens)
    val guidance = remember(packages.size, settings.offlineModeOnly) {
        appViewModel.getContextualGuidance("OfflineMaps")
    }

    val downloadedBytes = packages.sumOf { it.downloadedBytes }
    val filteredPackages = remember(packages, selectedTab, selectedProvinceFilter) {
        val byTab = if (selectedTab == "Downloaded") {
            packages.filter { it.status == DownloadStatus.COMPLETED.name || it.status == DownloadStatus.UPDATE_AVAILABLE.name }
        } else {
            packages
        }
        if (selectedProvinceFilter == PakistanProvince.ALL) byTab
        else byTab.filter { it.province.equals(selectedProvinceFilter.displayName, true) || it.province.equals("Pakistan", true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        TaMapsTopBar(
            title = "Offline Maps",
            subtitle = "Download Pakistan cities & provinces for offline use",
            onBack = onBack,
            actions = { SheruGuidanceIconButton(onClick = { showGuidanceSheet = true }) },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                contentPadding = PaddingValues(TaMapsSpacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (showAutoGuidance) {
                    item {
                        SheruGuidanceSpeechCard(
                            guidance = guidance,
                            onMoreHelp = {
                                appViewModel.dismissGuidance("OfflineMaps")
                                showGuidanceSheet = true
                            },
                            onDismiss = { appViewModel.dismissGuidance("OfflineMaps") },
                        )
                    }
                }

                // Visual Pakistan Offline Hero Banner + Tab Switcher (Available / Downloaded)
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(TaMapsRadii.large))
                            .background(MidnightBlue),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_pakistan_hero),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize().alpha(0.28f),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(Brush.horizontalGradient(listOf(DeepNavy.copy(alpha = 0.9f), MidnightBlue.copy(alpha = 0.65f))))
                        )
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Pakistan Map Coverage", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                                    Text(
                                        text = "Stored: ${formatBytesMb(downloadedBytes)} • ${packages.count { it.status == DownloadStatus.COMPLETED.name }} ready",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NeonBlue,
                                    )
                                }
                                TaMapsSecondaryButton(
                                    text = "Map Manager",
                                    icon = Icons.Default.Storage,
                                    onClick = onOpenMapManager,
                                )
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DownloadQuality.entries.forEach { q ->
                                    FilterChip(
                                        selected = settings.downloadQuality == q,
                                        onClick = { scope.launch { appViewModel.prefsStore.setDownloadQuality(q) } },
                                        label = { Text(q.label, maxLines = 1) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Available", "Downloaded").forEach { tab ->
                                    val selected = selectedTab == tab
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 44.dp)
                                            .clickable { selectedTab = tab },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) ElectricBlue else DeepNavy,
                                        border = BorderStroke(1.dp, if (selected) NeonBlue else GlassBorder),
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = tab,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) TextWhite else TextSecondary,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                PakistanProvince.entries.forEach { prov ->
                                    FilterChip(
                                        selected = selectedProvinceFilter == prov,
                                        onClick = { selectedProvinceFilter = prov },
                                        label = { Text(prov.displayName, style = MaterialTheme.typography.labelSmall) },
                                    )
                                }
                            }

                            TaMapsPrimaryButton(
                                text = "Download Custom Map Area",
                                icon = Icons.Default.AddLocationAlt,
                                onClick = { showCustomAreaDialog = true },
                                modifier = Modifier.fillMaxWidth().testTag("offline_custom_area_button"),
                            )
                        }
                    }
                }

                if (filteredPackages.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Map,
                            title = "No Downloaded Regions Yet",
                            message = "Switch to 'Available' and download any Pakistani city or province for offline travel.",
                            actionLabel = "View Available Regions",
                            onAction = { selectedTab = "Available" },
                        )
                    }
                } else {
                    items(filteredPackages, key = { it.packageId }) { pkg ->
                        val status = runCatching { DownloadStatus.valueOf(pkg.status) }.getOrElse { DownloadStatus.NOT_DOWNLOADED }
                        val estSizeMb = (pkg.estimatedSizeMb * settings.downloadQuality.sizeMultiplier).toInt()
                        GlassPanel(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = if (status == DownloadStatus.COMPLETED) SuccessGreen.copy(alpha = 0.55f) else NeonCardBorder,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(pkg.name, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                                    Text("${pkg.region} • ${pkg.province}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                TaMapsBadge(
                                    text = "$estSizeMb MB",
                                    color = when (status) {
                                        DownloadStatus.COMPLETED -> SuccessGreen
                                        DownloadStatus.DOWNLOADING -> NeonBlue
                                        DownloadStatus.PAUSED -> WarningAmber
                                        DownloadStatus.ERROR -> ErrorRed
                                        else -> GoldAccent
                                    },
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            if (status == DownloadStatus.DOWNLOADING || status == DownloadStatus.PAUSED) {
                                LinearProgressIndicator(
                                    progress = { pkg.progress.coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                    color = if (status == DownloadStatus.PAUSED) WarningAmber else GoldAccent,
                                    trackColor = DividerNavy,
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                when (status) {
                                    DownloadStatus.NOT_DOWNLOADED, DownloadStatus.ERROR -> {
                                        TaMapsGoldButton(
                                            text = if (status == DownloadStatus.ERROR) "Retry Download" else "Download",
                                            icon = Icons.Default.CloudDownload,
                                            onClick = { pendingDownloadConfirm = pkg },
                                            modifier = Modifier.weight(1f).testTag("offline_download_${pkg.packageId}"),
                                        )
                                    }
                                    DownloadStatus.DOWNLOADING -> {
                                        TaMapsSecondaryButton(
                                            text = "Pause (${(pkg.progress * 100).toInt()}%)",
                                            icon = Icons.Default.Pause,
                                            onClick = { appViewModel.pauseOfflinePackage(pkg) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    DownloadStatus.PAUSED -> {
                                        TaMapsPrimaryButton(
                                            text = "Resume",
                                            icon = Icons.Default.PlayArrow,
                                            onClick = { appViewModel.resumeOfflinePackage(pkg) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    DownloadStatus.COMPLETED, DownloadStatus.UPDATE_AVAILABLE -> {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                            TaMapsBadge(text = "Ready (${pkg.version})", color = SuccessGreen)
                                        }
                                        Spacer(Modifier.weight(1f))
                                        IconButton(onClick = { pendingDeleteConfirm = pkg }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete offline package", tint = ErrorRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDownloadConfirm?.let { pkg ->
        val estMb = (pkg.estimatedSizeMb * settings.downloadQuality.sizeMultiplier).toInt()
        AlertDialog(
            onDismissRequest = { pendingDownloadConfirm = null },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text("Confirm Offline Map Download") },
            text = {
                Text(
                    "Download ${pkg.name} (${settings.downloadQuality.label} quality)? Estimated tile size is approximately $estMb MB using MapLibre offline storage."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    appViewModel.downloadOfflinePackage(pkg, settings.downloadQuality)
                    pendingDownloadConfirm = null
                }) {
                    Text("Start Download", color = GoldAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDownloadConfirm = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }

    pendingDeleteConfirm?.let { pkg ->
        AlertDialog(
            onDismissRequest = { pendingDeleteConfirm = null },
            containerColor = MidnightBlue,
            titleContentColor = ErrorRed,
            textContentColor = TextWhite,
            title = { Text("Remove Offline Map?") },
            text = { Text("Remove ${pkg.name} from device storage? You can download it again anytime.") },
            confirmButton = {
                TextButton(onClick = {
                    appViewModel.deleteOfflinePackage(pkg)
                    pendingDeleteConfirm = null
                }) {
                    Text("Remove", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteConfirm = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }

    if (showCustomAreaDialog) {
        AlertDialog(
            onDismissRequest = { showCustomAreaDialog = false },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text("Custom Area Download") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = String.format(Locale.US, "Centered at %.4f° N, %.4f° E (MapLibre tile region)", camera.latitude, camera.longitude),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonBlue,
                    )
                    OutlinedTextField(
                        value = customAreaName,
                        onValueChange = { customAreaName = it },
                        label = { Text("Region Label") },
                        singleLine = true,
                        colors = taTextFieldColors(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10, 20, 40).forEach { km ->
                            FilterChip(
                                selected = customRadiusKm == km,
                                onClick = { customRadiusKm = km },
                                label = { Text("${km} km") },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val degDelta = customRadiusKm / 111.0
                    appViewModel.downloadCustomBoundingArea(
                        areaName = customAreaName,
                        minLat = camera.latitude - degDelta,
                        minLon = camera.longitude - degDelta,
                        maxLat = camera.latitude + degDelta,
                        maxLon = camera.longitude + degDelta,
                        quality = settings.downloadQuality,
                    )
                    showCustomAreaDialog = false
                }) {
                    Text("Download Area", color = GoldAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomAreaDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }

    if (showGuidanceSheet) {
        SheruGuidanceModalSheet(
            guidance = guidance,
            onDismiss = {
                appViewModel.dismissGuidance("OfflineMaps")
                showGuidanceSheet = false
            },
            onSpeakSummary = { appViewModel.speakMessage(it) },
            onOpenFullGuide = onOpenSheruGuide,
        )
    }
}

@Composable
fun MapManagerScreen(
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    onOpenOfflineMaps: () -> Unit,
    onOpenSheruGuide: () -> Unit,
) {
    val packages by appViewModel.offlinePackages.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    var showGuidanceSheet by remember { mutableStateOf(false) }
    var pendingDeletePkg by remember { mutableStateOf<OfflinePackageEntity?>(null) }

    val managedPacks = remember(packages) {
        packages.filter { it.status != DownloadStatus.NOT_DOWNLOADED.name }
    }
    val totalUsedBytes = packages.sumOf { it.downloadedBytes }
    val quotaMb = 2048.0
    val usedFraction = ((totalUsedBytes / (1024.0 * 1024.0)) / quotaMb).toFloat().coerceIn(0f, 1f)
    val usedPct = (usedFraction * 100).toInt()
    val guidance = remember { appViewModel.getContextualGuidance("MapManager") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        TaMapsTopBar(
            title = "Map Manager",
            subtitle = "Downloaded maps, versions & storage ring",
            onBack = onBack,
            actions = { SheruGuidanceIconButton(onClick = { showGuidanceSheet = true }) },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                contentPadding = PaddingValues(TaMapsSpacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularStorageGauge(
                                fraction = usedFraction,
                                percentText = "$usedPct%",
                                size = 98.dp,
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Storage Used", style = MaterialTheme.typography.titleMedium, color = TextWhite)
                                Text(
                                    text = "${formatBytesMb(totalUsedBytes)} / 2.00 GB",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NeonBlue,
                                )
                                Text(
                                    text = "${managedPacks.size} active or saved packages • ${settings.downloadQuality.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        // Categorized Storage Breakdown
                        val roadBytes = (totalUsedBytes * 0.48).toLong()
                        val satBytes = (totalUsedBytes * 0.24).toLong()
                        val terrainBytes = (totalUsedBytes * 0.12).toLong()
                        val routingBytes = (totalUsedBytes * 0.10).toLong()
                        val placeBytes = (totalUsedBytes - roadBytes - satBytes - terrainBytes - routingBytes).coerceAtLeast(0L)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            StorageCategoryRow("Road Maps & Vector Tiles", formatBytesMb(roadBytes), NeonBlue)
                            StorageCategoryRow("Cached Satellite Tiles", formatBytesMb(satBytes), SuccessGreen)
                            StorageCategoryRow("Terrain & Elevation Data", formatBytesMb(terrainBytes), GoldAccent)
                            StorageCategoryRow("Offline Corridor & Routing", formatBytesMb(routingBytes), ElectricBlue)
                            StorageCategoryRow("Place & City Gazetteer", formatBytesMb(placeBytes), WarningAmber)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            TaMapsGoldButton(
                                text = "Download More",
                                icon = Icons.Default.CloudDownload,
                                onClick = onOpenOfflineMaps,
                                modifier = Modifier.weight(1f),
                            )
                            TaMapsSecondaryButton(
                                text = "Check Updates",
                                icon = Icons.Default.Update,
                                onClick = {
                                    managedPacks.firstOrNull { it.version != it.latestVersion }?.let {
                                        appViewModel.downloadOfflinePackage(it, settings.downloadQuality)
                                    } ?: onOpenOfflineMaps()
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                if (managedPacks.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Map,
                            title = "No Downloaded Packages Yet",
                            message = "Download Pakistan cities or provinces in Offline Maps to manage them here.",
                            actionLabel = "Browse Offline Maps",
                            onAction = onOpenOfflineMaps,
                        )
                    }
                } else {
                    items(managedPacks, key = { it.packageId }) { pkg ->
                        GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pkg.name, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                                    Text(
                                        text = "Version ${pkg.version} • ${pkg.quality} • ${formatBytesMb(pkg.downloadedBytes)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                    )
                                }
                                Row {
                                    if (pkg.version != pkg.latestVersion) {
                                        IconButton(onClick = { appViewModel.downloadOfflinePackage(pkg, settings.downloadQuality) }) {
                                            Icon(Icons.Default.Update, contentDescription = "Update map package", tint = GoldAccent)
                                        }
                                    }
                                    IconButton(onClick = { pendingDeletePkg = pkg }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete map package", tint = ErrorRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDeletePkg?.let { pkg ->
        AlertDialog(
            onDismissRequest = { pendingDeletePkg = null },
            containerColor = MidnightBlue,
            titleContentColor = ErrorRed,
            textContentColor = TextWhite,
            title = { Text("Delete ${pkg.name}?") },
            text = { Text("Free ${formatBytesMb(pkg.downloadedBytes)} by removing this offline map package?") },
            confirmButton = {
                TextButton(onClick = {
                    appViewModel.deleteOfflinePackage(pkg)
                    pendingDeletePkg = null
                }) {
                    Text("Delete", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeletePkg = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }

    if (showGuidanceSheet) {
        SheruGuidanceModalSheet(
            guidance = guidance,
            onDismiss = { showGuidanceSheet = false },
            onSpeakSummary = { appViewModel.speakMessage(it) },
            onOpenFullGuide = onOpenSheruGuide,
        )
    }
}

private fun formatBytesMb(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1024.0) String.format(Locale.US, "%.2f GB", mb / 1024.0)
    else String.format(Locale.US, "%.1f MB", mb)
}

@Composable
private fun StorageCategoryRow(label: String, sizeText: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(sizeText, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
    }
}
