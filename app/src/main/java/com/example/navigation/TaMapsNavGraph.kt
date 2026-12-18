package com.example.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.firebase.TaMapsFirestoreRepository
import com.example.data.firebase.authStateFlow
import com.example.ui.components.AdaptiveMainShell
import com.example.ui.components.MainNavTab
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AdminConfigScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminMapsScreen
import com.example.ui.screens.AdminModerationScreen
import com.example.ui.screens.AdminReportsScreen
import com.example.ui.screens.AdminUsersScreen
import com.example.ui.screens.CommunityContributionScreen
import com.example.ui.screens.HelpSupportScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LocationHistoryScreen
import com.example.ui.screens.LocationSharingScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MainMapScreen
import com.example.ui.screens.Map3DScreen
import com.example.ui.screens.MapManagerScreen
import com.example.ui.screens.MapTypesScreen
import com.example.ui.screens.MoreMenuScreen
import com.example.ui.screens.NavigationScreen
import com.example.ui.screens.NearbyPlacesScreen
import com.example.ui.screens.OfflineMapsScreen
import com.example.ui.screens.PlaceDetailsScreen
import com.example.ui.screens.RegistrationScreen
import com.example.ui.screens.RoutePlanningScreen
import com.example.ui.screens.SatelliteScreen
import com.example.ui.screens.SavedPlacesScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SheruGuidanceScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TrafficScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.screens.WeatherScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.CloudUserViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun TaMapsRootNav(
    appViewModel: AppViewModel,
) {
    val currentUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(
        initialValue = Firebase.auth.currentUser
    )
    var splashCompleted by remember { mutableStateOf(false) }

    if (!splashCompleted) {
        SplashScreen(
            onInitializationComplete = { splashCompleted = true }
        )
        return
    }

    if (currentUser == null) {
        UnauthenticatedNavGraph(
            onSignedIn = { /* Firebase.auth.authStateFlow() automatically swaps to authenticated graph */ }
        )
    } else {
        val uid = currentUser!!.uid
        key(uid) {
            val context = LocalContext.current
            val repository = remember(uid) { TaMapsFirestoreRepository(context.applicationContext) }
            val cloudViewModel: CloudUserViewModel = viewModel(
                key = "cloud_$uid",
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return CloudUserViewModel(repository, uid) as T
                    }
                },
            )
            AuthenticatedNavGraph(
                appViewModel = appViewModel,
                cloudViewModel = cloudViewModel,
            )
        }
    }
}

@Composable
private fun UnauthenticatedNavGraph(
    onSignedIn: () -> Unit,
) {
    val navController = rememberNavController()
    val reduceMotion = LocalReduceMotion.current

    NavHost(
        navController = navController,
        startDestination = WelcomeRoute,
        enterTransition = { if (reduceMotion) EnterTransition.None else fadeIn(tween(220)) },
        exitTransition = { if (reduceMotion) ExitTransition.None else fadeOut(tween(180)) },
    ) {
        composable<WelcomeRoute> {
            WelcomeScreen(
                onGetStarted = { navController.navigate(RegisterRoute) },
                onSignIn = { navController.navigate(LoginRoute) },
            )
        }
        composable<LoginRoute> {
            LoginScreen(
                onBack = { navController.popBackStack() },
                onNavigateToRegister = { navController.navigate(RegisterRoute) },
                onAuthSuccess = onSignedIn,
            )
        }
        composable<RegisterRoute> {
            RegistrationScreen(
                onBack = { navController.popBackStack() },
                onNavigateToLogin = { navController.navigate(LoginRoute) },
                onAuthSuccess = onSignedIn,
            )
        }
    }
}

