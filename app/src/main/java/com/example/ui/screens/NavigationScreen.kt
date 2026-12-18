package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RoundaboutRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Straight
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.TurnLeft
import androidx.compose.material.icons.filled.TurnRight
import androidx.compose.material.icons.filled.TurnSharpLeft
import androidx.compose.material.icons.filled.TurnSharpRight
import androidx.compose.material.icons.filled.TurnSlightLeft
import androidx.compose.material.icons.filled.TurnSlightRight
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.UTurnLeft
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.RoutePreference
import com.example.data.model.SheruState
import com.example.data.model.TravelMode
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GlassPanel
import com.example.ui.components.SheruBhaiAvatar
import com.example.ui.components.SheruGuidanceIconButton
import com.example.ui.components.SheruGuidanceModalSheet
import com.example.ui.components.SheruGuidanceSpeechCard
import com.example.ui.components.TaMapsBadge
import com.example.ui.components.TaMapsDangerButton
import com.example.ui.components.TaMapsGoldButton
import com.example.ui.components.TaMapsLibreMapView
import com.example.ui.components.TaMapsPrimaryButton
import com.example.ui.components.TaMapsSecondaryButton
import com.example.ui.components.TaMapsTopBar
import com.example.ui.components.taBackdropBrush
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DividerNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCardBorder
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TaMapsRadii
import com.example.ui.theme.TaMapsSpacing
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.CloudUserViewModel
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationScreen(
    appViewModel: AppViewModel,
    cloudViewModel: CloudUserViewModel,
    onBack: (() -> Unit)?,
    onPickDestination: () -> Unit,
    onOpenSheruGuide: () -> Unit,
    onOpenRoutePlanner: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val destination by appViewModel.navDestination.collectAsStateWithLifecycle()
    val routeOptions by appViewModel.routeOptions.collectAsStateWithLifecycle()
    val selectedRouteIndex by appViewModel.selectedRouteIndex.collectAsStateWithLifecycle()
    val travelMode by appViewModel.travelMode.collectAsStateWithLifecycle()
    val routePref by appViewModel.routePreference.collectAsStateWithLifecycle()
    val waypoints by appViewModel.waypoints.collectAsStateWithLifecycle()
    val isCalculating by appViewModel.isCalculatingRoute.collectAsStateWithLifecycle()
    val routeError by appViewModel.routeError.collectAsStateWithLifecycle()
    val isNavigating by appViewModel.isNavigatingActive.collectAsStateWithLifecycle()
    val currentStepIndex by appViewModel.currentStepIndex.collectAsStateWithLifecycle()
    val isOffRouteAlert by appViewModel.isOffRouteAlert.collectAsStateWithLifecycle()
    val shortcutNotice by appViewModel.shortcutNoticeBanner.collectAsStateWithLifecycle()
    val navBannerStatus by appViewModel.navigationBannerStatus.collectAsStateWithLifecycle()
    val savedParking by appViewModel.savedParkingSpot.collectAsStateWithLifecycle()
    val showTrafficOverlay by appViewModel.showTrafficOverlay.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    val camera by appViewModel.mapCamera.collectAsStateWithLifecycle()
    val layerMode by appViewModel.activeLayer.collectAsStateWithLifecycle()
    val gps by appViewModel.gpsReading.collectAsStateWithLifecycle()
    val compassBearing by appViewModel.compassBearing.collectAsStateWithLifecycle()
    val dismissedScreens by appViewModel.sessionDismissedScreens.collectAsStateWithLifecycle()
    val roadReportsState by cloudViewModel.roadReports.collectAsStateWithLifecycle()

    var showGuidanceSheet by remember { mutableStateOf(false) }
    var showRouteOptionsSheet by remember { mutableStateOf(false) }
    var showEndNavDialog by remember { mutableStateOf(false) }

    // Collapsible / Expandable / Full-Screen Map controls
    var isFullScreenMap by remember { mutableStateOf(false) }
    var isPanelExpanded by remember { mutableStateOf(true) }

    if (isFullScreenMap) {
        BackHandler { isFullScreenMap = false }
    }

    val selectedRoute = routeOptions.getOrNull(selectedRouteIndex)
    val altRoutes = routeOptions.filterIndexed { idx, _ -> idx != selectedRouteIndex }.map { it.geometryPoints }
    val activeStep = selectedRoute?.steps?.getOrNull(currentStepIndex)
    val showAutoGuidance = appViewModel.shouldAutoShowGuidance("Navigation", settings, dismissedScreens)
    val navGuidance = remember(isNavigating, routeOptions.size) {
        appViewModel.getContextualGuidance("Navigation")
    }
    val roadReports = (roadReportsState as? com.example.data.model.UiState.Success)?.data ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(taBackdropBrush()),
    ) {
        if (!isFullScreenMap) {
            TaMapsTopBar(
                title = if (isNavigating) "Turn-by-Turn" else "Route & Navigation",
                subtitle = destination?.let {
                    if (waypoints.isEmpty()) "To ${it.name}" else "${waypoints.size} stop(s) -> ${it.name}"
                } ?: "Choose a destination in Pakistan",
                onBack = onBack,
                actions = {
                    if (selectedRoute != null) {
                        IconButton(
                            onClick = { showRouteOptionsSheet = true },
                            modifier = Modifier.testTag("nav_options_button"),
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = "Route options & turn list", tint = NeonBlue)
                        }
                    }
                    IconButton(
                        onClick = { isFullScreenMap = true },
                        modifier = Modifier.testTag("nav_fullscreen_button"),
                    ) {
                        Icon(Icons.Default.Fullscreen, contentDescription = "Full-screen map", tint = GoldAccent)
                    }
                    SheruGuidanceIconButton(onClick = { showGuidanceSheet = true })
                },
            )
        }

        // Map Viewport (always visible and responsive!)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(if (isFullScreenMap) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier),
        ) {
            TaMapsLibreMapView(
                cameraState = camera,
                layerMode = layerMode,
                darkMapAppearance = settings.darkMapAppearance,
                gpsLat = gps.latitude,
                gpsLon = gps.longitude,
                places = waypoints + listOfNotNull(destination),
                routePoints = selectedRoute?.geometryPoints ?: emptyList(),
                alternativeRoutePoints = altRoutes,
                destinationPlace = destination,
                parkingSpot = savedParking,
                roadReports = roadReports,
                showTrafficOverlay = showTrafficOverlay,
                isGpsLive = gps.isLiveGps,
                gpsAccuracyMeters = gps.accuracyMeters,
                modifier = Modifier.fillMaxSize(),
            )

            // Top Overlays on Map: Maneuver Banner + Lane Guidance + Alert Banners
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(TaMapsSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (activeStep != null && (isNavigating || selectedRoute != null)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(TaMapsRadii.large),
                        color = if (isOffRouteAlert) ErrorRed else SuccessGreen,
                        border = BorderStroke(1.5.dp, TextWhite.copy(alpha = 0.45f)),
                        shadowElevation = 10.dp,
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                // Fixed non-spinning directional arrow icon from maneuverType + modifier!
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(DeepNavy.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = maneuverIcon(activeStep.maneuverType, activeStep.modifier),
                                        contentDescription = activeStep.instruction,
                                        tint = if (isOffRouteAlert) TextWhite else DeepNavy,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isOffRouteAlert) "OFF ROUTE — REROUTING" else formatDistance(activeStep.distanceMeters, settings.units),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (isOffRouteAlert) TextWhite else DeepNavy,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = if (settings.voiceLanguage == "ur") activeStep.instructionUrdu else activeStep.instruction,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isOffRouteAlert) TextWhite else DeepNavy,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = activeStep.roadName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isOffRouteAlert) TextWhite.copy(alpha = 0.9f) else DeepNavy.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                SheruBhaiAvatar(
                                    state = if (isOffRouteAlert) SheruState.WARNING else SheruState.NAVIGATING,
                                    size = 42.dp,
                                )
                            }

                            // Lane Guidance strip when road lane data is available
                            if (activeStep.lanes.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(DeepNavy.copy(alpha = 0.85f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Lanes:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    activeStep.lanes.take(6).forEach { lane ->
                                        val isValid = lane.startsWith("*")
                                        val clean = lane.removePrefix("*")
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isValid) GoldAccent.copy(alpha = 0.25f) else Color.Transparent),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = maneuverIcon("turn", clean),
                                                contentDescription = clean,
                                                tint = if (isValid) GoldAccent else TextSecondary.copy(alpha = 0.45f),
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (isCalculating) {
                    Surface(
                        shape = RoundedCornerShape(TaMapsRadii.pill),
                        color = GlassNavy,
                        border = BorderStroke(1.2.dp, GoldAccent),
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = GoldAccent)
                            Text("Calculating best route...", style = MaterialTheme.typography.labelMedium, color = TextWhite)
                        }
                    }
                }

                // Shortcut one-time blue-tick notification
                AnimatedVisibility(visible = shortcutNotice != null) {
                    shortcutNotice?.let { notice ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DeepNavy.copy(alpha = 0.94f),
                            border = BorderStroke(1.2.dp, ElectricBlue),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier.size(24.dp).clip(CircleShape).background(ElectricBlue),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = "Verified shortcut", tint = TextWhite, modifier = Modifier.size(16.dp))
                                }
                                Text(notice, style = MaterialTheme.typography.bodySmall, color = TextWhite, modifier = Modifier.weight(1f))
                                IconButton(onClick = { appViewModel.dismissShortcutBanner() }) {
                                    Icon(Icons.Default.Close, contentDescription = "Dismiss shortcut notice", tint = TextSecondary)
                                }
                            }
                        }
                    }
                }

                // 10-minute reminder, off-route, near-destination, or arrival status
                AnimatedVisibility(visible = navBannerStatus != null) {
                    navBannerStatus?.let { statusText ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isOffRouteAlert) ErrorRed.copy(alpha = 0.94f) else MidnightBlue.copy(alpha = 0.94f),
                            border = BorderStroke(1.2.dp, if (isOffRouteAlert) TextWhite else SuccessGreen),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (isOffRouteAlert) Icons.Default.Warning else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isOffRouteAlert) TextWhite else SuccessGreen,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(statusText, style = MaterialTheme.typography.bodySmall, color = TextWhite, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Left Edge Floating Speedometer Badge
            val speedVal = if (settings.speedUnits == "mph") (gps.speedMps * 2.23694f).toInt() else (gps.speedMps * 3.6f).toInt()
            val speedUnit = if (settings.speedUnits == "mph") "mph" else "km/h"
            Surface(
                shape = CircleShape,
                color = DeepNavy.copy(alpha = 0.92f),
                border = BorderStroke(2.dp, GoldAccent),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
                    .size(62.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text("$speedVal", style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.ExtraBold)
                    Text(speedUnit, style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                }
            }

            // Right Edge Floating Controls: Fullscreen Exit/Enter, Compass Follow, Zoom +/-, GPS, Voice Mute
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (isFullScreenMap) {
                    NavCircleButton(
                        onClick = { isFullScreenMap = false },
                        description = "Exit full-screen map",
                        tag = "nav_exit_fullscreen_button",
                        tint = GoldAccent,
                    ) {
                        Icon(Icons.Default.FullscreenExit, contentDescription = null, tint = GoldAccent)
                    }
                }
                NavCircleButton(
                    onClick = { appViewModel.toggleCompassFollowHeading() },
                    description = "Toggle heading follow",
                    tag = "nav_compass_button",
                    tint = if (settings.compassFollowHeading) SuccessGreen else NeonBlue,
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        tint = if (settings.compassFollowHeading) SuccessGreen else GoldAccent,
                        modifier = Modifier.rotate(-compassBearing),
                    )
                }
                NavCircleButton(
                    onClick = { appViewModel.zoomIn() },
                    description = "Zoom in",
                    tag = "nav_zoom_in_button",
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = TextWhite)
                }
                NavCircleButton(
                    onClick = { appViewModel.zoomOut() },
                    description = "Zoom out",
                    tag = "nav_zoom_out_button",
                ) {
                    Icon(Icons.Default.Remove, contentDescription = null, tint = TextWhite)
                }
                NavCircleButton(
                    onClick = { appViewModel.centerOnGps() },
                    description = "Recenter GPS",
                    tag = "nav_recenter_gps_button",
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null, tint = NeonBlue)
                }
                NavCircleButton(
                    onClick = {
                        scope.launch {
                            appViewModel.prefsStore.setVoiceGuidanceEnabled(!settings.voiceGuidanceEnabled)
                        }
                    },
                    description = "Toggle voice guidance",
                    tag = "nav_voice_toggle_button",
                ) {
                    Icon(
                        imageVector = if (settings.voiceGuidanceEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        contentDescription = null,
                        tint = if (settings.voiceGuidanceEnabled) GoldAccent else TextSecondary,
                    )
                }
            }
        }

        // Collapsible / Expandable / Swipeable / Draggable Bottom Navigation Sheet
        if (!isFullScreenMap) {
            Surface(
                color = MidnightBlue.copy(alpha = 0.98f),
                border = BorderStroke(1.2.dp, NeonCardBorder),
                shape = RoundedCornerShape(topStart = TaMapsRadii.large, topEnd = TaMapsRadii.large),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
                    .windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .heightIn(max = if (isPanelExpanded) 410.dp else 96.dp),
                ) {
                    // Draggable & Tappable Sheet Handle + Compact Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                detectVerticalDragGestures { _, dragAmount ->
                                    if (dragAmount < -14f) isPanelExpanded = true
                                    else if (dragAmount > 14f) isPanelExpanded = false
                                }
                            }
                            .clickable { isPanelExpanded = !isPanelExpanded }
                            .padding(horizontal = TaMapsSpacing.md, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(TextSecondary.copy(alpha = 0.6f))
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedRoute?.let {
                                        "${formatDuration(it.durationSeconds)} • ${formatDistance(it.distanceMeters, settings.units)}"
                                    } ?: destination?.name ?: "Select Destination",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (isNavigating && selectedRoute != null) {
                                        "Step ${currentStepIndex + 1} of ${selectedRoute.steps.size} • Tap handle to ${if (isPanelExpanded) "minimize" else "expand"}"
                                    } else {
                                        "Swipe or tap to ${if (isPanelExpanded) "collapse" else "expand"} route panel"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                onClick = { isPanelExpanded = !isPanelExpanded },
                                modifier = Modifier.testTag("nav_collapse_toggle_button"),
                            ) {
                                Icon(
                                    imageVector = if (isPanelExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                                    contentDescription = if (isPanelExpanded) "Minimize navigation panel" else "Expand navigation panel",
                                    tint = NeonBlue,
                                )
                            }
                        }
                    }

                    // Expanded Controls & Route Deck
                    if (isPanelExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = TaMapsSpacing.md)
                                .padding(bottom = TaMapsSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (showAutoGuidance) {
                                SheruGuidanceSpeechCard(
                                    guidance = navGuidance,
                                    onMoreHelp = {
                                        appViewModel.dismissGuidance("Navigation")
                                        showGuidanceSheet = true
                                    },
                                    onDismiss = { appViewModel.dismissGuidance("Navigation") },
                                )
                            }

                            // Travel Mode selector (equal weights, zero clipping)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                TravelMode.entries.forEach { mode ->
                                    val selected = travelMode == mode
                                    val icon = when (mode) {
                                        TravelMode.DRIVING -> Icons.Default.DirectionsCar
                                        TravelMode.MOTORCYCLE -> Icons.Default.TwoWheeler
                                        TravelMode.CYCLING -> Icons.AutoMirrored.Filled.DirectionsBike
                                        TravelMode.WALKING -> Icons.AutoMirrored.Filled.DirectionsWalk
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 52.dp)
                                            .testTag("nav_mode_${mode.name.lowercase()}")
                                            .clickable { appViewModel.setTravelMode(mode) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) ElectricBlue else DeepNavy,
                                        border = BorderStroke(1.2.dp, if (selected) GoldAccent else GlassBorder),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                        ) {
                                            Icon(icon, contentDescription = mode.label, tint = if (selected) GoldAccent else TextSecondary, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = mode.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) TextWhite else TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                }
                            }

                            // Fastest / Shortest / Balanced Preference Chips
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                RoutePreference.entries.forEach { pref ->
                                    FilterChip(
                                        selected = routePref == pref,
                                        onClick = { appViewModel.setRoutePreference(pref) },
                                        label = { Text(pref.label) },
                                    )
                                }
                                FilterChip(
                                    selected = waypoints.isNotEmpty(),
                                    onClick = onOpenRoutePlanner,
                                    label = { Text(if (waypoints.isEmpty()) "+ Multi-Stop" else "${waypoints.size} Stops") },
                                )
                            }

                            if (destination == null) {
                                EmptyStateCard(
                                    icon = Icons.Default.Navigation,
                                    title = "No Destination Selected",
                                    message = "Pick a city, hospital, mosque, or landmark anywhere in Pakistan to calculate routes.",
                                    actionLabel = "Search Destination",
                                    onAction = onPickDestination,
                                )
                            } else if (isCalculating && routeOptions.isEmpty()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    CircularProgressIndicator(color = GoldAccent)
                                    Text("Finding verified Blue & Green routes...", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            } else {
                                if (!routeError.isNullOrBlank()) {
                                    ErrorStateCard(
                                        message = routeError!!,
                                        onRetry = { appViewModel.triggerReroute() },
                                    )
                                }

                                if (!isNavigating) {
                                    routeOptions.forEachIndexed { index, option ->
                                        val isSelected = index == selectedRouteIndex
                                        val routeAccent = if (option.isShortcut || !option.isRecommended) SuccessGreen else ElectricBlue
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("nav_route_option_$index")
                                                .clickable { appViewModel.selectRouteOption(index) },
                                            shape = RoundedCornerShape(TaMapsRadii.medium),
                                            color = if (isSelected) routeAccent.copy(alpha = 0.22f) else DeepNavy,
                                            border = BorderStroke(1.3.dp, if (isSelected) GoldAccent else routeAccent.copy(alpha = 0.45f)),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                Icon(Icons.Default.AltRoute, contentDescription = null, tint = if (option.isShortcut) SuccessGreen else NeonBlue)
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Text(option.label, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                                        if (option.isShortcut) {
                                                            Icon(Icons.Default.Check, contentDescription = "Verified shortcut tick", tint = NeonBlue, modifier = Modifier.size(16.dp))
                                                            TaMapsBadge(text = "Shortcut", color = SuccessGreen)
                                                        } else if (option.isRecommended) {
                                                            TaMapsBadge(text = "Recommended", color = ElectricBlue)
                                                        }
                                                        if (option.isOfflineEstimate) {
                                                            TaMapsBadge(text = "Offline", color = WarningAmber)
                                                        }
                                                    }
                                                    Spacer(Modifier.height(2.dp))
                                                    Text(
                                                        text = "${formatDuration(option.durationSeconds)} • ${formatDistance(option.distanceMeters, settings.units)} • ${option.steps.size} steps",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextSecondary,
                                                    )
                                                }
                                                if (isSelected) {
                                                    Icon(Icons.Default.CheckCircle, contentDescription = "Selected route", tint = GoldAccent)
                                                }
                                            }
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                        TaMapsSecondaryButton(
                                            text = "Change Place",
                                            icon = Icons.Default.Search,
                                            onClick = onPickDestination,
                                            modifier = Modifier.weight(1f),
                                        )
                                        TaMapsGoldButton(
                                            text = "Start Navigation",
                                            icon = Icons.Default.Navigation,
                                            enabled = selectedRoute != null,
                                            onClick = {
                                                destination?.let {
                                                    cloudViewModel.recordHistoryIfEnabled(it, "navigated", settings.historyRecordingEnabled)
                                                }
                                                appViewModel.startActiveNavigation()
                                            },
                                            modifier = Modifier.weight(1.25f).testTag("nav_start_button"),
                                        )
                                    }
                                } else if (selectedRoute != null) {
                                    val totalSteps = selectedRoute.steps.size.coerceAtLeast(1)
                                    val progress = ((currentStepIndex + 1).toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)
                                    GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder, contentPadding = 12.dp) {
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                            color = SuccessGreen,
                                            trackColor = DividerNavy,
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            TaMapsPrimaryButton(
                                                text = "Next Step",
                                                icon = Icons.Default.SkipNext,
                                                onClick = { appViewModel.advanceNavigationStep() },
                                                modifier = Modifier.weight(1f).testTag("nav_next_step_button"),
                                            )
                                            TaMapsSecondaryButton(
                                                text = "Reroute",
                                                icon = Icons.Default.Refresh,
                                                onClick = { appViewModel.triggerReroute() },
                                                modifier = Modifier.weight(1f).testTag("nav_reroute_button"),
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            TaMapsSecondaryButton(
                                                text = "Route Steps",
                                                icon = Icons.Default.Tune,
                                                onClick = { showRouteOptionsSheet = true },
                                                modifier = Modifier.weight(1f),
                                            )
                                            TaMapsDangerButton(
                                                text = "End Navigation",
                                                icon = Icons.Default.Close,
                                                onClick = { showEndNavDialog = true },
                                                modifier = Modifier.weight(1f).testTag("nav_end_button"),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Compact Floating Summary Pill in Full-Screen Map Mode
            Surface(
                color = MidnightBlue.copy(alpha = 0.96f),
                border = BorderStroke(1.2.dp, NeonCardBorder),
                shape = RoundedCornerShape(topStart = TaMapsRadii.large, topEnd = TaMapsRadii.large),
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedRoute?.let {
                                "${formatDuration(it.durationSeconds)} • ${formatDistance(it.distanceMeters, settings.units)}"
                            } ?: "Full-Screen Map",
                            style = MaterialTheme.typography.titleSmall,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = destination?.name ?: "Explore Pakistan routes",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (isNavigating) {
                        TaMapsPrimaryButton(
                            text = "Next",
                            onClick = { appViewModel.advanceNavigationStep() },
                        )
                        TaMapsDangerButton(
                            text = "End",
                            onClick = { showEndNavDialog = true },
                        )
                    } else {
                        TaMapsGoldButton(
                            text = "Restore",
                            icon = Icons.Default.FullscreenExit,
                            onClick = { isFullScreenMap = false },
                        )
                    }
                }
            }
        }
    }

    if (showRouteOptionsSheet && selectedRoute != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showRouteOptionsSheet = false },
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
                Text("Route Options, Audio & Turn Steps", style = MaterialTheme.typography.titleLarge, color = GoldAccent)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.voiceLanguage == "en",
                        onClick = { scope.launch { appViewModel.prefsStore.setVoiceLanguage("en") } },
                        label = { Text("English Voice") },
                    )
                    FilterChip(
                        selected = settings.voiceLanguage == "ur",
                        onClick = { scope.launch { appViewModel.prefsStore.setVoiceLanguage("ur") } },
                        label = { Text("Urdu Voice (اردو)") },
                    )
                }
                Text("Voice & Alert Volume: ${(settings.voiceVolume * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = NeonBlue)
                Slider(
                    value = settings.voiceVolume,
                    onValueChange = { vol -> scope.launch { appViewModel.prefsStore.setVoiceVolume(vol) } },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = ElectricBlue),
                )
                selectedRoute.steps.forEachIndexed { idx, step ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (idx == currentStepIndex && isNavigating) ElectricBlue.copy(alpha = 0.25f) else DeepNavy,
                        border = BorderStroke(1.dp, if (idx == currentStepIndex && isNavigating) GoldAccent else GlassBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(
                                imageVector = maneuverIcon(step.maneuverType, step.modifier),
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${idx + 1}. " + if (settings.voiceLanguage == "ur") step.instructionUrdu else step.instruction,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextWhite,
                                )
                                Text(
                                    text = "${step.roadName} • ${formatDistance(step.distanceMeters, settings.units)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }
                }
                TaMapsGoldButton(
                    text = "Done",
                    onClick = { showRouteOptionsSheet = false },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (showEndNavDialog) {
        val arrived = selectedRoute != null && currentStepIndex >= selectedRoute.steps.lastIndex
        AlertDialog(
            onDismissRequest = { showEndNavDialog = false },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text(if (arrived) "Destination Reached!" else "End Active Navigation?") },
            text = {
                Text(
                    if (arrived) "You have arrived at ${destination?.name ?: "your destination"}. Sheru Bhai celebrates a safe trip!"
                    else "Stop turn-by-turn voice guidance and return to route overview?"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showEndNavDialog = false
                    appViewModel.stopNavigation()
                }) {
                    Text(if (arrived) "Finish Trip" else "End Navigation", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndNavDialog = false }) {
                    Text("Continue", color = NeonBlue)
                }
            },
        )
    }

    if (showGuidanceSheet) {
        SheruGuidanceModalSheet(
            guidance = navGuidance,
            onDismiss = {
                appViewModel.dismissGuidance("Navigation")
                showGuidanceSheet = false
            },
            onSpeakSummary = { appViewModel.speakMessage(it) },
            onOpenFullGuide = onOpenSheruGuide,
        )
    }
}

