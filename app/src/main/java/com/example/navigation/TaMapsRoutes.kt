package com.example.navigation

import kotlinx.serialization.Serializable

object TaMapsRouteIds {
    const val ROUTE_SPLASH = "splash"
    const val ROUTE_WELCOME = "welcome"
    const val ROUTE_LOGIN = "login"
    const val ROUTE_REGISTER = "register"
    const val ROUTE_MAIN_MAP = "main_map"
    const val ROUTE_SEARCH = "search"
    const val ROUTE_PLACE_DETAILS = "place_details"
    const val ROUTE_NAVIGATION = "navigation"
    const val ROUTE_MAP_TYPES = "map_types"
    const val ROUTE_SATELLITE = "satellite"
    const val ROUTE_MAP_3D = "map_3d"
    const val ROUTE_NEARBY = "nearby_places"
    const val ROUTE_OFFLINE_MAPS = "offline_maps"
    const val ROUTE_MAP_MANAGER = "map_manager"
    const val ROUTE_WEATHER = "weather"
    const val ROUTE_TRAFFIC = "traffic"
    const val ROUTE_SAVED_PLACES = "saved_places"
    const val ROUTE_LOCATION_HISTORY = "location_history"
    const val ROUTE_COMMUNITY = "community"
    const val ROUTE_MORE_MENU = "more_menu"
    const val ROUTE_PROFILE = "user_profile"
    const val ROUTE_SETTINGS = "settings"
    const val ROUTE_SHERU_GUIDANCE = "sheru_guidance"
    const val ROUTE_HELP_SUPPORT = "help_support"
    const val ROUTE_ABOUT = "about"
    const val ROUTE_ADMIN_DASHBOARD = "admin_dashboard"
    const val ROUTE_ADMIN_USERS = "admin_users"
    const val ROUTE_ADMIN_MAPS = "admin_maps"
    const val ROUTE_ADMIN_MODERATION = "admin_moderation"
    const val ROUTE_ADMIN_REPORTS = "admin_reports"
    const val ROUTE_ADMIN_CONFIG = "admin_config"
}

@Serializable object SplashRoute
@Serializable object WelcomeRoute
@Serializable object LoginRoute
@Serializable object RegisterRoute

@Serializable object HomeRoute
@Serializable object MainMapRoute
@Serializable object ExploreRoute
@Serializable object NavigationRoute
@Serializable object SavedPlacesRoute
@Serializable object MoreMenuRoute

@Serializable object SearchRoute
@Serializable object PlaceDetailsRoute
@Serializable object RoutePlanningRoute
@Serializable object LocationSharingRoute
@Serializable object SatelliteRoute
@Serializable object Map3DRoute
@Serializable object NearbyPlacesRoute
@Serializable object OfflineMapsRoute
@Serializable object MapManagerRoute
@Serializable object WeatherRoute
@Serializable object TrafficRoute
@Serializable object LocationHistoryRoute
@Serializable object CommunityRoute
@Serializable object UserProfileRoute
@Serializable object SettingsRoute
@Serializable data class SheruGuidanceRoute(val screenId: String = "MainMap")
@Serializable object HelpSupportRoute
@Serializable object AboutRoute

@Serializable object AdminDashboardRoute
@Serializable object AdminUsersRoute
@Serializable object AdminMapsRoute
@Serializable object AdminModerationRoute
@Serializable object AdminReportsRoute
@Serializable object AdminConfigRoute