@Composable
private fun AuthenticatedNavGraph(
    appViewModel: AppViewModel,
    cloudViewModel: CloudUserViewModel,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val dest = backStackEntry?.destination
    val reduceMotion = LocalReduceMotion.current

    val snackbarHostState = remember { SnackbarHostState() }
    val cloudMessage by cloudViewModel.actionMessage.collectAsStateWithLifecycle()
    val offlineMessage by appViewModel.offlineMessage.collectAsStateWithLifecycle()
    val selectedPlace by appViewModel.selectedPlace.collectAsStateWithLifecycle()

    LaunchedEffect(cloudMessage) {
        cloudMessage?.let {
            snackbarHostState.showSnackbar(it)
            cloudViewModel.clearMessage()
        }
    }

    LaunchedEffect(offlineMessage) {
        offlineMessage?.let {
            snackbarHostState.showSnackbar(it)
            appViewModel.clearOfflineMessage()
        }
    }

    val currentTab: MainNavTab? = when {
        dest?.hasRoute<HomeRoute>() == true -> MainNavTab.HOME
        dest?.hasRoute<MainMapRoute>() == true -> MainNavTab.MAP
        dest?.hasRoute<ExploreRoute>() == true -> MainNavTab.EXPLORE
        dest?.hasRoute<SavedPlacesRoute>() == true -> MainNavTab.SAVED
        dest?.hasRoute<MoreMenuRoute>() == true -> MainNavTab.MORE
        else -> null
    }

    fun navigateTopTab(tab: MainNavTab) {
        val targetRoute: Any = when (tab) {
            MainNavTab.HOME -> HomeRoute
            MainNavTab.MAP -> MainMapRoute
            MainNavTab.EXPLORE -> ExploreRoute
            MainNavTab.SAVED -> SavedPlacesRoute
            MainNavTab.MORE -> MoreMenuRoute
        }
        navController.navigate(targetRoute) {
            popUpTo(HomeRoute) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = DeepNavy,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { _ ->
        val navGraphContent: @Composable () -> Unit = {
            NavHost(
                navController = navController,
                startDestination = HomeRoute,
                enterTransition = { if (reduceMotion) EnterTransition.None else fadeIn(tween(200)) },
                exitTransition = { if (reduceMotion) ExitTransition.None else fadeOut(tween(160)) },
            ) {
                composable<HomeRoute> {
                    HomeDashboardScreen(
                        appViewModel = appViewModel,
                        cloudViewModel = cloudViewModel,
                        onOpenMainMap = { navigateTopTab(MainNavTab.MAP) },
                        onOpenSearch = { navController.navigate(SearchRoute) },
                        onOpenRoutePlanner = { navController.navigate(RoutePlanningRoute) },
                        onOpenSatellite = { navController.navigate(SatelliteRoute) },
                        onOpenOfflineMaps = { navController.navigate(OfflineMapsRoute) },
                        onOpenWeather = { navController.navigate(WeatherRoute) },
                        onOpenTraffic = { navController.navigate(TrafficRoute) },
                        onOpenNearbyCategory = { cat ->
                            appViewModel.refreshNearbyPlaces(cat)
                            navController.navigate(NearbyPlacesRoute)
                        },
                        onOpenSavedPlaces = { navigateTopTab(MainNavTab.SAVED) },
                        onOpenHistory = { navController.navigate(LocationHistoryRoute) },
                        onOpenLocationSharing = { navController.navigate(LocationSharingRoute) },
                        onOpenMapManager = { navController.navigate(MapManagerRoute) },
                        onOpenCommunity = { navController.navigate(CommunityRoute) },
                        onOpenProfile = { navController.navigate(UserProfileRoute) },
                        onOpenSettings = { navController.navigate(SettingsRoute) },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("Home")) },
                        onOpenHelp = { navController.navigate(HelpSupportRoute) },
                        onOpenAbout = { navController.navigate(AboutRoute) },
                        onStartDirections = { place ->
                            appViewModel.calculateRoutesTo(place)
                            navController.navigate(NavigationRoute)
                        },
                    )
                }

                composable<MainMapRoute> {
                    MainMapScreen(
                        appViewModel = appViewModel,
                        cloudViewModel = cloudViewModel,
                        onOpenSearch = { navController.navigate(SearchRoute) },
                        onOpenLayers = { navigateTopTab(MainNavTab.EXPLORE) },
                        onOpenWeather = { navController.navigate(WeatherRoute) },
                        onOpenTraffic = { navController.navigate(TrafficRoute) },
                        onOpenNearbyCategory = { cat ->
                            appViewModel.refreshNearbyPlaces(cat)
                            navController.navigate(NearbyPlacesRoute)
                        },
                        onOpenPlaceDetails = { place ->
                            appViewModel.selectPlace(place)
                            navController.navigate(PlaceDetailsRoute)
                        },
                        onStartDirections = { place ->
                            appViewModel.calculateRoutesTo(place)
                            navController.navigate(NavigationRoute)
                        },
                        onOpenSheruAssistant = {
                            navController.navigate(SheruGuidanceRoute("MainMap"))
                        },
                        onOpenSavedPlaces = { navigateTopTab(MainNavTab.SAVED) },
                        onOpenOfflineMaps = { navController.navigate(OfflineMapsRoute) },
                        onOpenMapManager = { navController.navigate(MapManagerRoute) },
                        onOpenHistory = { navController.navigate(LocationHistoryRoute) },
                        onOpenCommunity = { navController.navigate(CommunityRoute) },
                        onOpenProfile = { navController.navigate(UserProfileRoute) },
                        onOpenSettings = { navController.navigate(SettingsRoute) },
                        onOpenHelp = { navController.navigate(HelpSupportRoute) },
                        onOpenAbout = { navController.navigate(AboutRoute) },
                        onOpenHome = { navigateTopTab(MainNavTab.HOME) },
                        onOpenLocationSharing = { navController.navigate(LocationSharingRoute) },
                    )
                }

                composable<ExploreRoute> {
                    MapTypesScreen(
                        appViewModel = appViewModel,
                        onBack = null,
                        onOpenSatellite = { navController.navigate(SatelliteRoute) },
                        onOpen3D = { navController.navigate(Map3DRoute) },
                        onOpenNearby = { navController.navigate(NearbyPlacesRoute) },
                        onOpenWeather = { navController.navigate(WeatherRoute) },
                        onOpenTraffic = { navController.navigate(TrafficRoute) },
                        onOpenOfflineMaps = { navController.navigate(OfflineMapsRoute) },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("MapTypes")) },
                    )
                }

                composable<NavigationRoute> {
                    NavigationScreen(
                        appViewModel = appViewModel,
                        cloudViewModel = cloudViewModel,
                        onBack = { navController.popBackStack() },
                        onPickDestination = { navController.navigate(SearchRoute) },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("Navigation")) },
                        onOpenRoutePlanner = { navController.navigate(RoutePlanningRoute) },
                    )
                }

                composable<RoutePlanningRoute> {
                    RoutePlanningScreen(
                        appViewModel = appViewModel,
                        onBack = { navController.popBackStack() },
                        onPickDestination = { navController.navigate(SearchRoute) },
                        onStartNavigation = { navController.navigate(NavigationRoute) },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("RoutePlanning")) },
                    )
                }

                composable<LocationSharingRoute> {
                    LocationSharingScreen(
                        appViewModel = appViewModel,
                        onBack = { navController.popBackStack() },
                        onNavigateToParking = { carPlace ->
                            appViewModel.calculateRoutesTo(carPlace)
                            navController.navigate(NavigationRoute)
                        },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("LocationSharing")) },
                    )
                }

                composable<SavedPlacesRoute> {
                    SavedPlacesScreen(
                        appViewModel = appViewModel,
                        cloudViewModel = cloudViewModel,
                        onBack = null,
                        onOpenPlaceDetails = { place ->
                            appViewModel.selectPlace(place)
                            navController.navigate(PlaceDetailsRoute)
                        },
                        onDirections = { place ->
                            appViewModel.calculateRoutesTo(place)
                            navController.navigate(NavigationRoute)
                        },
                        onExploreSearch = { navController.navigate(SearchRoute) },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("SavedPlaces")) },
                    )
                }

                composable<MoreMenuRoute> {
                    MoreMenuScreen(
                        cloudViewModel = cloudViewModel,
                        onOpenOfflineMaps = { navController.navigate(OfflineMapsRoute) },
                        onOpenMapManager = { navController.navigate(MapManagerRoute) },
                        onOpenSatellite = { navController.navigate(SatelliteRoute) },
                        onOpen3D = { navController.navigate(Map3DRoute) },
                        onOpenWeather = { navController.navigate(WeatherRoute) },
                        onOpenTraffic = { navController.navigate(TrafficRoute) },
                        onOpenHistory = { navController.navigate(LocationHistoryRoute) },
                        onOpenCommunity = { navController.navigate(CommunityRoute) },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("MainMap")) },
                        onOpenProfile = { navController.navigate(UserProfileRoute) },
                        onOpenSettings = { navController.navigate(SettingsRoute) },
                        onOpenHelp = { navController.navigate(HelpSupportRoute) },
                        onOpenAbout = { navController.navigate(AboutRoute) },
                        onOpenAdmin = { navController.navigate(AdminDashboardRoute) },
                        onOpenRoutePlanner = { navController.navigate(RoutePlanningRoute) },
                        onOpenLocationSharing = { navController.navigate(LocationSharingRoute) },
                    )
                }

                composable<SearchRoute> {
                    SearchScreen(
                        appViewModel = appViewModel,
                        cloudViewModel = cloudViewModel,
                        onBack = { navController.popBackStack() },
                        onSelectPlace = { place ->
                            appViewModel.selectPlace(place)
                            navController.navigate(PlaceDetailsRoute)
                        },
                        onDirections = { place ->
                            appViewModel.calculateRoutesTo(place)
                            navController.navigate(NavigationRoute)
                        },
                        onOpenSheru = { navController.navigate(SheruGuidanceRoute("Search")) },
                    )
                }

                composable<PlaceDetailsRoute> {
                    val place = selectedPlace
                    if (place != null) {
                        PlaceDetailsScreen(
                            place = place,
                            appViewModel = appViewModel,
                            cloudViewModel = cloudViewModel,
                            onBack = { navController.popBackStack() },
                            onDirections = { target ->
                                appViewModel.calculateRoutesTo(target)
                                navController.navigate(NavigationRoute)
                            },
                            onOpenNearby = { navController.navigate(NearbyPlacesRoute) },
                            onSuggestEdit = { navController.navigate(CommunityRoute) },
                        )
                    } else {
                        Box(Modifier.fillMaxSize())
                    }
                }

                composable<SatelliteRoute> {
                    SatelliteScreen(
                        appViewModel = appViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenOfflineMaps = { navController.navigate(OfflineMapsRoute) },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("Satellite")) },
                    )
                }

                composable<Map3DRoute> {
                    Map3DScreen(
                        appViewModel = appViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("Map3D")) },
                    )
                }

                composable<NearbyPlacesRoute> {
                    NearbyPlacesScreen(
                        appViewModel = appViewModel,
                        onBack = { navController.popBackStack() },
                        onSelectPlace = { place ->
                            appViewModel.selectPlace(place)
                            navController.navigate(PlaceDetailsRoute)
                        },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("NearbyPlaces")) },
                    )
                }

                composable<OfflineMapsRoute> {
                    OfflineMapsScreen(
                        appViewModel = appViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenMapManager = { navController.navigate(MapManagerRoute) },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("OfflineMaps")) },
                    )
                }

                composable<MapManagerRoute> {
                    MapManagerScreen(
                        appViewModel = appViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenOfflineMaps = { navController.navigate(OfflineMapsRoute) },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("MapManager")) },
                    )
                }

                composable<WeatherRoute> {
                    WeatherScreen(
                        appViewModel = appViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("Weather")) },
                    )
                }

                composable<TrafficRoute> {
                    TrafficScreen(
                        appViewModel = appViewModel,
                        cloudViewModel = cloudViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("Traffic")) },
                    )
                }

                composable<LocationHistoryRoute> {
                    LocationHistoryScreen(
                        appViewModel = appViewModel,
                        cloudViewModel = cloudViewModel,
                        onBack = { navController.popBackStack() },
                        onSelectPlace = { place ->
                            appViewModel.selectPlace(place)
                            navController.navigate(PlaceDetailsRoute)
                        },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("LocationHistory")) },
                    )
                }

                composable<CommunityRoute> {
                    CommunityContributionScreen(
                        appViewModel = appViewModel,
                        cloudViewModel = cloudViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("Community")) },
                    )
                }

                composable<UserProfileRoute> {
                    UserProfileScreen(
                        appViewModel = appViewModel,
                        cloudViewModel = cloudViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenAdmin = { navController.navigate(AdminDashboardRoute) },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("UserProfile")) },
                        onSignedOut = { /* authStateFlow switches to WelcomeRoute */ },
                    )
                }

                composable<SettingsRoute> {
                    SettingsScreen(
                        appViewModel = appViewModel,
                        cloudViewModel = cloudViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenAbout = { navController.navigate(AboutRoute) },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("Settings")) },
                    )
                }

                composable<SheruGuidanceRoute> { entry ->
                    val route = entry.toRoute<SheruGuidanceRoute>()
                    SheruGuidanceScreen(
                        initialScreenId = route.screenId,
                        appViewModel = appViewModel,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<HelpSupportRoute> {
                    HelpSupportScreen(
                        appViewModel = appViewModel,
                        cloudViewModel = cloudViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenSheruGuide = { navController.navigate(SheruGuidanceRoute("HelpSupport")) },
                    )
                }

                composable<AboutRoute> {
                    AboutScreen(onBack = { navController.popBackStack() })
                }

                composable<AdminDashboardRoute> {
                    AdminDashboardScreen(
                        cloudViewModel = cloudViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenUsers = { navController.navigate(AdminUsersRoute) },
                        onOpenMaps = { navController.navigate(AdminMapsRoute) },
                        onOpenModeration = { navController.navigate(AdminModerationRoute) },
                        onOpenReports = { navController.navigate(AdminReportsRoute) },
                        onOpenConfig = { navController.navigate(AdminConfigRoute) },
                    )
                }

                composable<AdminUsersRoute> {
                    AdminUsersScreen(
                        cloudViewModel = cloudViewModel,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<AdminMapsRoute> {
                    AdminMapsScreen(
                        appViewModel = appViewModel,
                        cloudViewModel = cloudViewModel,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<AdminModerationRoute> {
                    AdminModerationScreen(
                        cloudViewModel = cloudViewModel,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<AdminReportsRoute> {
                    AdminReportsScreen(
                        cloudViewModel = cloudViewModel,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<AdminConfigRoute> {
                    AdminConfigScreen(
                        cloudViewModel = cloudViewModel,
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }

        if (currentTab != null) {
            AdaptiveMainShell(
                currentTab = currentTab,
                onSelectTab = ::navigateTopTab,
            ) { _ ->
                navGraphContent()
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                navGraphContent()
            }
        }
    }
}