@Composable
private fun NavCircleButton(
    onClick: () -> Unit,
    description: String,
    tag: String,
    tint: Color = NeonCardBorder,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = GlassNavy,
        border = BorderStroke(1.2.dp, tint),
        shadowElevation = 6.dp,
        modifier = Modifier
            .size(48.dp)
            .testTag(tag)
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

private fun maneuverIcon(maneuverType: String, modifier: String): ImageVector {
    val type = maneuverType.lowercase(Locale.US)
    val mod = modifier.lowercase(Locale.US)
    return when {
        type == "arrive" -> Icons.Default.Flag
        type == "roundabout" || type == "rotary" -> Icons.Default.RoundaboutRight
        mod.contains("uturn") -> Icons.Default.UTurnLeft
        mod.contains("sharp left") -> Icons.Default.TurnSharpLeft
        mod.contains("sharp right") -> Icons.Default.TurnSharpRight
        mod.contains("slight left") -> Icons.Default.TurnSlightLeft
        mod.contains("slight right") -> Icons.Default.TurnSlightRight
        mod.contains("left") -> Icons.Default.TurnLeft
        mod.contains("right") -> Icons.Default.TurnRight
        else -> Icons.Default.Straight
    }
}

private fun formatDistance(meters: Double, units: String): String {
    return if (units == "imperial") {
        val miles = meters / 1609.34
        if (miles < 0.2) String.format(Locale.US, "%.0f ft", meters * 3.28084)
        else String.format(Locale.US, "%.1f mi", miles)
    } else {
        if (meters < 1000.0) String.format(Locale.US, "%.0f m", meters)
        else String.format(Locale.US, "%.1f km", meters / 1000.0)
    }
}

private fun formatDuration(seconds: Double): String {
    val mins = (seconds / 60.0).toInt().coerceAtLeast(1)
    val hrs = mins / 60
    val remMins = mins % 60
    return if (hrs > 0) "${hrs}h ${remMins}m" else "$mins min"
}
