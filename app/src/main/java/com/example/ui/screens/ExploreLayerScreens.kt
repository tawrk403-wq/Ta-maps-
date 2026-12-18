package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SatelliteAlt
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DownloadQuality
import com.example.data.model.MapLayerMode
import com.example.data.model.PlaceItem
import com.example.data.model.PoiCategory
import com.example.data.provider.MapStyleProvider
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassPanel
import com.example.ui.components.SheruGuidanceIconButton
import com.example.ui.components.SheruGuidanceModalSheet
import com.example.ui.components.SheruGuidanceSpeechCard
import com.example.ui.components.TaMapsBadge
import com.example.ui.components.TaMapsGoldButton
import com.example.ui.components.TaMapsLibreMapView
import com.example.ui.components.TaMapsPrimaryButton
import com.example.ui.components.TaMapsSecondaryButton
import com.example.ui.components.TaMapsTopBar
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassNavy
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
import com.example.ui.viewmodel.haversineMeters
import java.util.Locale

@Composable
fun MapTypesScreen(
    appViewModel: AppViewModel,
    onBack: (() -> Unit)?,
    onOpenSatellite: () -> Unit,
    onOpen3D: () -> Unit,
    onOpenNearby: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenTraffic: () -> Unit,
    onOpenOfflineMaps: () -> Unit,
    onOpenSheruGuide: () -> Unit,
) {
    val activeLayer by appViewModel.activeLayer.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    val dismissedScreens by appViewModel.sessionDismissedScreens.collectAsStateWithLifecycle()
    var showGuidanceSheet by remember { mutableStateOf(false) }

    val showAutoGuidance = appViewModel.shouldAutoShowGuidance("MapTypes", settings, dismissedScreens)
    val guidance = remember { appViewModel.getContextualGuidance("MapTypes") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        TaMapsTopBar(
            title = "Explore & Map Types",
            subtitle = "Switch map styles, aerial views & Pakistan tools",
            onBack = onBack,
            actions = { SheruGuidanceIconButton(onClick = { showGuidanceSheet = true }) },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(TaMapsSpacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (showAutoGuidance) {
                    SheruGuidanceSpeechCard(
                        guidance = guidance,
                        onMoreHelp = {
                            appViewModel.dismissGuidance("MapTypes")
                            showGuidanceSheet = true
                        },
                        onDismiss = { appViewModel.dismissGuidance("MapTypes") },
                    )
                }

                Text("Map Style & Perspective", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                MapLayerMode.entries.forEach { mode ->
                    val selected = activeLayer == mode
                    val icon = when (mode) {
                        MapLayerMode.STANDARD -> Icons.Default.Map
                        MapLayerMode.SATELLITE -> Icons.Default.SatelliteAlt
                        MapLayerMode.HYBRID -> Icons.Default.Layers
                        MapLayerMode.TERRAIN -> Icons.Default.Terrain
                        MapLayerMode.MAP_3D -> Icons.Default.ViewInAr
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("map_type_card_${mode.key}")
                            .clickable {
                                appViewModel.setMapLayer(mode)
                                if (mode == MapLayerMode.SATELLITE) onOpenSatellite()
                                else if (mode == MapLayerMode.MAP_3D) onOpen3D()
                            },
                        shape = RoundedCornerShape(TaMapsRadii.medium),
                        color = if (selected) ElectricBlue.copy(alpha = 0.24f) else MidnightBlue,
                        border = BorderStroke(1.3.dp, if (selected) GoldAccent else NeonCardBorder.copy(alpha = 0.4f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) GoldAccent.copy(alpha = 0.18f) else DeepNavy),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(icon, contentDescription = null, tint = if (selected) GoldAccent else NeonBlue, modifier = Modifier.size(24.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mode.label, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                                Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            if (selected) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = SuccessGreen)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Text("Explore Features", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ExploreToolTile("Satellite View", Icons.Default.SatelliteAlt, NeonBlue, onOpenSatellite, Modifier.weight(1f))
                    ExploreToolTile("3D View", Icons.Default.ViewInAr, GoldAccent, onOpen3D, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ExploreToolTile("Nearby Places", Icons.Default.Place, SuccessGreen, onOpenNearby, Modifier.weight(1f))
                    ExploreToolTile("Offline Maps", Icons.Default.CloudDownload, ElectricBlue, onOpenOfflineMaps, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ExploreToolTile("Weather", Icons.Default.WbSunny, GoldAccent, onOpenWeather, Modifier.weight(1f))
                    ExploreToolTile("Road Traffic", Icons.Default.Traffic, WarningAmber, onOpenTraffic, Modifier.weight(1f))
                }
            }
        }
    }

    if (showGuidanceSheet) {
        SheruGuidanceModalSheet(
            guidance = guidance,
            onDismiss = {
                appViewModel.dismissGuidance("MapTypes")
                showGuidanceSheet = false
            },
            onSpeakSummary = { appViewModel.speakMessage(it) },
            onOpenFullGuide = onOpenSheruGuide,
        )
    }
}

@Composable
private fun ExploreToolTile(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassPanel(
        modifier = modifier
            .defaultMinSize(minHeight = 96.dp)
            .clickable(onClick = onClick),
        borderColor = tint.copy(alpha = 0.5f),
        contentPadding = 14.dp,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = TextWhite,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SatelliteScreen(
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    onOpenOfflineMaps: () -> Unit,
    onOpenSheruGuide: () -> Unit,
) {
    val camera by appViewModel.mapCamera.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    val gps by appViewModel.gpsReading.collectAsStateWithLifecycle()
    val offlinePackages by appViewModel.offlinePackages.collectAsStateWithLifecycle()
    val dismissedScreens by appViewModel.sessionDismissedScreens.collectAsStateWithLifecycle()

    var selectedQuality by remember { mutableStateOf(settings.downloadQuality) }
    var showDownloadConfirm by remember { mutableStateOf(false) }
    var showGuidanceSheet by remember { mutableStateOf(false) }

    val showAutoGuidance = appViewModel.shouldAutoShowGuidance("Satellite", settings, dismissedScreens)
    val guidance = remember { appViewModel.getContextualGuidance("Satellite") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        TaMapsTopBar(
            title = "Satellite View",
            subtitle = MapStyleProvider.getAttributionText(MapLayerMode.SATELLITE),
            onBack = onBack,
            actions = { SheruGuidanceIconButton(onClick = { showGuidanceSheet = true }) },
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            TaMapsLibreMapView(
                cameraState = camera,
                layerMode = MapLayerMode.SATELLITE,
                darkMapAppearance = true,
                gpsLat = gps.latitude,
                gpsLon = gps.longitude,
                modifier = Modifier.fillMaxSize(),
            )

            Surface(
                shape = RoundedCornerShape(TaMapsRadii.pill),
                color = GlassNavy,
                border = BorderStroke(1.dp, GoldAccent),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
            ) {
                Text(
                    text = "Satellite Imagery (Recent Static Aerial View, Not Live Video)",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldAccent,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GlassNavy,
                    border = BorderStroke(1.2.dp, NeonCardBorder),
                ) {
                    Column {
                        IconButton(onClick = { appViewModel.zoomIn() }, modifier = Modifier.testTag("sat_zoom_in")) {
                            Icon(Icons.Default.Add, contentDescription = "Zoom in", tint = TextWhite)
                        }
                        IconButton(onClick = { appViewModel.zoomOut() }, modifier = Modifier.testTag("sat_zoom_out")) {
                            Icon(Icons.Default.Remove, contentDescription = "Zoom out", tint = TextWhite)
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = GlassNavy,
                    border = BorderStroke(1.2.dp, NeonCardBorder),
                ) {
                    IconButton(onClick = { appViewModel.centerOnGps() }, modifier = Modifier.testTag("sat_gps_button")) {
                        Icon(Icons.Default.GpsFixed, contentDescription = "Center on GPS", tint = NeonBlue)
                    }
                }
            }
        }

        GlassPanel(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
            borderColor = NeonCardBorder,
            contentPadding = 14.dp,
        ) {
            if (showAutoGuidance) {
                SheruGuidanceSpeechCard(
                    guidance = guidance,
                    onMoreHelp = {
                        appViewModel.dismissGuidance("Satellite")
                        showGuidanceSheet = true
                    },
                    onDismiss = { appViewModel.dismissGuidance("Satellite") },
                    modifier = Modifier.padding(bottom = 10.dp),
                )
            }

            Text(
                text = String.format(Locale.US, "GPS Overlay: %.5f° N, %.5f° E • Zoom %.1f", camera.latitude, camera.longitude, camera.zoom),
                style = MaterialTheme.typography.labelSmall,
                color = NeonBlue,
            )
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DownloadQuality.entries.forEach { q ->
                    FilterChip(
                        selected = selectedQuality == q,
                        onClick = { selectedQuality = q },
                        label = { Text(q.label, maxLines = 1) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            TaMapsGoldButton(
                text = "Save Satellite Region Offline",
                icon = Icons.Default.CloudDownload,
                onClick = { showDownloadConfirm = true },
                modifier = Modifier.fillMaxWidth().testTag("sat_download_area_button"),
            )
        }
    }

    if (showDownloadConfirm) {
        val nearestPack = offlinePackages.firstOrNull()
        AlertDialog(
            onDismissRequest = { showDownloadConfirm = false },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text("Save Satellite Region?") },
            text = {
                Text("Queue ${nearestPack?.name ?: "regional map"} at ${selectedQuality.label} quality for offline use and open Offline Maps?")
            },
            confirmButton = {
                TextButton(onClick = {
                    if (nearestPack != null) {
                        appViewModel.downloadOfflinePackage(nearestPack, selectedQuality)
                    }
                    showDownloadConfirm = false
                    onOpenOfflineMaps()
                }) {
                    Text("Download & Open", color = GoldAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDownloadConfirm = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }

    if (showGuidanceSheet) {
        SheruGuidanceModalSheet(
            guidance = guidance,
            onDismiss = {
                appViewModel.dismissGuidance("Satellite")
                showGuidanceSheet = false
            },
            onSpeakSummary = { appViewModel.speakMessage(it) },
            onOpenFullGuide = onOpenSheruGuide,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Map3DScreen(
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    onOpenSheruGuide: () -> Unit,
) {
    val camera by appViewModel.mapCamera.collectAsStateWithLifecycle()
    val gps by appViewModel.gpsReading.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    val dismissedScreens by appViewModel.sessionDismissedScreens.collectAsStateWithLifecycle()

    var showControlsSheet by remember { mutableStateOf(false) }
    var showGuidanceSheet by remember { mutableStateOf(false) }

    val showAutoGuidance = appViewModel.shouldAutoShowGuidance("Map3D", settings, dismissedScreens)
    val guidance = remember { appViewModel.getContextualGuidance("Map3D") }

    val landmarks = remember {
        listOf(
            "Faisal Mosque" to (33.7295 to 73.0372),
            "Badshahi Mosque" to (31.5880 to 74.3108),
            "Mazar-e-Quaid" to (24.8754 to 67.0410),
            "Hunza Baltit Fort" to (36.3258 to 74.6687),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        TaMapsTopBar(
            title = "3D Map View",
            subtitle = "OpenFreeMap 3D buildings & perspective tilt",
            onBack = onBack,
            actions = { SheruGuidanceIconButton(onClick = { showGuidanceSheet = true }) },
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            TaMapsLibreMapView(
                cameraState = camera,
                layerMode = MapLayerMode.MAP_3D,
                darkMapAppearance = true,
                gpsLat = gps.latitude,
                gpsLon = gps.longitude,
                modifier = Modifier.fillMaxSize(),
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                landmarks.forEach { (name, coords) ->
                    Surface(
                        shape = RoundedCornerShape(TaMapsRadii.pill),
                        color = GlassNavy,
                        border = BorderStroke(1.dp, GoldAccent),
                        modifier = Modifier.clickable {
                            appViewModel.flyToLocation(coords.first, coords.second, zoom = 16.0, tilt = 52.0)
                        },
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GlassNavy,
                border = BorderStroke(1.dp, NeonCardBorder),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
            ) {
                Text(
                    text = "3D Vector Buildings & Street Perspective (OpenFreeMap). Live photographic street-view panoramas are not bundled.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(shape = CircleShape, color = GlassNavy, border = BorderStroke(1.2.dp, NeonCardBorder)) {
                    IconButton(onClick = { appViewModel.zoomIn() }) {
                        Icon(Icons.Default.Add, contentDescription = "Zoom in", tint = TextWhite)
                    }
                }
                Surface(shape = CircleShape, color = GlassNavy, border = BorderStroke(1.2.dp, NeonCardBorder)) {
                    IconButton(onClick = { appViewModel.zoomOut() }) {
                        Icon(Icons.Default.Remove, contentDescription = "Zoom out", tint = TextWhite)
                    }
                }
            }
        }

        GlassPanel(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
            borderColor = NeonCardBorder,
            contentPadding = 14.dp,
        ) {
            if (showAutoGuidance) {
                SheruGuidanceSpeechCard(
                    guidance = guidance,
                    onMoreHelp = {
                        appViewModel.dismissGuidance("Map3D")
                        showGuidanceSheet = true
                    },
                    onDismiss = { appViewModel.dismissGuidance("Map3D") },
                    modifier = Modifier.padding(bottom = 10.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Tilt: ${camera.tilt.toInt()}°", style = MaterialTheme.typography.labelLarge, color = GoldAccent)
                Text("Bearing: ${camera.bearing.toInt()}°", style = MaterialTheme.typography.labelLarge, color = NeonBlue)
            }
            Slider(
                value = camera.tilt.toFloat(),
                onValueChange = { appViewModel.setTilt(it.toDouble()) },
                valueRange = 0f..60f,
                colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = ElectricBlue),
                modifier = Modifier.testTag("map3d_tilt_slider"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                TaMapsSecondaryButton(
                    text = "Reset North",
                    icon = Icons.Default.Explore,
                    onClick = { appViewModel.resetNorth() },
                    modifier = Modifier.weight(1f),
                )
                TaMapsPrimaryButton(
                    text = "Rotate & Angle",
                    icon = Icons.Default.Tune,
                    onClick = { showControlsSheet = true },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    if (showControlsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showControlsSheet = false },
            sheetState = sheetState,
            containerColor = MidnightBlue,
            contentColor = TextWhite,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = TaMapsSpacing.lg, vertical = TaMapsSpacing.sm)
                    .padding(bottom = TaMapsSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("3D Tilt & Compass Rotation", style = MaterialTheme.typography.titleLarge, color = GoldAccent)
                Text("Camera Tilt: ${camera.tilt.toInt()}°", style = MaterialTheme.typography.labelLarge, color = NeonBlue)
                Slider(
                    value = camera.tilt.toFloat(),
                    onValueChange = { appViewModel.setTilt(it.toDouble()) },
                    valueRange = 0f..60f,
                    colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = ElectricBlue),
                )
                Text("Map Bearing: ${camera.bearing.toInt()}°", style = MaterialTheme.typography.labelLarge, color = NeonBlue)
                Slider(
                    value = camera.bearing.toFloat(),
                    onValueChange = { appViewModel.setBearing(it.toDouble()) },
                    valueRange = 0f..360f,
                    colors = SliderDefaults.colors(thumbColor = NeonBlue, activeTrackColor = ElectricBlue),
                    modifier = Modifier.testTag("map3d_rotation_slider"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    TaMapsSecondaryButton(
                        text = "Toggle 2D/3D",
                        icon = Icons.Default.ViewInAr,
                        onClick = { appViewModel.toggle2D3D() },
                        modifier = Modifier.weight(1f),
                    )
                    TaMapsGoldButton(
                        text = "Done",
                        onClick = { showControlsSheet = false },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    if (showGuidanceSheet) {
        SheruGuidanceModalSheet(
            guidance = guidance,
            onDismiss = {
                appViewModel.dismissGuidance("Map3D")
                showGuidanceSheet = false
            },
            onSpeakSummary = { appViewModel.speakMessage(it) },
            onOpenFullGuide = onOpenSheruGuide,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyPlacesScreen(
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    onSelectPlace: (PlaceItem) -> Unit,
    onOpenSheruGuide: () -> Unit,
) {
    val activeCategory by appViewModel.nearbyCategory.collectAsStateWithLifecycle()
    val places by appViewModel.nearbyPlaces.collectAsStateWithLifecycle()
    val topThreeOnly by appViewModel.topThreeOnly.collectAsStateWithLifecycle()
    val gps by appViewModel.gpsReading.collectAsStateWithLifecycle()
    val camera by appViewModel.mapCamera.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    val dismissedScreens by appViewModel.sessionDismissedScreens.collectAsStateWithLifecycle()

    var showMapMode by remember { mutableStateOf(false) }
    var showCategorySheet by remember { mutableStateOf(false) }
    var showGuidanceSheet by remember { mutableStateOf(false) }

    val showAutoGuidance = appViewModel.shouldAutoShowGuidance("NearbyPlaces", settings, dismissedScreens)
    val guidance = remember { appViewModel.getContextualGuidance("NearbyPlaces") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        TaMapsTopBar(
            title = "Nearby Places",
            subtitle = "${activeCategory.label} sorted by distance",
            onBack = onBack,
            actions = {
                IconButton(onClick = { showCategorySheet = true }) {
                    Icon(Icons.Default.Apps, contentDescription = "Browse all categories", tint = GoldAccent)
                }
                IconButton(
                    onClick = { showMapMode = !showMapMode },
                    modifier = Modifier.testTag("nearby_map_list_toggle"),
                ) {
                    Icon(
                        imageVector = if (showMapMode) Icons.Default.ViewList else Icons.Default.Map,
                        contentDescription = if (showMapMode) "Switch to list view" else "Switch to map view",
                        tint = NeonBlue,
                    )
                }
                SheruGuidanceIconButton(onClick = { showGuidanceSheet = true })
            },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = TaMapsSpacing.md, vertical = TaMapsSpacing.xs),
            ) {
                if (showAutoGuidance) {
                    SheruGuidanceSpeechCard(
                        guidance = guidance,
                        onMoreHelp = {
                            appViewModel.dismissGuidance("NearbyPlaces")
                            showGuidanceSheet = true
                        },
                        onDismiss = { appViewModel.dismissGuidance("NearbyPlaces") },
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }

                // Featured 3x2 Color-Coded Category Icon Grid matching Nearby Places screenshot!
                val topCategories = PoiCategory.entries.take(6).chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    topCategories.forEach { rowCats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowCats.forEach { cat ->
                                val (icon, tint) = poiCategoryVisual(cat)
                                val selected = activeCategory == cat
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 76.dp)
                                        .clickable { appViewModel.refreshNearbyPlaces(cat) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) ElectricBlue.copy(alpha = 0.25f) else MidnightBlue,
                                    border = BorderStroke(1.3.dp, if (selected) GoldAccent else tint.copy(alpha = 0.45f)),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(tint.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(icon, contentDescription = cat.label, tint = tint, modifier = Modifier.size(20.dp))
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = cat.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) GoldAccent else TextWhite,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Top 3 Nearest", style = MaterialTheme.typography.labelLarge, color = TextWhite)
                        Switch(
                            checked = topThreeOnly,
                            onCheckedChange = { appViewModel.toggleTopThreeOnly(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = DeepNavy, checkedTrackColor = GoldAccent),
                            modifier = Modifier.testTag("nearby_top3_switch"),
                        )
                    }
                    TextButton(onClick = { showCategorySheet = true }) {
                        Text("All Categories (${PoiCategory.entries.size})", color = NeonBlue)
                    }
                }

                if (showMapMode) {
                    TaMapsLibreMapView(
                        cameraState = camera,
                        layerMode = MapLayerMode.STANDARD,
                        darkMapAppearance = settings.darkMapAppearance,
                        gpsLat = gps.latitude,
                        gpsLon = gps.longitude,
                        places = places,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(TaMapsRadii.large)),
                    )
                } else if (places.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Default.LocationOn,
                        title = "No nearby ${activeCategory.label}",
                        message = "Try another category or enable network access for wider OpenStreetMap coverage.",
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(places, key = { it.id }) { place ->
                            val distKm = haversineMeters(gps.latitude, gps.longitude, place.latitude, place.longitude) / 1000.0
                            GlassPanel(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectPlace(place) },
                                borderColor = NeonCardBorder,
                                contentPadding = 12.dp,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val (catIcon, catTint) = poiCategoryVisual(activeCategory)
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(catTint.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(catIcon, contentDescription = null, tint = catTint, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(place.name, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                                        Text(place.address, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    TaMapsBadge(
                                        text = String.format(Locale.US, "%.1f km", distKm),
                                        color = GoldAccent,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCategorySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCategorySheet = false },
            sheetState = sheetState,
            containerColor = MidnightBlue,
            contentColor = TextWhite,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = TaMapsSpacing.lg, vertical = TaMapsSpacing.xs)
                    .padding(bottom = TaMapsSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("All Nearby Categories", style = MaterialTheme.typography.titleLarge, color = GoldAccent)
                PoiCategory.entries.chunked(3).forEach { chunk ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        chunk.forEach { cat ->
                            val (icon, tint) = poiCategoryVisual(cat)
                            val selected = activeCategory == cat
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 82.dp)
                                    .clickable {
                                        appViewModel.refreshNearbyPlaces(cat)
                                        showCategorySheet = false
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) ElectricBlue.copy(alpha = 0.28f) else DeepNavy,
                                border = BorderStroke(1.dp, if (selected) GoldAccent else tint.copy(alpha = 0.5f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Icon(icon, contentDescription = cat.label, tint = tint, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextWhite,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        repeat(3 - chunk.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }

    if (showGuidanceSheet) {
        SheruGuidanceModalSheet(
            guidance = guidance,
            onDismiss = {
                appViewModel.dismissGuidance("NearbyPlaces")
                showGuidanceSheet = false
            },
            onSpeakSummary = { appViewModel.speakMessage(it) },
            onOpenFullGuide = onOpenSheruGuide,
        )
    }
}
