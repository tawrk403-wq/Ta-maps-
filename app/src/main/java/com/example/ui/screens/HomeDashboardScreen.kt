package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SatelliteAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShareLocation
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.data.model.AppConfigItem
import com.example.data.model.PlaceItem
import com.example.data.model.PoiCategory
import com.example.data.model.RoadReport
import com.example.data.model.SavedPlace
import com.example.data.model.UiState
import com.example.ui.components.GlassPanel
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.components.SheruGuidanceModalSheet
import com.example.ui.components.TaMapsBadge
import com.example.ui.components.TaMapsLibreMapView
import com.example.ui.components.checkDeviceLocationState
import com.example.ui.components.findActivity
import com.example.ui.components.openAppLocationPermissionSettings
import com.example.ui.components.openDeviceLocationSourceSettings
import com.example.ui.components.taBackdropBrush
import com.example.ui.components.taPrimaryTextColor
import com.example.ui.components.taSecondaryTextColor
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LocalIsDarkTheme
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
import com.example.ui.viewmodel.CloudUserViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    appViewModel: AppViewModel,
    cloudViewModel: CloudUserViewModel,
    onOpenMainMap: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenRoutePlanner: () -> Unit,
    onOpenSatellite: () -> Unit,
    onOpenOfflineMaps: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenTraffic: () -> Unit,
    onOpenNearbyCategory: (PoiCategory) -> Unit,
    onOpenSavedPlaces: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenLocationSharing: () -> Unit,
    onOpenMapManager: () -> Unit,
    onOpenCommunity: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSheruGuide: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenAbout: () -> Unit,
    onStartDirections: (PlaceItem) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isDark = LocalIsDarkTheme.current

    val camera by appViewModel.mapCamera.collectAsStateWithLifecycle()
    val layerMode by appViewModel.activeLayer.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    val gps by appViewModel.gpsReading.collectAsStateWithLifecycle()
    val compassBearing by appViewModel.compassBearing.collectAsStateWithLifecycle()
    val hasPermission by appViewModel.hasLocationPermission.collectAsStateWithLifecycle()
    val hasPreciseLocation by appViewModel.hasPreciseLocation.collectAsStateWithLifecycle()
    val isDeviceLocationEnabled by appViewModel.isDeviceLocationEnabled.collectAsStateWithLifecycle()
    val searchResults by appViewModel.searchResults.collectAsStateWithLifecycle()
    val routeOptions by appViewModel.routeOptions.collectAsStateWithLifecycle()
    val selectedRouteIndex by appViewModel.selectedRouteIndex.collectAsStateWithLifecycle()
    val navDestination by appViewModel.navDestination.collectAsStateWithLifecycle()
    val savedParking by appViewModel.savedParkingSpot.collectAsStateWithLifecycle()
    val weather by appViewModel.weatherState.collectAsStateWithLifecycle()
    val recentSearches by appViewModel.recentSearches.collectAsStateWithLifecycle()

    val profileState by cloudViewModel.userProfile.collectAsStateWithLifecycle()
    val savedPlacesState by cloudViewModel.savedPlaces.collectAsStateWithLifecycle()
    val roadReportsState by cloudViewModel.roadReports.collectAsStateWithLifecycle()
    val announcementsState by cloudViewModel.appConfig.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val savedPlaces = (savedPlacesState as? UiState.Success<List<SavedPlace>>)?.data ?: emptyList()
    val roadReports = (roadReportsState as? UiState.Success<List<RoadReport>>)?.data ?: emptyList()
    val announcements = (announcementsState as? UiState.Success<List<AppConfigItem>>)?.data
        ?.filter { it.enabled } ?: emptyList()

    val homeSaved = remember(savedPlaces) { savedPlaces.firstOrNull { it.listName.equals("Home", true) } }
    val workSaved = remember(savedPlaces) { savedPlaces.firstOrNull { it.listName.equals("Work", true) } }

    var showAllCategoriesSheet by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showSignOutConfirm by remember { mutableStateOf(false) }
    var showGuidanceSheet by remember { mutableStateOf(false) }
    var activePopup by remember { mutableStateOf(MainMapPopupType.NONE) }
    var isPermissionPermanentlyDenied by remember { mutableStateOf(false) }
    var showPermissionSettingsDialog by remember { mutableStateOf(false) }
    var showGpsDisabledDialog by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    val homeGuidance = remember { appViewModel.getContextualGuidance("Home") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val fineGranted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val granted = fineGranted || coarseGranted
        appViewModel.onLocationPermissionResult(granted = granted, isPrecise = fineGranted)
        if (granted) {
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
            if (isPermissionPermanentlyDenied) {
                showPermissionSettingsDialog = true
            }
        }
    }

    LaunchedEffect(Unit) {
        val state = checkDeviceLocationState(context)
        appViewModel.syncLocationStatus(state.hasAnyPermission, state.hasPrecisePermission)
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val state = checkDeviceLocationState(context)
                appViewModel.syncLocationStatus(state.hasAnyPermission, state.hasPrecisePermission)
                if (state.hasAnyPermission) {
                    isPermissionPermanentlyDenied = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun triggerHomeMyLocation() {
        val state = checkDeviceLocationState(context)
        appViewModel.syncLocationStatus(state.hasAnyPermission, state.hasPrecisePermission)
        when {
            !state.hasAnyPermission -> {
                if (isPermissionPermanentlyDenied) {
                    showPermissionSettingsDialog = true
                } else {
                    permissionLauncher.launch(
                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                    )
                }
            }
            !state.isGpsEnabled -> showGpsDisabledDialog = true
            else -> appViewModel.requestImmediateLocationFix()
        }
    }

    val activeRoute = routeOptions.getOrNull(selectedRouteIndex)
    val altRoutes = routeOptions.filterIndexed { idx, _ -> idx != selectedRouteIndex }.map { it.geometryPoints }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            TaMapsSideDrawerContent(
                userName = profile?.fullName ?: "Explorer",
                userEmail = profile?.email ?: "",
                onCloseDrawer = { scope.launch { drawerState.close() } },
                onHomeClick = { },
                onMyLocationClick = { triggerHomeMyLocation() },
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(taBackdropBrush()),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                // 1. Scenic Midnight Header + Personalized Welcome + Search Pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                if (isDark) listOf(Color(0xFF040E1C), DeepNavy) else listOf(Color(0xFF0A2444), MidnightBlue)
                            )
                        ),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_pakistan_hero),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize().alpha(0.32f),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(DeepNavy.copy(alpha = 0.55f), DeepNavy.copy(alpha = 0.88f), DeepNavy)
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = TaMapsSpacing.md, vertical = TaMapsSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Brand Row: Menu + TA MAPS Logo + Bell + Profile
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("home_menu_button"),
                            ) {
                                Icon(Icons.Default.Menu, contentDescription = "Open menu", tint = TextWhite)
                            }
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Black)
                                    .padding(3.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_tamaps_logo),
                                    contentDescription = "TA MAPS logo",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(color = TextWhite, fontWeight = FontWeight.ExtraBold)) { append("TA ") }
                                        withStyle(SpanStyle(color = NeonBlue, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic)) { append("MAPS") }
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "Explore Without Limits.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldAccent,
                                    fontStyle = FontStyle.Italic,
                                    maxLines = 1,
                                )
                            }

                            IconButton(
                                onClick = { showNotificationsSheet = true },
                                modifier = Modifier.testTag("home_notifications_button"),
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (announcements.isNotEmpty()) {
                                            Badge(containerColor = ErrorRed, contentColor = TextWhite) {
                                                Text("${announcements.size}")
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Notifications, contentDescription = "Notifications & alerts", tint = TextWhite)
                                }
                            }

                            IconButton(
                                onClick = onOpenProfile,
                                modifier = Modifier.testTag("home_profile_button"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(MidnightBlue)
                                        .border(1.4.dp, NeonBlue, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = "My Profile", tint = TextWhite, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        // Welcome Back Card matching theme
                        Surface(
                            shape = RoundedCornerShape(TaMapsRadii.medium),
                            color = MidnightBlue.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth(0.76f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.5.dp)
                                        .height(30.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(NeonBlue)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    val firstName = profile?.fullName?.substringBefore(" ")?.takeIf { it.isNotBlank() }
                                    Text(
                                        text = if (firstName != null) "Welcome Back, $firstName!" else "Welcome Back!",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Find • Navigate • Explore",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldAccent,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }

                        // Prominent Search Bar
                        Surface(
                            shape = RoundedCornerShape(TaMapsRadii.pill),
                            color = DeepNavy.copy(alpha = 0.88f),
                            border = BorderStroke(1.3.dp, NeonCardBorder),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("home_search_bar")
                                .clickable(onClick = onOpenSearch),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "Search", tint = TextWhite, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Search places, cities, roads and destinations...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = onOpenSearch,
                                    modifier = Modifier.testTag("home_voice_search_button"),
                                ) {
                                    Icon(Icons.Default.Mic, contentDescription = "Voice & quick search", tint = NeonBlue)
                                }
                            }
                        }
                    }
                }

                // Body Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TaMapsSpacing.md, vertical = TaMapsSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (settings.offlineModeOnly || !appViewModel.isNetworkConnected()) {
                        OfflineStatusBanner(message = "Offline Mode Active — Local Pakistan gazetteer & saved maps active")
                    }

                    // 2. Large Interactive Pakistan Map Preview with Overlays
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(TaMapsRadii.large))
                            .border(1.3.dp, NeonCardBorder, RoundedCornerShape(TaMapsRadii.large)),
                    ) {
                        TaMapsLibreMapView(
                            cameraState = camera,
                            layerMode = layerMode,
                            darkMapAppearance = isDark,
                            gpsLat = gps.latitude,
                            gpsLon = gps.longitude,
                            places = searchResults.take(12),
                            routePoints = activeRoute?.geometryPoints ?: emptyList(),
                            alternativeRoutePoints = altRoutes,
                            destinationPlace = navDestination,
                            parkingSpot = savedParking,
                            roadReports = roadReports,
                            isGpsLive = gps.isLiveGps,
                            gpsAccuracyMeters = gps.accuracyMeters,
                            onMapTap = { _, _ -> onOpenMainMap() },
                            modifier = Modifier.fillMaxSize(),
                        )

                        // Weather Chip (Top Left)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DeepNavy.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("home_weather_chip")
                                .clickable(onClick = onOpenWeather),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if ((weather?.weatherCode ?: 0) <= 2) Icons.Default.WbSunny else Icons.Default.Cloud,
                                    contentDescription = "Weather",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column {
                                    Text(
                                        text = weather?.let { "${it.temperatureC.toInt()}°C" } ?: "Weather",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextWhite,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = weather?.locationName ?: "Islamabad",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                    )
                                }
                            }
                        }

                        // Right Map Controls (Layers, Compass, +/- , Fullscreen)
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            HomeMapCircleBtn(
                                onClick = { activePopup = MainMapPopupType.LAYERS },
                                description = "Map Layers",
                            ) {
                                Icon(Icons.Default.Layers, contentDescription = null, tint = TextWhite, modifier = Modifier.size(18.dp))
                            }
                            HomeMapCircleBtn(
                                onClick = { appViewModel.resetNorth() },
                                description = "Compass",
                            ) {
                                Icon(Icons.Default.Explore, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp).rotate(-compassBearing))
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = DeepNavy.copy(alpha = 0.88f),
                                border = BorderStroke(1.dp, NeonCardBorder),
                            ) {
                                Column {
                                    IconButton(onClick = { appViewModel.zoomIn() }) {
                                        Icon(Icons.Default.Add, contentDescription = "Zoom in", tint = TextWhite, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { appViewModel.zoomOut() }) {
                                        Icon(Icons.Default.Remove, contentDescription = "Zoom out", tint = TextWhite, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        // Full-screen Map Toggle (Bottom Right)
                        HomeMapCircleBtn(
                            onClick = onOpenMainMap,
                            description = "Open full screen map",
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                                .testTag("home_fullscreen_map_button"),
                        ) {
                            Icon(Icons.Default.Fullscreen, contentDescription = null, tint = TextWhite, modifier = Modifier.size(20.dp))
                        }

                        // My Location Pill (Bottom Left)
                        val homeGpsStatusLabel = when {
                            !hasPermission -> "Allow GPS"
                            !isDeviceLocationEnabled -> "GPS Off"
                            gps.isLiveGps && hasPreciseLocation -> "My Location • ±${gps.accuracyMeters.toInt()}m"
                            gps.isLiveGps -> "Approx • ±${gps.accuracyMeters.toInt()}m"
                            else -> "My Location"
                        }
                        Surface(
                            shape = RoundedCornerShape(TaMapsRadii.pill),
                            color = DeepNavy.copy(alpha = 0.9f),
                            border = BorderStroke(1.2.dp, if (gps.isLiveGps) SuccessGreen else NeonBlue),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("home_my_location_pill")
                                .clickable { triggerHomeMyLocation() },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    Icons.Default.MyLocation,
                                    contentDescription = null,
                                    tint = if (gps.isLiveGps) SuccessGreen else if (!hasPermission || !isDeviceLocationEnabled) WarningAmber else NeonBlue,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(homeGpsStatusLabel, style = MaterialTheme.typography.labelMedium, color = TextWhite, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    // Quick Home / Work / Saved / Recent / Share Location Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        QuickAccessChip(
                            icon = Icons.Default.Home,
                            label = if (homeSaved != null) "Home • ${homeSaved.name.take(12)}" else "Set Home",
                            tint = GoldAccent,
                            onClick = {
                                if (homeSaved != null) {
                                    onStartDirections(
                                        PlaceItem(
                                            id = homeSaved.id,
                                            name = homeSaved.name,
                                            address = homeSaved.address,
                                            category = homeSaved.category,
                                            province = homeSaved.province,
                                            latitude = homeSaved.latitude,
                                            longitude = homeSaved.longitude,
                                        )
                                    )
                                } else onOpenSavedPlaces()
                            },
                        )
                        QuickAccessChip(
                            icon = Icons.Default.Work,
                            label = if (workSaved != null) "Work • ${workSaved.name.take(12)}" else "Set Work",
                            tint = NeonBlue,
                            onClick = {
                                if (workSaved != null) {
                                    onStartDirections(
                                        PlaceItem(
                                            id = workSaved.id,
                                            name = workSaved.name,
                                            address = workSaved.address,
                                            category = workSaved.category,
                                            province = workSaved.province,
                                            latitude = workSaved.latitude,
                                            longitude = workSaved.longitude,
                                        )
                                    )
                                } else onOpenSavedPlaces()
                            },
                        )
                        QuickAccessChip(
                            icon = Icons.Default.Bookmark,
                            label = "Saved (${savedPlaces.size})",
                            tint = SuccessGreen,
                            onClick = onOpenSavedPlaces,
                        )
                        QuickAccessChip(
                            icon = Icons.Default.History,
                            label = if (recentSearches.isNotEmpty()) "Recent: ${recentSearches.first().query.take(12)}" else "History",
                            tint = NeonBlue,
                            onClick = onOpenHistory,
                        )
                        QuickAccessChip(
                            icon = Icons.Default.ShareLocation,
                            label = "Share & SOS",
                            tint = ErrorRed,
                            onClick = onOpenLocationSharing,
                        )
                        QuickAccessChip(
                            icon = Icons.Default.DirectionsCar,
                            label = if (savedParking != null) "Parked Car" else "Save Parking",
                            tint = GoldAccent,
                            onClick = onOpenLocationSharing,
                        )
                    }

                    // 3. Explore Places Cyan-Bordered Card (6 Colorful Squares + More >)
                    GlassPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = NeonCardBorder,
                        contentPadding = 12.dp,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                                Text("Explore Places", style = MaterialTheme.typography.titleMedium, color = taPrimaryTextColor(), fontWeight = FontWeight.Bold)
                            }
                            TextButton(
                                onClick = { showAllCategoriesSheet = true },
                                modifier = Modifier.testTag("home_explore_more_button"),
                            ) {
                                Text("More", color = NeonBlue, fontWeight = FontWeight.SemiBold)
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = NeonBlue, modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        val primarySix = listOf(
                            Triple(PoiCategory.RESTAURANT, Icons.Default.Restaurant, Color(0xFFEA8A1A)),
                            Triple(PoiCategory.HOSPITAL, Icons.Default.LocalHospital, Color(0xFFE63946)),
                            Triple(PoiCategory.PETROL, Icons.Default.LocalGasStation, Color(0xFF1DB954)),
                            Triple(PoiCategory.HOTEL, Icons.Default.Hotel, Color(0xFF6C4CEB)),
                            Triple(PoiCategory.ATM, Icons.Default.LocalAtm, Color(0xFF168BFF)),
                            Triple(PoiCategory.SHOPPING, Icons.Default.ShoppingBag, Color(0xFFE9358C)),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            primarySix.forEach { (cat, icon, bg) ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onOpenNearbyCategory(cat) }
                                        .padding(vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(bg),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(icon, contentDescription = cat.label, tint = TextWhite, modifier = Modifier.size(24.dp))
                                    }
                                    Spacer(Modifier.height(5.dp))
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = taPrimaryTextColor(),
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    // 4. Three Vibrant Gradient Action Cards (Navigate, Satellite View, Offline Maps)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GradientActionCard(
                            title = "Navigate",
                            subtitle = "Get Directions",
                            icon = Icons.Default.Navigation,
                            gradient = TaMapsGradients.blueAction,
                            onClick = onOpenRoutePlanner,
                            modifier = Modifier.weight(1f).testTag("home_navigate_card"),
                        )
                        GradientActionCard(
                            title = "Satellite View",
                            subtitle = "Explore Earth",
                            icon = Icons.Default.SatelliteAlt,
                            gradient = TaMapsGradients.emeraldAction,
                            onClick = onOpenSatellite,
                            modifier = Modifier.weight(1f).testTag("home_satellite_card"),
                        )
                        GradientActionCard(
                            title = "Offline Maps",
                            subtitle = "Download Maps",
                            icon = Icons.Default.CloudDownload,
                            gradient = TaMapsGradients.amberAction,
                            onClick = onOpenOfflineMaps,
                            modifier = Modifier.weight(1f).testTag("home_offline_card"),
                        )
                    }

                    // 5. Sheru Guidance Scenic Banner matching theme
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(TaMapsRadii.large))
                            .background(MidnightBlue)
                            .border(1.2.dp, NeonCardBorder, RoundedCornerShape(TaMapsRadii.large))
                            .clickable { showGuidanceSheet = true },
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_pakistan_hero),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize().alpha(0.32f),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_sheru_bhai),
                                contentDescription = "Sheru Guidance mascot",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.5.dp, GoldAccent, RoundedCornerShape(16.dp)),
                            )
                            Surface(
                                shape = RoundedCornerShape(TaMapsRadii.medium),
                                color = DeepNavy.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.55f)),
                                modifier = Modifier.weight(1f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Sheru Guidance",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = GoldAccent,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "Tap on Navigate to start your journey!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextWhite,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = ElectricBlue.copy(alpha = 0.35f),
                                        border = BorderStroke(1.dp, NeonBlue),
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("home_sheru_speak_button")
                                            .clickable {
                                                appViewModel.speakMessage("Welcome to TA MAPS! Tap on Navigate to start your journey.")
                                            },
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.VolumeUp, contentDescription = "Read Sheru tip aloud", tint = NeonBlue, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 6. Nearby Places Visual Horizontal Strip (Mosques, Parks, Tourist Places, Universities, Govt. Offices)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Place, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                            Text("Nearby Places", style = MaterialTheme.typography.titleMedium, color = taPrimaryTextColor(), fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { onOpenNearbyCategory(PoiCategory.MOSQUE) }) {
                            Text("See All >", color = NeonBlue, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    val nearbyHighlights = listOf(
                        Triple(PoiCategory.MOSQUE, Icons.Default.Mosque, Color(0xFF1A7A5E)),
                        Triple(PoiCategory.PARK, Icons.Default.Park, Color(0xFF288A43)),
                        Triple(PoiCategory.ATTRACTION, Icons.Default.Explore, Color(0xFF9E6E2B)),
                        Triple(PoiCategory.UNIVERSITY, Icons.Default.AccountBalance, Color(0xFF2D599E)),
                        Triple(PoiCategory.GOVT_OFFICE, Icons.Default.AccountBalance, Color(0xFF475C7A)),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        nearbyHighlights.forEach { (cat, icon, tint) ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MidnightBlue,
                                border = BorderStroke(1.2.dp, NeonCardBorder.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .width(114.dp)
                                    .height(104.dp)
                                    .clickable { onOpenNearbyCategory(cat) },
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_pakistan_hero),
                                        contentDescription = cat.label,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().alpha(0.38f),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Brush.verticalGradient(listOf(tint.copy(alpha = 0.25f), DeepNavy.copy(alpha = 0.92f))))
                                    )
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .padding(bottom = 18.dp)
                                            .size(28.dp),
                                    )
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextWhite,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .background(DeepNavy.copy(alpha = 0.72f))
                                            .padding(horizontal = 6.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    // Popups & Sheets
    MainMapActionPopupSheet(
        popupType = activePopup,
        gps = gps,
        activeLayer = layerMode,
        weather = weather,
        roadReports = roadReports,
        quickRoutePlaces = searchResults,
        selectedPlace = null,
        onDismiss = { activePopup = MainMapPopupType.NONE },
        onCenterGps = { appViewModel.centerOnGps() },
        onSelectLayer = { appViewModel.setMapLayer(it) },
        onOpenExploreScreen = { showAllCategoriesSheet = true },
        onSelectNearbyCategory = onOpenNearbyCategory,
        onOpenNearbyAll = { onOpenNearbyCategory(PoiCategory.RESTAURANT) },
        onStartRouteTo = onStartDirections,
        onOpenSearch = onOpenSearch,
        onOpenWeatherFull = onOpenWeather,
        onOpenTrafficFull = onOpenTraffic,
        onSavePlaceConfirm = { _, _, _ -> },
    )

    if (showAllCategoriesSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAllCategoriesSheet = false },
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
                Text("Explore All Categories in Pakistan", style = MaterialTheme.typography.titleLarge, color = GoldAccent)
                PoiCategory.entries.chunked(3).forEach { rowCats ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowCats.forEach { cat ->
                            val (icon, tint) = poiCategoryVisual(cat)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 82.dp)
                                    .clickable {
                                        showAllCategoriesSheet = false
                                        onOpenNearbyCategory(cat)
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = DeepNavy,
                                border = BorderStroke(1.dp, tint.copy(alpha = 0.55f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Icon(icon, contentDescription = cat.label, tint = tint, modifier = Modifier.size(24.dp))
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
                        repeat(3 - rowCats.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }

    if (showNotificationsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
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
                Text("Alerts & Road Advisories", style = MaterialTheme.typography.titleLarge, color = GoldAccent)
                if (announcements.isEmpty() && roadReports.none { it.active }) {
                    Text("No active alerts or traffic notices right now.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                } else {
                    announcements.forEach { ann ->
                        GlassPanel(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                            Text(ann.title, style = MaterialTheme.typography.titleSmall, color = GoldAccent)
                            if (ann.subtitle.isNotBlank()) {
                                Text(ann.subtitle, style = MaterialTheme.typography.bodySmall, color = TextWhite)
                            }
                        }
                    }
                    roadReports.filter { it.active }.take(4).forEach { rep ->
                        GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = WarningAmber.copy(alpha = 0.55f), contentPadding = 12.dp) {
                            Text("${rep.roadName} (${rep.city})", style = MaterialTheme.typography.titleSmall, color = WarningAmber)
                            Text(rep.description.ifBlank { rep.title }, style = MaterialTheme.typography.bodySmall, color = TextWhite)
                        }
                    }
                }
            }
        }
    }

    if (showGuidanceSheet) {
        SheruGuidanceModalSheet(
            guidance = homeGuidance,
            onDismiss = { showGuidanceSheet = false },
            onSpeakSummary = { appViewModel.speakMessage(it) },
            onOpenFullGuide = onOpenSheruGuide,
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
                }) { Text("Sign Out", color = ErrorRed) }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) { Text("Cancel", color = TextSecondary) }
            },
        )
    }

    if (showPermissionSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionSettingsDialog = false },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text("Location Permission Needed") },
            text = { Text("Location permission is disabled for TA MAPS. Open App Settings to enable Precise or Approximate Location access.") },
            confirmButton = {
                TextButton(onClick = {
                    showPermissionSettingsDialog = false
                    openAppLocationPermissionSettings(context)
                }) { Text("App Settings", color = GoldAccent) }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionSettingsDialog = false }) { Text("Later", color = TextSecondary) }
            },
        )
    }

    if (showGpsDisabledDialog) {
        AlertDialog(
            onDismissRequest = { showGpsDisabledDialog = false },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text("Turn On Device GPS") },
            text = { Text("Your Android device Location service is currently turned off. Enable Location to see your live GPS coordinates on TA MAPS.") },
            confirmButton = {
                TextButton(onClick = {
                    showGpsDisabledDialog = false
                    openDeviceLocationSourceSettings(context)
                }) { Text("Location Settings", color = GoldAccent) }
            },
            dismissButton = {
                TextButton(onClick = { showGpsDisabledDialog = false }) { Text("Cancel", color = TextSecondary) }
            },
        )
    }
}

@Composable
private fun HomeMapCircleBtn(
    onClick: () -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier
            .size(48.dp)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = DeepNavy.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, NeonCardBorder),
        shadowElevation = 6.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun QuickAccessChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    Surface(
        shape = RoundedCornerShape(TaMapsRadii.pill),
        color = if (isDark) MidnightBlue else Color.White,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.5f)),
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = taPrimaryTextColor(), maxLines = 1)
        }
    }
}

@Composable
private fun GradientActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradient: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 108.dp)
            .clip(RoundedCornerShape(TaMapsRadii.medium))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(TaMapsRadii.medium),
        color = Color.Transparent,
        border = BorderStroke(1.dp, TextWhite.copy(alpha = 0.25f)),
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier
                .background(gradient)
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = title, tint = TextWhite, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextWhite,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "$subtitle >",
                style = MaterialTheme.typography.labelSmall,
                color = TextWhite.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
