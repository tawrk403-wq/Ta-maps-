package com.example.data.provider

import com.example.data.model.SheruState

data class GuidanceStep(
    val title: String,
    val detail: String,
)

data class ContextualGuidance(
    val screenId: String,
    val screenTitle: String,
    val sheruState: SheruState,
    val headline: String,
    val shortSummary: String,
    val steps: List<GuidanceStep>,
    val showAutomaticallyOnFirstVisit: Boolean = true,
)

data class OfflineTutorial(
    val id: String,
    val title: String,
    val summary: String,
    val steps: List<String>,
)

data class GuidanceContextState(
    val hasLocationPermission: Boolean = false,
    val isOffline: Boolean = false,
    val downloadedPacksCount: Int = 0,
    val hasSelectedPlace: Boolean = false,
    val hasCalculatedRoutes: Boolean = false,
    val isNavigatingActive: Boolean = false,
    val isSignedIn: Boolean = true,
)

object SheruGuidanceRepository {

    fun getGuidanceForScreen(
        screenId: String,
        contextState: GuidanceContextState = GuidanceContextState(),
    ): ContextualGuidance {
        return when (screenId) {
            "Home" -> ContextualGuidance(
                screenId = "Home",
                screenTitle = "TA MAPS Home",
                sheruState = SheruState.WAVING,
                headline = "Welcome to TA MAPS",
                shortSummary = "Search any city or road in Pakistan, tap Explore Places to browse 13 essential categories, or tap Navigate to start a multi-stop journey.",
                steps = listOf(
                    GuidanceStep("Search Pakistan", "Tap the search bar at the top to find cities, mosques, hospitals, or landmarks."),
                    GuidanceStep("Quick Actions", "Use Navigate, Satellite View, or Offline Maps for one-tap access."),
                    GuidanceStep("Explore Nearby", "Browse Restaurants, Hospitals, Petrol Stations, Hotels, ATMs, Shopping, and Govt. Offices."),
                ),
            )

            "RoutePlanning" -> ContextualGuidance(
                screenId = "RoutePlanning",
                screenTitle = "Multi-Stop Route Planner",
                sheruState = SheruState.POINTING,
                headline = "Compare & Plan Multi-Stop Routes",
                shortSummary = "Add intermediate stops, pick Fastest or Shortest routes, and compare blue recommended paths with green verified shortcuts.",
                steps = listOf(
                    GuidanceStep("Add stops", "Tap Add Stop to include waypoints along your journey and reorder them anytime."),
                    GuidanceStep("Compare paths", "Review blue recommended and green alternative routes with ETA and distance before starting."),
                ),
                showAutomaticallyOnFirstVisit = false,
            )

            "LocationSharing" -> ContextualGuidance(
                screenId = "LocationSharing",
                screenTitle = "Live Location Sharing & Safety",
                sheruState = SheruState.IDLE,
                headline = "Privacy-First Sharing & Parking",
                shortSummary = "Share your coordinates only with explicit consent and a duration timer, save your parked car location, or access emergency services quickly.",
                steps = listOf(
                    GuidanceStep("Time-limited sharing", "Enable Live Sharing with a 15 min, 1 hour, or manual stop timer."),
                    GuidanceStep("Parked Car Pin", "Tap Save Parked Car to remember where you parked and navigate back anytime."),
                    GuidanceStep("Emergency SOS", "Quickly share your exact coordinates with trusted contacts or call Pakistan emergency services (15 / 1122)."),
                ),
                showAutomaticallyOnFirstVisit = false,
            )

            "MainMap" -> {
                val summary = if (!contextState.hasLocationPermission) {
                    "Tap the GPS target button on the right to show your live location on the map, or tap the top search bar to explore Pakistan."
                } else if (contextState.isOffline && contextState.downloadedPacksCount == 0) {
                    "You are offline. Tap any pre-loaded landmark or connect once to download your city map from More > Offline Maps."
                } else {
                    "Tap Search at the top to find places, use the right buttons to zoom or switch 2D/3D, and tap any pin on the map for details."
                }
                ContextualGuidance(
                    screenId = "MainMap",
                    screenTitle = "Main Map",
                    sheruState = if (!contextState.hasLocationPermission) SheruState.POINTING else SheruState.IDLE,
                    headline = "Getting Around the Map",
                    shortSummary = summary,
                    steps = listOf(
                        GuidanceStep("Find your position", "Tap the GPS button on the bottom-right to center the map on your location."),
                        GuidanceStep("Switch map views", "Tap the Layers chip under the search bar to change between Street, Satellite, Terrain, and 3D Map."),
                        GuidanceStep("Quick shortcuts", "Use the top chips to check Weather, Traffic & Road Reports, or nearby Food, Mosques, and Hospitals."),
                        GuidanceStep("Tap any location", "Tap anywhere on the map or on a gold marker to drop a pin, view details, or start directions."),
                    ),
                )
            }

            "Search" -> ContextualGuidance(
                screenId = "Search",
                screenTitle = "Search Pakistan",
                sheruState = SheruState.POINTING,
                headline = "Search Tips",
                shortSummary = "Type any city, road, mosque, hospital, or landmark. Use province chips to narrow results or turn on Offline Only without mobile data.",
                steps = listOf(
                    GuidanceStep("Filter by province", "Tap Islamabad, Punjab, Sindh, KP, Balochistan, Gilgit-Baltistan, or AJK to focus your search."),
                    GuidanceStep("Use quick categories", "Tap Restaurants, Hotels, Hospitals, Mosques, or Petrol Stations for instant results."),
                    GuidanceStep("Offline search", "Turn on the Offline Only chip to search your saved Pakistan gazetteer and downloaded map areas."),
                ),
            )

            "PlaceDetails" -> ContextualGuidance(
                screenId = "PlaceDetails",
                screenTitle = "Place Details",
                sheruState = SheruState.IDLE,
                headline = "Actions for This Place",
                shortSummary = "Tap Directions to start turn-by-turn navigation, Save to add this spot to Favourites or Home, or Share to send its coordinates.",
                steps = listOf(
                    GuidanceStep("Start a route", "Tap the gold Directions button to calculate Driving, Motorcycle, Cycling, or Walking routes."),
                    GuidanceStep("Save to a list", "Tap Save to store this place in Favourites, Home, Work, Travel, or a custom list."),
                    GuidanceStep("Report missing details", "Tap Suggest Correction or Add Info at the bottom if you notice updated details."),
                ),
                showAutomaticallyOnFirstVisit = false,
            )

            "Navigation" -> {
                val summary = when {
                    contextState.isNavigatingActive ->
                        "Navigation is active. Follow the top instruction banner, switch between English and Urdu voice anytime, or tap End to stop."
                    !contextState.hasCalculatedRoutes ->
                        "Pick a destination below or select a place on the map, choose Driving, Motorcycle, Cycling, or Walking, then tap Start Navigation."
                    else ->
                        "Compare Recommended and Alternative routes, choose English or Urdu voice guidance, and tap Start Navigation when ready."
                }
                ContextualGuidance(
                    screenId = "Navigation",
                    screenTitle = "Turn-by-Turn Navigation",
                    sheruState = if (contextState.isNavigatingActive) SheruState.NAVIGATING else SheruState.POINTING,
                    headline = if (contextState.isNavigatingActive) "Active Route Help" else "Preparing Your Route",
                    shortSummary = summary,
                    steps = listOf(
                        GuidanceStep("Choose travel mode", "Switch between Driving, Motorcycle, Cycling, and Walking to recalculate route timing."),
                        GuidanceStep("Voice language", "Tap EN or Urdu Voice to hear turn instructions spoken aloud clearly."),
                        GuidanceStep("Alternative routes", "Tap any route card to compare distance and time before pressing Start Navigation."),
                        GuidanceStep("Step forward or reroute", "Use Next Step to preview upcoming turns or Reroute if you change your path."),
                    ),
                )
            }

            "MapTypes" -> ContextualGuidance(
                screenId = "MapTypes",
                screenTitle = "Map Types & Explore",
                sheruState = SheruState.IDLE,
                headline = "Choose the Right Map View",
                shortSummary = "Street Map works best for everyday roads, Satellite shows aerial photos, Terrain highlights mountain trails, and 3D Map tilts buildings.",
                steps = listOf(
                    GuidanceStep("Street Map", "Clean roads, city blocks, and labels across Pakistan."),
                    GuidanceStep("Satellite View", "Aerial Earth imagery for inspecting landmarks and rural tracks (requires internet)."),
                    GuidanceStep("Terrain View", "Elevation contours helpful for Margalla Hills, Murree, Swat, and Gilgit-Baltistan."),
                    GuidanceStep("3D Map", "Tilted perspective with building heights and rotation controls."),
                ),
            )

            "Satellite" -> ContextualGuidance(
                screenId = "Satellite",
                screenTitle = "Satellite View",
                sheruState = SheruState.POINTING,
                headline = "Using Satellite View",
                shortSummary = "Pinch or tap + / - to zoom aerial imagery. Select Standard, HD, or Ultra HD and tap Download Area to save the region offline.",
                steps = listOf(
                    GuidanceStep("Static imagery note", "Satellite mode displays high-resolution aerial imagery snapshots, not live camera video."),
                    GuidanceStep("Save current region", "Choose a quality level and tap Save Area Offline to keep nearby street maps ready offline."),
                    GuidanceStep("Recenter anytime", "Tap the GPS target icon to jump back to your current coordinates."),
                ),
            )

            "Map3D" -> ContextualGuidance(
                screenId = "Map3D",
                screenTitle = "3D Map View",
                sheruState = SheruState.POINTING,
                headline = "Controls for 3D Buildings",
                shortSummary = "Use the Tilt and Rotation sliders at the bottom to angle buildings and spin your view, or tap a landmark chip to fly there.",
                steps = listOf(
                    GuidanceStep("Adjust angle", "Drag the Tilt slider up to 60 degrees to inspect 3D building extrusions in major cities."),
                    GuidanceStep("Rotate view", "Use the Rotation slider or two fingers on the map, and tap Reset 2D to flatten the view."),
                    GuidanceStep("Zoom in for buildings", "Zoom level 14 or higher reveals extruded building footprints clearly."),
                ),
            )

            "NearbyPlaces" -> ContextualGuidance(
                screenId = "NearbyPlaces",
                screenTitle = "Nearby Places",
                sheruState = SheruState.IDLE,
                headline = "Finding Essentials Nearby",
                shortSummary = "Select a category like Hospitals, Mosques, Restaurants, or Petrol Stations. Turn on Top 3 Nearest to see only the closest options.",
                steps = listOf(
                    GuidanceStep("Pick a category", "Scroll the category chips to switch between 12 essential place types."),
                    GuidanceStep("Map or List view", "Tap the Map/List toggle at the top right to inspect pins on the map or sorted distance cards."),
                    GuidanceStep("Top 3 Nearest", "Enable Top 3 Nearest when you need the fastest closest stop."),
                ),
            )

            "OfflineMaps" -> {
                val summary = if (contextState.isOffline && contextState.downloadedPacksCount == 0) {
                    "No offline maps are saved yet and you are currently offline. Connect to Wi-Fi or mobile data once, then tap Download on your city."
                } else {
                    "Pick Standard, HD, or Ultra HD quality, then tap Download next to a city or province. Confirm the file size before starting."
                }
                ContextualGuidance(
                    screenId = "OfflineMaps",
                    screenTitle = "Offline Maps",
                    sheruState = if (contextState.isOffline) SheruState.WARNING else SheruState.POINTING,
                    headline = "Saving Maps for Offline Travel",
                    shortSummary = summary,
                    steps = listOf(
                        GuidanceStep("Choose quality carefully", "Standard uses less storage; HD and Ultra HD store sharper street zoom levels."),
                        GuidanceStep("Check size before downloading", "Each download asks you to confirm the estimated MB before using data."),
                        GuidanceStep("Pause or resume anytime", "Tap Pause to stop temporarily and Resume later without losing progress."),
                    ),
                )
            }

            "MapManager" -> ContextualGuidance(
                screenId = "MapManager",
                screenTitle = "Map Manager",
                sheruState = SheruState.IDLE,
                headline = "Managing Storage & Updates",
                shortSummary = "View how much space your downloaded city and province packs use, check version status, or delete old regions to free storage.",
                steps = listOf(
                    GuidanceStep("Check storage bar", "See total MB/GB used by TA MAPS offline packs at the top."),
                    GuidanceStep("Delete unused packs", "Tap the trash icon on any completed or paused pack to free device storage immediately."),
                ),
                showAutomaticallyOnFirstVisit = false,
            )

            "Weather" -> ContextualGuidance(
                screenId = "Weather",
                screenTitle = "Weather Forecast",
                sheruState = SheruState.IDLE,
                headline = "Checking Route Weather",
                shortSummary = "See live temperature, wind, and a 5-day forecast for your current spot or tap a major Pakistani city chip. Offline views show your last saved timestamp.",
                steps = listOf(
                    GuidanceStep("Switch cities", "Tap Islamabad, Lahore, Karachi, Peshawar, Quetta, or Hunza to inspect weather ahead of a trip."),
                    GuidanceStep("Offline cache", "When offline, the banner clearly shows the date and time of the last saved forecast."),
                ),
                showAutomaticallyOnFirstVisit = false,
            )

            "Traffic" -> ContextualGuidance(
                screenId = "Traffic",
                screenTitle = "Traffic & Road Reports",
                sheruState = SheruState.WARNING,
                headline = "Road Conditions & Reporting",
                shortSummary = "View road smoothness, slowdowns, and closures reported by TA MAPS travelers and admins. Tap Report Road Condition to warn others.",
                steps = listOf(
                    GuidanceStep("Read severity badges", "Green indicates Smooth, Amber is Moderate, Red marks Heavy traffic or Road Closures."),
                    GuidanceStep("Submit a road report", "Tap Report Road Condition to share an accident, construction zone, or weather closure."),
                ),
            )

            "SavedPlaces" -> ContextualGuidance(
                screenId = "SavedPlaces",
                screenTitle = "Saved Places",
                sheruState = SheruState.IDLE,
                headline = "Your Saved Lists",
                shortSummary = "Filter your bookmarked spots by Favourites, Home, Travel, or Work. Tap Directions on any card for instant routing.",
                steps = listOf(
                    GuidanceStep("Organize by list", "Tap the list chips at the top to filter saved locations."),
                    GuidanceStep("Quick navigation", "Tap Go on any saved card to calculate a route immediately."),
                ),
                showAutomaticallyOnFirstVisit = false,
            )

            "LocationHistory" -> ContextualGuidance(
                screenId = "LocationHistory",
                screenTitle = "Location History",
                sheruState = SheruState.IDLE,
                headline = "Your Privacy Controls",
                shortSummary = "Review places you searched or visited, toggle history recording off anytime, or clear individual entries or your full timeline.",
                steps = listOf(
                    GuidanceStep("Pause recording", "Use the History Recording switch at the top to pause saving new searches and visits."),
                    GuidanceStep("Clear timeline", "Tap Clear All or the delete button on any item to remove it from your account."),
                ),
                showAutomaticallyOnFirstVisit = false,
            )

            "Community" -> ContextualGuidance(
                screenId = "Community",
                screenTitle = "Community Contributions",
                sheruState = SheruState.POINTING,
                headline = "Helping Map Pakistan",
                shortSummary = "Submit missing landmarks, updated place details, or road closures. Safe additions are approved quickly; road closures go through review.",
                steps = listOf(
                    GuidanceStep("Pick submission type", "Choose Missing Place, Correction, Road Info, or Road Closure."),
                    GuidanceStep("Provide accurate info", "Include a clear title, category, province, and description so travelers can rely on it."),
                    GuidanceStep("Track status", "Scroll down to watch your submissions move from Pending to Approved."),
                ),
            )

            "UserProfile" -> ContextualGuidance(
                screenId = "UserProfile",
                screenTitle = "User Profile",
                sheruState = SheruState.IDLE,
                headline = "Account & Data Controls",
                shortSummary = "Edit your display name or home province, review your saved stats, sign out safely, or manage your account data.",
                steps = listOf(
                    GuidanceStep("Edit profile", "Tap Edit Profile to update your name and default Pakistani province."),
                    GuidanceStep("Sign out or delete data", "Sign out safely or permanently remove your cloud profile and history anytime."),
                ),
                showAutomaticallyOnFirstVisit = false,
            )

            "Settings" -> ContextualGuidance(
                screenId = "Settings",
                screenTitle = "Settings",
                sheruState = SheruState.IDLE,
                headline = "Customizing TA MAPS",
                shortSummary = "Switch voice navigation between English and Urdu, toggle Offline Mode, adjust map tilt/rotation, and enable High Contrast or Reduce Motion.",
                steps = listOf(
                    GuidanceStep("Voice & Language", "Choose English or Urdu voice guidance and Metric (km) or Imperial (mi) units."),
                    GuidanceStep("Guidance Tips", "Toggle automatic first-time Sheru Guidance tips or reset dismissed screen tips here."),
                ),
                showAutomaticallyOnFirstVisit = false,
            )

            "HelpSupport" -> ContextualGuidance(
                screenId = "HelpSupport",
                screenTitle = "Help & Support",
                sheruState = SheruState.IDLE,
                headline = "Tutorials & Support Tickets",
                shortSummary = "Browse step-by-step TA MAPS guides, read common answers, or submit a problem report directly to Taha Ali Brothers.",
                steps = listOf(
                    GuidanceStep("Expand tutorials", "Tap any guide card below for step-by-step instructions."),
                    GuidanceStep("Report a problem", "Use the Report a Problem form to send feedback and track ticket status."),
                ),
                showAutomaticallyOnFirstVisit = false,
            )

            else -> ContextualGuidance(
                screenId = screenId,
                screenTitle = "TA MAPS Guide",
                sheruState = SheruState.IDLE,
                headline = "Sheru Guidance",
                shortSummary = "Explore Pakistan with free street, satellite, terrain, and 3D maps, offline city downloads, and English or Urdu voice navigation.",
                steps = listOf(
                    GuidanceStep("Search & Discover", "Use Search from the top of the Map screen to locate cities and landmarks."),
                    GuidanceStep("Navigate Safely", "Pick a destination and tap Directions to view routes and turn guidance."),
                ),
                showAutomaticallyOnFirstVisit = false,
            )
        }
    }

