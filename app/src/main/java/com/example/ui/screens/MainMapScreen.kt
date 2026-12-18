package com.example.ui.screens

import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.firebase.signOutUser
import com.example.data.model.MapLayerMode
import com.example.data.model.PlaceItem
import com.example.data.model.PoiCategory
import com.example.data.model.RoadReport
import com.example.data.model.UiState
import com.example.data.provider.MapStyleProvider
import com.example.ui.components.CircleQuickActionTile
import com.example.ui.components.GlassPanel
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.components.SheruBhaiAvatar
import com.example.ui.components.SheruGuidanceModalSheet
import com.example.ui.components.SheruGuidanceSpeechCard
import com.example.ui.components.TaMapsBadge
import com.example.ui.components.TaMapsLibreMapView
import com.example.ui.components.TaMapsPrimaryButton
import com.example.ui.components.checkDeviceLocationState
import com.example.ui.components.findActivity
import com.example.ui.components.openAppLocationPermissionSettings
import com.example.ui.components.openDeviceLocationSourceSettings
import com.example.ui.components.safeStartActivity
import com.example.ui.theme.DeepNavy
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

@Composable
fun MainMapScreen(
    appViewModel: AppViewModel,
    cloudViewModel: CloudUserViewModel,
    onOpenSearch: () -> Unit,
    onOpenLayers: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenTraffic: () -> Unit,
    onOpenNearbyCategory: (PoiCategory) -> Unit,
    onOpenPlaceDetails: (PlaceItem) -> Unit,
    onStartDirections: (PlaceItem) -> Unit,
    onOpenSheruAssistant: () -> Unit,
    onOpenSavedPlaces: () -> Unit,
    onOpenOfflineMaps: () -> Unit,
    onOpenMapManager: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenCommunity: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenHome: () -> Unit = {},
    onOpenLocationSharing: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val camera by appViewModel.mapCamera.collectAsStateWithLifecycle()
    val layerMode by appViewModel.activeLayer.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    val gps by appViewModel.gpsReading.collectAsStateWithLifecycle()
    val compassBearing by appViewModel.compassBearing.collectAsStateWithLifecycle()
    val hasPermission by appViewModel.hasLocationPermission.collectAsStateWithLifecycle()
    val hasPreciseLocation by appViewModel.hasPreciseLocation.collectAsStateWithLifecycle()
    val isDeviceLocationEnabled by appViewModel.isDeviceLocationEnabled.collectAsStateWithLifecycle()
    val searchResults by appViewModel.searchResults.collectAsStateWithLifecycle()
    val selectedPlace by appViewModel.selectedPlace.collectAsStateWithLifecycle()
    val routeOptions by appViewModel.routeOptions.collectAsStateWithLifecycle()
    val selectedRouteIndex by appViewModel.selectedRouteIndex.collectAsStateWithLifecycle()
    val navDestination by appViewModel.navDestination.collectAsStateWithLifecycle()
    val savedParking by appViewModel.savedParkingSpot.collectAsStateWithLifecycle()
    val showTrafficOverlay by appViewModel.showTrafficOverlay.collectAsStateWithLifecycle()
    val weather by appViewModel.weatherState.collectAsStateWithLifecycle()
    val sheruState by appViewModel.sheruState.collectAsStateWithLifecycle()
    val dismissedScreens by appViewModel.sessionDismissedScreens.collectAsStateWithLifecycle()
    val roadReportsState by cloudViewModel.roadReports.collectAsStateWithLifecycle()
    val profileState by cloudViewModel.userProfile.collectAsStateWithLifecycle()

    val activeRoute = routeOptions.getOrNull(selectedRouteIndex)
    val altRoutes = routeOptions.filterIndexed { idx, _ -> idx != selectedRouteIndex }.map { it.geometryPoints }

    var showLocationRationale by remember { mutableStateOf(false) }
    var isPermissionPermanentlyDenied by remember { mutableStateOf(false) }
    var showGpsDisabledDialog by remember { mutableStateOf(false) }
    var showGuidanceSheet by remember { mutableStateOf(false) }
    var activePopup by remember { mutableStateOf(MainMapPopupType.NONE) }
    var showSignOutConfirm by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    val profile = (profileState as? UiState.Success)?.data
    val showAutoGuidance = appViewModel.shouldAutoShowGuidance("MainMap", settings, dismissedScreens)
    val mainMapGuidance = remember(hasPermission, settings.offlineModeOnly, selectedPlace) {
        appViewModel.getContextualGuidance("MainMap")
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val fineGranted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val granted = fineGranted || coarseGranted
        appViewModel.onLocationPermissionResult(granted = granted, isPrecise = fineGranted)
        if (granted) {
            showLocationRationale = false
            isPermissionPermanentlyDenied = false
            if (!checkDeviceLocationState(context).isGpsEnabled) {
                showGpsDisabledDialog = true
            } else {
                appViewModel.requestImmediateLocationFix()
            }
        } else {
            val activity = context.findActivity()
            val canAskAgain = activity != null && (
                ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.ACCESS_FINE_LOCATION) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.ACCESS_COARSE_LOCATION)
                )
            isPermissionPermanentlyDenied = !canAskAgain
            showLocationRationale = true
        }
    }

    LaunchedEffect(Unit) {
        val state = checkDeviceLocationState(context)
        appViewModel.syncLocationStatus(state.hasAnyPermission, state.hasPrecisePermission)
        if (!state.hasAnyPermission && !appViewModel.hasPromptedMapLocationInSession) {
            appViewModel.hasPromptedMapLocationInSession = true
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                )
            )
        }
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val state = checkDeviceLocationState(context)
                appViewModel.syncLocationStatus(state.hasAnyPermission, state.hasPrecisePermission)
                if (state.hasAnyPermission) {
                    showLocationRationale = false
                    isPermissionPermanentlyDenied = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun handleMyLocationTrigger(openPopup: Boolean) {
        val state = checkDeviceLocationState(context)
        appViewModel.syncLocationStatus(state.hasAnyPermission, state.hasPrecisePermission)
        when {
            !state.hasAnyPermission -> {
                if (isPermissionPermanentlyDenied) {
                    showLocationRationale = true
                } else {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                        )
                    )
                }
            }
            !state.isGpsEnabled -> {
                showGpsDisabledDialog = true
                if (openPopup) activePopup = MainMapPopupType.MY_LOCATION
            }
            else -> {
                appViewModel.requestImmediateLocationFix()
                if (openPopup) activePopup = MainMapPopupType.MY_LOCATION
            }
        }
    }

    val roadReports = (roadReportsState as? UiState.Success<List<RoadReport>>)?.data ?: emptyList()

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            TaMapsSideDrawerContent(
                userName = profile?.fullName ?: "Explorer",
                userEmail = profile?.email ?: "",
                onCloseDrawer = { scope.launch { drawerState.close() } },
                onHomeClick = onOpenHome,
                onMyLocationClick = { handleMyLocationTrigger(openPopup = true) },
                onSearchClick = onOpenSearch,
                onSavedPlacesClick = onOpenSavedPlaces,
                onOfflineMapsClick = onOpenOfflineMaps,
                onMapManagerClick = onOpenMapManager,
                onTrafficClick = onOpenTraffic,
                onWeatherClick = onOpenWeather,
                onHistoryClick = onOpenHistory,
                onCommunityClick = onOpenCommunity,
                onLocationSharingClick = onOpenLocationSharing,
                onProfileClick = onOpenProfile,
                onSettingsClick = onOpenSettings,
                onHelpClick = onOpenHelp,
                onAboutClick = onOpenAbout,
                onSignOutClick = { showSignOutConfirm = true },
            )
        },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            TaMapsLibreMapView(
                cameraState = camera,
                layerMode = layerMode,
                darkMapAppearance = settings.darkMapAppearance,
                gpsLat = gps.latitude,
                gpsLon = gps.longitude,
                places = searchResults,
                routePoints = activeRoute?.geometryPoints ?: emptyList(),
                alternativeRoutePoints = altRoutes,
                destinationPlace = navDestination ?: selectedPlace,
                parkingSpot = savedParking,
                roadReports = roadReports,
                showTrafficOverlay = showTrafficOverlay,
                isGpsLive = gps.isLiveGps,
                gpsAccuracyMeters = gps.accuracyMeters,
                onMapTap = { lat, lon ->
                    appViewModel.selectPlace(
                        PlaceItem(
                            id = "tap_${lat.toInt()}_${lon.toInt()}",
                            name = "Dropped Pin",
                            address = String.format(Locale.US, "%.5f° N, %.5f° E", lat, lon),
                            category = "Map Pin",
                            province = "Pakistan",
                            latitude = lat,
                            longitude = lon,
                            description = "Custom tapped location on TA MAPS.",
                            sourceAttribution = "Map Coordinate Selection",
                        )
                    )
                },
                modifier = Modifier.fillMaxSize(),
            )

            // Top Brand Bar + Floating Search Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = TaMapsSpacing.sm, vertical = TaMapsSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(TaMapsRadii.large),
                    color = GlassNavy,
                    border = BorderStroke(1.2.dp, NeonCardBorder),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("map_drawer_menu_button"),
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Open TA MAPS menu", tint = TextWhite)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(androidx.compose.ui.graphics.Color.Black)
                                    .padding(3.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_tamaps_logo),
                                    contentDescription = "TA MAPS icon",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = TextWhite, fontWeight = FontWeight.Bold)) { append("TA ") }
                                    withStyle(SpanStyle(color = GoldAccent, fontWeight = FontWeight.Bold)) { append("MAPS") }
                                },
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                            )
                        }

                        // Compact Weather Pop-up Chip
                        Surface(
                            shape = RoundedCornerShape(TaMapsRadii.pill),
                            color = DeepNavy.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .testTag("map_top_weather_chip")
                                .clickable { activePopup = MainMapPopupType.WEATHER },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if ((weather?.weatherCode ?: 0) <= 2) Icons.Default.WbSunny else Icons.Default.Cloud,
                                    contentDescription = "Weather",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = weather?.let { "${it.temperatureC.toInt()}°C" } ?: "Weather",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextWhite,
                                )
                            }
                        }

                        Spacer(Modifier.width(6.dp))

                        // Circular Sheru Avatar Guidance Trigger
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sheru_guidance_trigger_button")
                                .clip(CircleShape)
                                .clickable { showGuidanceSheet = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            SheruBhaiAvatar(state = sheruState, size = 40.dp)
                        }
                    }
                }

                // Floating Search Bar
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("map_search_bar")
                        .clickable(onClick = onOpenSearch),
                    shape = RoundedCornerShape(TaMapsRadii.pill),
                    color = TextWhite.copy(alpha = 0.96f),
                    border = BorderStroke(1.5.dp, NeonBlue),
                    shadowElevation = 8.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = ElectricBlue)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Search for a place in Pakistan…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DeepNavy.copy(alpha = 0.78f),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Surface(
                            shape = RoundedCornerShape(TaMapsRadii.pill),
                            color = DeepNavy,
                        ) {
                            Text(
                                text = layerMode.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                if (hasPermission && !isDeviceLocationEnabled) {
                    GlassPanel(
                        borderColor = WarningAmber.copy(alpha = 0.7f),
                        contentPadding = 10.dp,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Device GPS is turned off. Enable Location services to detect your live position.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextWhite,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            TaMapsPrimaryButton(
                                text = "Turn On",
                                onClick = { openDeviceLocationSourceSettings(context) },
                            )
                        }
                    }
                } else if (gps.isLiveGps && gps.accuracyMeters > 55f) {
                    OfflineStatusBanner(message = "Weak GPS accuracy (±${gps.accuracyMeters.toInt()} m) — move to clear sky")
                } else if (settings.offlineModeOnly || !appViewModel.isNetworkConnected()) {
                    OfflineStatusBanner(message = "Offline Mode Active — GPS & downloaded maps remain usable")
                }
            }

            // Right-side Map Controls (Compass, Layers Pop-up, Traffic, 2D/3D, Parking, Zoom +/-, GPS)
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = TaMapsSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                MapFloatingControlButton(
                    onClick = { appViewModel.toggleCompassFollowHeading() },
                    contentDescription = if (settings.compassFollowHeading) "Heading follow active — tap for North-up" else "Tap to follow device heading",
                    tag = "map_compass_button",
                    highlight = settings.compassFollowHeading,
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        tint = if (settings.compassFollowHeading) SuccessGreen else GoldAccent,
                        modifier = Modifier.rotate(-compassBearing),
                    )
                }

                MapFloatingControlButton(
                    onClick = { activePopup = MainMapPopupType.LAYERS },
                    contentDescription = "Map Layers",
                    tag = "map_layers_chip",
                ) {
                    Icon(Icons.Default.Layers, contentDescription = null, tint = NeonBlue)
                }

                MapFloatingControlButton(
                    onClick = { appViewModel.toggleTrafficOverlay() },
                    contentDescription = "Toggle Road Closures & Traffic Overlay",
                    tag = "map_traffic_overlay_button",
                    highlight = showTrafficOverlay,
                ) {
                    Icon(Icons.Default.Traffic, contentDescription = null, tint = if (showTrafficOverlay) WarningAmber else TextSecondary)
                }

                MapFloatingControlButton(
                    onClick = { appViewModel.toggle2D3D() },
                    contentDescription = "Toggle 2D or 3D Map",
                    tag = "map_2d_3d_button",
                ) {
                    if (layerMode == MapLayerMode.MAP_3D || camera.tilt > 20.0) {
                        Text("2D", style = MaterialTheme.typography.labelLarge, color = GoldAccent, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Default.ViewInAr, contentDescription = null, tint = NeonBlue)
                    }
                }

                MapFloatingControlButton(
                    onClick = { appViewModel.saveCurrentParking() },
                    contentDescription = "Save Parked Car Location",
                    tag = "map_parking_pin_button",
                    highlight = savedParking != null,
                ) {
                    Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = if (savedParking != null) GoldAccent else NeonBlue)
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GlassNavy,
                    border = BorderStroke(1.2.dp, NeonCardBorder),
                    shadowElevation = 6.dp,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { appViewModel.zoomIn() },
                            modifier = Modifier.testTag("map_zoom_in_button"),
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Zoom in", tint = TextWhite)
                        }
                        Box(Modifier.width(28.dp).height(1.dp).background(GlassBorder))
                        IconButton(
                            onClick = { appViewModel.zoomOut() },
                            modifier = Modifier.testTag("map_zoom_out_button"),
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Zoom out", tint = TextWhite)
                        }
                    }
                }

                MapFloatingControlButton(
                    onClick = { handleMyLocationTrigger(openPopup = true) },
                    contentDescription = "Center on my GPS location",
                    tag = "map_gps_button",
                    highlight = gps.isLiveGps && isDeviceLocationEnabled,
                ) {
                    Icon(
                        imageVector = Icons.Default.GpsFixed,
                        contentDescription = null,
                        tint = when {
                            !hasPermission || !isDeviceLocationEnabled -> WarningAmber
                            gps.isLiveGps -> SuccessGreen
                            else -> ElectricBlue
                        },
                    )
                }
            }

            // Bottom Deck: My Location Pill + 4 Circular Quick Buttons + Selected Place Card + Auto Sheru Tip
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = TaMapsSpacing.sm, vertical = TaMapsSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        val speedVal = if (settings.speedUnits == "mph") (gps.speedMps * 2.23694f).toInt() else (gps.speedMps * 3.6f).toInt()
                        val speedUnit = if (settings.speedUnits == "mph") "mph" else "km/h"
                        Surface(
                            shape = RoundedCornerShape(TaMapsRadii.pill),
                            color = DeepNavy.copy(alpha = 0.9f),
                            border = BorderStroke(1.2.dp, GoldAccent),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Default.Speed, contentDescription = "Current speed", tint = GoldAccent, modifier = Modifier.size(15.dp))
                                Text("$speedVal $speedUnit", style = MaterialTheme.typography.labelMedium, color = TextWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                        val accuracyBadgeText = when {
                            !hasPermission -> "GPS No Perm"
                            !isDeviceLocationEnabled -> "GPS Off"
                            gps.isLiveGps && hasPreciseLocation -> "GPS ±${gps.accuracyMeters.toInt()}m"
                            gps.isLiveGps -> "Approx ±${gps.accuracyMeters.toInt()}m"
                            else -> "Locating..."
                        }
                        val accuracyBadgeColor = when {
                            !hasPermission || !isDeviceLocationEnabled -> WarningAmber
                            gps.isLiveGps && gps.accuracyMeters <= 55f -> SuccessGreen
                            gps.isLiveGps -> WarningAmber
                            else -> NeonBlue
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DeepNavy.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, accuracyBadgeColor.copy(alpha = 0.65f)),
                            modifier = Modifier.weight(1f, fill = false),
                        ) {
                            Text(
                                text = accuracyBadgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = accuracyBadgeColor,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Spacer(Modifier.width(6.dp))

                    // My Location Pill (48.dp touch target)
                    Surface(
                        shape = RoundedCornerShape(TaMapsRadii.pill),
                        color = TextWhite,
                        border = BorderStroke(1.5.dp, if (gps.isLiveGps) SuccessGreen else NeonBlue),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("map_my_location_pill")
                            .clickable { handleMyLocationTrigger(openPopup = true) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Default.MyLocation,
                                contentDescription = null,
                                tint = if (gps.isLiveGps) SuccessGreen else ElectricBlue,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "My Location",
                                style = MaterialTheme.typography.labelMedium,
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                if (showAutoGuidance) {
                    SheruGuidanceSpeechCard(
                        guidance = mainMapGuidance,
                        onMoreHelp = {
                            appViewModel.dismissGuidance("MainMap")
                            showGuidanceSheet = true
                        },
                        onDismiss = { appViewModel.dismissGuidance("MainMap") },
                    )
                }

                AnimatedVisibility(visible = showLocationRationale, enter = fadeIn(), exit = fadeOut()) {
                    GlassPanel(
                        borderColor = WarningAmber.copy(alpha = 0.65f),
                        contentPadding = 12.dp,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isPermissionPermanentlyDenied) {
                                    "Location access was blocked. Enable Location in App Settings to show your live GPS position."
                                } else {
                                    "Location permission lets TA MAPS show your live GPS position (works offline too)."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextWhite,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            TaMapsPrimaryButton(
                                text = if (isPermissionPermanentlyDenied) "Settings" else "Allow",
                                onClick = {
                                    showLocationRationale = false
                                    if (isPermissionPermanentlyDenied) {
                                        openAppLocationPermissionSettings(context)
                                    } else {
                                        permissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                            )
                                        )
                                    }
                                },
                            )
                        }
                    }
                }

                // Tapped Place Preview Card (no text/button cutoffs!)
                selectedPlace?.let { place ->
                    GlassPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = NeonCardBorder,
                        contentPadding = 12.dp,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = place.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    TaMapsBadge(text = place.category, color = GoldAccent)
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = place.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                onClick = { appViewModel.clearSelectedPlace() },
                                modifier = Modifier.testTag("map_place_preview_close"),
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close place preview", tint = TextSecondary)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            CircleQuickActionTile(
                                icon = Icons.Default.Navigation,
                                label = "Go",
                                tint = DeepNavy,
                                containerColor = GoldAccent,
                                circleSize = 42.dp,
                                onClick = { onStartDirections(place) },
                                modifier = Modifier.weight(1f),
                                testTag = "map_quick_directions_button",
                            )
                            CircleQuickActionTile(
                                icon = Icons.Default.BookmarkAdd,
                                label = "Save",
                                tint = NeonBlue,
                                circleSize = 42.dp,
                                onClick = { activePopup = MainMapPopupType.QUICK_SAVE_PLACE },
                                modifier = Modifier.weight(1f),
                                testTag = "map_quick_save_button",
                            )
                            CircleQuickActionTile(
                                icon = Icons.Default.Share,
                                label = "Share",
                                tint = GoldAccent,
                                circleSize = 42.dp,
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "${place.name} — ${place.address} (${place.latitude}, ${place.longitude})\nShared via TA MAPS"
                                        )
                                    }
                                    safeStartActivity(context, shareIntent, chooserTitle = "Share Location")
                                },
                                modifier = Modifier.weight(1f),
                            )
                            CircleQuickActionTile(
                                icon = Icons.Default.Info,
                                label = "Details",
                                tint = SuccessGreen,
                                circleSize = 42.dp,
                                onClick = { onOpenPlaceDetails(place) },
                                modifier = Modifier.weight(1f),
                                testTag = "map_quick_details_button",
                            )
                        }
                    }
                }

                // 4 Circular Neon Quick-Action Buttons Bar (Nearby, Route, Traffic, Weather)
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = NeonCardBorder,
                    contentPadding = 8.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        CircleQuickActionTile(
                            icon = Icons.Default.Place,
                            label = "Nearby",
                            tint = GoldAccent,
                            circleSize = 46.dp,
                            onClick = { activePopup = MainMapPopupType.NEARBY_CATEGORIES },
                            modifier = Modifier.weight(1f),
                            testTag = "map_quick_nearby",
                        )
                        CircleQuickActionTile(
                            icon = Icons.Default.AltRoute,
                            label = "Route",
                            tint = NeonBlue,
                            circleSize = 46.dp,
                            onClick = { activePopup = MainMapPopupType.QUICK_ROUTE },
                            modifier = Modifier.weight(1f),
                            testTag = "map_quick_route",
                        )
                        CircleQuickActionTile(
                            icon = Icons.Default.Traffic,
                            label = if (roadReports.any { it.active }) "Traffic (${roadReports.count { it.active }})" else "Traffic",
                            tint = WarningAmber,
                            circleSize = 46.dp,
                            onClick = { activePopup = MainMapPopupType.TRAFFIC },
                            modifier = Modifier.weight(1f),
                            testTag = "map_traffic_chip",
                        )
                        CircleQuickActionTile(
                            icon = Icons.Default.WbSunny,
                            label = weather?.let { "${it.temperatureC.toInt()}°C" } ?: "Weather",
                            tint = SuccessGreen,
                            circleSize = 46.dp,
                            onClick = { activePopup = MainMapPopupType.WEATHER },
                            modifier = Modifier.weight(1f),
                            testTag = "map_weather_chip",
                        )
                    }
                }
            }
        }
    }

    MainMapActionPopupSheet(
        popupType = activePopup,
        gps = gps,
        activeLayer = layerMode,
        weather = weather,
        roadReports = roadReports,
        quickRoutePlaces = searchResults,
        selectedPlace = selectedPlace,
        onDismiss = { activePopup = MainMapPopupType.NONE },
        onCenterGps = { appViewModel.centerOnGps() },
        onSelectLayer = { appViewModel.setMapLayer(it) },
        onOpenExploreScreen = onOpenLayers,
        onSelectNearbyCategory = onOpenNearbyCategory,
        onOpenNearbyAll = { onOpenNearbyCategory(PoiCategory.RESTAURANT) },
        onStartRouteTo = onStartDirections,
        onOpenSearch = onOpenSearch,
        onOpenWeatherFull = onOpenWeather,
        onOpenTrafficFull = onOpenTraffic,
        onSavePlaceConfirm = { place, listName, note ->
            cloudViewModel.savePlace(place, listName, note)
        },
    )

    if (showGuidanceSheet) {
        SheruGuidanceModalSheet(
            guidance = mainMapGuidance,
            onDismiss = {
                appViewModel.dismissGuidance("MainMap")
                showGuidanceSheet = false
            },
            onSpeakSummary = { appViewModel.speakMessage(it) },
            onOpenFullGuide = onOpenSheruAssistant,
        )
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            containerColor = MidnightBlue,
            titleContentColor = TextWhite,
            textContentColor = TextSecondary,
            title = { Text("Sign Out of TA MAPS?") },
            text = { Text("Your downloaded offline maps stay on this device, and cloud places stay safely synced.") },
            confirmButton = {
                TextButton(onClick = {
                    showSignOutConfirm = false
                    signOutUser(credentialManager, scope) {}
                }) {
                    Text("Sign Out", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }

    if (showGpsDisabledDialog) {
        AlertDialog(
            onDismissRequest = { showGpsDisabledDialog = false },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text("Device GPS is Off") },
            text = { Text("Turn on your Android device Location / GPS service so TA MAPS can show your accurate real-time position.") },
            confirmButton = {
                TextButton(onClick = {
                    showGpsDisabledDialog = false
                    openDeviceLocationSourceSettings(context)
                }) {
                    Text("Location Settings", color = GoldAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGpsDisabledDialog = false }) {
                    Text("Later", color = TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun MapFloatingControlButton(
    onClick: () -> Unit,
    contentDescription: String,
    tag: String,
    highlight: Boolean = false,
    iconContent: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier
            .size(48.dp)
            .testTag(tag)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = GlassNavy,
        border = BorderStroke(1.2.dp, if (highlight) SuccessGreen else NeonCardBorder),
        shadowElevation = 6.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            iconContent()
        }
    }
}