    val offlineTutorials: List<OfflineTutorial> = listOf(
        OfflineTutorial(
            id = "tut_search",
            title = "Search Cities, Roads & Landmarks",
            summary = "Find places across all 7 provinces and territories of Pakistan online or offline.",
            steps = listOf(
                "Tap the Search bar at the top of the Map screen.",
                "Filter by category (Mosques, Hospitals, Petrol Stations, ATMs, Restaurants) or province.",
                "Tap any result to view verified coordinates, address, and one-tap Directions.",
            ),
        ),
        OfflineTutorial(
            id = "tut_offline",
            title = "Download Offline Maps",
            summary = "Save city or regional map tiles before travelling through low-signal areas.",
            steps = listOf(
                "Open Offline Maps from the More tab.",
                "Pick Standard, HD, or Ultra HD download quality.",
                "Confirm the exact MB size and track progress; pause or delete anytime in Map Manager.",
            ),
        ),
        OfflineTutorial(
            id = "tut_nav",
            title = "Start Navigation & Urdu Voice",
            summary = "Turn-by-turn routes for Driving, Motorcycle, Cycling, and Walking.",
            steps = listOf(
                "Select a destination and tap Directions.",
                "Choose your travel mode and compare alternative routes.",
                "Tap Start Navigation and switch voice language between English and Urdu.",
            ),
        ),
        OfflineTutorial(
            id = "tut_layers",
            title = "Explore Satellite, Terrain & 3D Views",
            summary = "Switch map layers and adjust tilt and compass rotation.",
            steps = listOf(
                "Tap the Layers chip on the Map screen (or open Satellite / 3D Map from Explore).",
                "Toggle 2D/3D mode to inspect building extrusions and adjust camera tilt.",
                "Tap the Compass needle anytime to snap North back up.",
            ),
        ),
        OfflineTutorial(
            id = "tut_privacy",
            title = "Manage History, Saved Places & Privacy",
            summary = "Stay in full control of your saved lists and location records.",
            steps = listOf(
                "Save favourites into custom lists like Home, Travel, or Work.",
                "Pause Location History recording or clear past records with one tap.",
                "Submit missing places or road closures via Community Contributions.",
            ),
        ),
    )

    val allScreenGuideIds: List<Pair<String, String>> = listOf(
        "MainMap" to "Main Map",
        "Search" to "Search",
        "Navigation" to "Navigation",
        "OfflineMaps" to "Offline Maps",
        "MapManager" to "Map Manager",
        "Satellite" to "Satellite View",
        "Map3D" to "3D Map",
        "NearbyPlaces" to "Nearby Places",
        "Weather" to "Weather",
        "Traffic" to "Traffic & Roads",
        "SavedPlaces" to "Saved Places",
        "LocationHistory" to "Location History",
        "Community" to "Community",
        "Settings" to "Settings",
    )
}
