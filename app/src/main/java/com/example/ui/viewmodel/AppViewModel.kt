package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DownloadQuality
import com.example.data.local.DownloadStatus
import com.example.data.local.OfflinePackageEntity
import com.example.data.local.OfflinePlaceEntity
import com.example.data.local.PakistanGazetteerSeed
import com.example.data.local.RecentSearchEntity
import com.example.data.local.TaMapsDatabase
import com.example.data.local.WeatherCacheEntity
import com.example.data.model.MapLayerMode
import com.example.data.model.PakistanProvince
import com.example.data.model.ParkingSpot
import com.example.data.model.PlaceItem
import com.example.data.model.PoiCategory
import com.example.data.model.RouteOption
import com.example.data.model.RoutePreference
import com.example.data.model.RouteStep
import com.example.data.model.SheruState
import com.example.data.model.TravelMode
import com.example.data.model.TrustedContact
import com.example.data.model.WeatherData
import com.example.data.model.WeatherDayForecast
import com.example.data.prefs.UserPreferencesStore
import com.example.data.prefs.UserSettingsState
import com.example.data.provider.ContextualGuidance
import com.example.data.provider.GpsReading
import com.example.data.provider.GuidanceContextState
import com.example.data.provider.LocationService
import com.example.data.provider.OfflineMapManager
import com.example.data.provider.OfflineTutorial
import com.example.data.provider.SheruGuidanceRepository
import com.example.data.provider.VoiceGuidanceEngine
import com.example.data.remote.NetworkModule
import com.example.data.remote.NominatimPlaceDto
import com.example.data.remote.OsrmRouteDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private const val TAG = "AppViewModel"
private const val TEN_MINUTES_MS = 600_000L

data class MapCameraState(
    val latitude: Double = 30.3753,
    val longitude: Double = 69.3451,
    val zoom: Double = 5.4,
    val tilt: Double = 0.0,
    val bearing: Double = 0.0,
)

class AppViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val db = TaMapsDatabase.getInstance(application)
    private val packageDao = db.offlinePackageDao()
    private val placeDao = db.offlinePlaceDao()
    private val weatherDao = db.weatherCacheDao()
    private val recentSearchDao = db.recentSearchDao()

    val prefsStore = UserPreferencesStore(application)
    private val locationService = LocationService(application)
    private val offlineMapManager = OfflineMapManager(application, packageDao, viewModelScope)
    private val voiceEngine = VoiceGuidanceEngine(application)

    val settings: StateFlow<UserSettingsState> = prefsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserSettingsState())

    val savedParkingSpot: StateFlow<ParkingSpot?> = settings
        .map { parseParkingSpot(it.savedParkingRaw) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val trustedContacts: StateFlow<List<TrustedContact>> = settings
        .map { parseTrustedContacts(it.trustedContactsRaw) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val offlinePackages: StateFlow<List<OfflinePackageEntity>> = packageDao.observePackages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val recentSearches: StateFlow<List<RecentSearchEntity>> = recentSearchDao.observeRecent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _gpsReading = MutableStateFlow(
        GpsReading(
            latitude = 33.6844,
            longitude = 73.0479,
            accuracyMeters = 0f,
            speedMps = 0f,
            bearing = 0f,
            isLiveGps = false,
            providerName = "Awaiting GPS Permission",
            timestampMillis = System.currentTimeMillis(),
            isLocationEnabled = locationService.isLocationEnabled(),
            isPrecise = false,
        )
    )
    val gpsReading: StateFlow<GpsReading> = _gpsReading.asStateFlow()

    private val _compassBearing = MutableStateFlow(0f)
    val compassBearing: StateFlow<Float> = _compassBearing.asStateFlow()

    private val _hasLocationPermission = MutableStateFlow(false)
    val hasLocationPermission: StateFlow<Boolean> = _hasLocationPermission.asStateFlow()

    private val _hasPreciseLocation = MutableStateFlow(false)
    val hasPreciseLocation: StateFlow<Boolean> = _hasPreciseLocation.asStateFlow()

    private val _isDeviceLocationEnabled = MutableStateFlow(locationService.isLocationEnabled())
    val isDeviceLocationEnabled: StateFlow<Boolean> = _isDeviceLocationEnabled.asStateFlow()

    private val _mapCamera = MutableStateFlow(MapCameraState())
    val mapCamera: StateFlow<MapCameraState> = _mapCamera.asStateFlow()

    private val _activeLayer = MutableStateFlow(MapLayerMode.STANDARD)
    val activeLayer: StateFlow<MapLayerMode> = _activeLayer.asStateFlow()

    private val _selectedProvince = MutableStateFlow(PakistanProvince.ALL)
    val selectedProvince: StateFlow<PakistanProvince> = _selectedProvince.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<PlaceItem>>(emptyList())
    val searchResults: StateFlow<List<PlaceItem>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchStatusNote = MutableStateFlow<String?>(null)
    val searchStatusNote: StateFlow<String?> = _searchStatusNote.asStateFlow()

    private val _selectedPlace = MutableStateFlow<PlaceItem?>(null)
    val selectedPlace: StateFlow<PlaceItem?> = _selectedPlace.asStateFlow()

    private val _nearbyCategory = MutableStateFlow(PoiCategory.RESTAURANT)
    val nearbyCategory: StateFlow<PoiCategory> = _nearbyCategory.asStateFlow()

    private val _nearbyPlaces = MutableStateFlow<List<PlaceItem>>(emptyList())
    val nearbyPlaces: StateFlow<List<PlaceItem>> = _nearbyPlaces.asStateFlow()

    private val _topThreeOnly = MutableStateFlow(false)
    val topThreeOnly: StateFlow<Boolean> = _topThreeOnly.asStateFlow()

    // Navigation & Multi-Stop State
    private val _travelMode = MutableStateFlow(TravelMode.DRIVING)
    val travelMode: StateFlow<TravelMode> = _travelMode.asStateFlow()

    private val _routePreference = MutableStateFlow(RoutePreference.FASTEST)
    val routePreference: StateFlow<RoutePreference> = _routePreference.asStateFlow()

    private val _waypoints = MutableStateFlow<List<PlaceItem>>(emptyList())
    val waypoints: StateFlow<List<PlaceItem>> = _waypoints.asStateFlow()

    private val _navDestination = MutableStateFlow<PlaceItem?>(null)
    val navDestination: StateFlow<PlaceItem?> = _navDestination.asStateFlow()

    private val _routeOptions = MutableStateFlow<List<RouteOption>>(emptyList())
    val routeOptions: StateFlow<List<RouteOption>> = _routeOptions.asStateFlow()

    private val _selectedRouteIndex = MutableStateFlow(0)
    val selectedRouteIndex: StateFlow<Int> = _selectedRouteIndex.asStateFlow()

    private val _isCalculatingRoute = MutableStateFlow(false)
    val isCalculatingRoute: StateFlow<Boolean> = _isCalculatingRoute.asStateFlow()

    private val _routeError = MutableStateFlow<String?>(null)
    val routeError: StateFlow<String?> = _routeError.asStateFlow()

    private val _isNavigatingActive = MutableStateFlow(false)
    val isNavigatingActive: StateFlow<Boolean> = _isNavigatingActive.asStateFlow()

    private val _currentStepIndex = MutableStateFlow(0)
    val currentStepIndex: StateFlow<Int> = _currentStepIndex.asStateFlow()

    private val _isOffRouteAlert = MutableStateFlow(false)
    val isOffRouteAlert: StateFlow<Boolean> = _isOffRouteAlert.asStateFlow()

    private val _shortcutNoticeBanner = MutableStateFlow<String?>(null)
    val shortcutNoticeBanner: StateFlow<String?> = _shortcutNoticeBanner.asStateFlow()

    private val _navigationBannerStatus = MutableStateFlow<String?>(null)
    val navigationBannerStatus: StateFlow<String?> = _navigationBannerStatus.asStateFlow()

    private val _showTrafficOverlay = MutableStateFlow(true)
    val showTrafficOverlay: StateFlow<Boolean> = _showTrafficOverlay.asStateFlow()

    // Weather state
    private val _weatherState = MutableStateFlow<WeatherData?>(null)
    val weatherState: StateFlow<WeatherData?> = _weatherState.asStateFlow()

    private val _isLoadingWeather = MutableStateFlow(false)
    val isLoadingWeather: StateFlow<Boolean> = _isLoadingWeather.asStateFlow()

    private val _weatherError = MutableStateFlow<String?>(null)
    val weatherError: StateFlow<String?> = _weatherError.asStateFlow()

    // Offline download / UI snackbar
    private val _offlineMessage = MutableStateFlow<String?>(null)
    val offlineMessage: StateFlow<String?> = _offlineMessage.asStateFlow()

    // Sheru Guidance state (predefined contextual instructions)
    private val _sheruState = MutableStateFlow(SheruState.IDLE)
    val sheruState: StateFlow<SheruState> = _sheruState.asStateFlow()

    private val _sessionDismissedScreens = MutableStateFlow<Set<String>>(emptySet())
    val sessionDismissedScreens: StateFlow<Set<String>> = _sessionDismissedScreens.asStateFlow()

    val tutorials: List<OfflineTutorial> = SheruGuidanceRepository.offlineTutorials

    private var gpsJob: Job? = null
    private var compassJob: Job? = null
    private var tenMinuteReminderJob: Job? = null

    private var lastOffRouteAlertMs = 0L
    private var approachSpokenForTrip = false
    private var hasAutoCenteredOnLiveGps = false
    private var hasFetchedLiveWeather = false
    var hasPromptedMapLocationInSession = false
    private val notifiedShortcutIds = mutableSetOf<String>()

    init {
        seedLocalDatabase()
        observeCompass()
        loadInitialPlacesAndWeather()
    }

    private fun seedLocalDatabase() {
        viewModelScope.launch(Dispatchers.IO) {
            if (packageDao.getAllOnce().isEmpty()) {
                packageDao.upsertAll(PakistanGazetteerSeed.defaultPackages())
            }
            if (placeDao.count() == 0) {
                placeDao.insertAll(PakistanGazetteerSeed.defaultPlaces())
            }
            val initialPlaces = placeDao.getAllOnce().map { it.toDomain() }
            _searchResults.value = initialPlaces.take(18)
            _selectedPlace.value = null
        }
    }

    private fun loadInitialPlacesAndWeather() {
        viewModelScope.launch {
            refreshNearbyPlaces(PoiCategory.RESTAURANT)
            fetchWeather(33.6844, 73.0479, "Islamabad")
        }
    }

    fun isNetworkConnected(): Boolean {
        val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun onLocationPermissionResult(granted: Boolean, isPrecise: Boolean = granted) {
        val gpsEnabled = locationService.isLocationEnabled()
        _hasLocationPermission.value = granted
        _hasPreciseLocation.value = granted && isPrecise
        _isDeviceLocationEnabled.value = gpsEnabled
        if (granted) {
            restartGpsObserver(settings.value.highAccuracyGps)
        } else {
            gpsJob?.cancel()
            _gpsReading.value = _gpsReading.value.copy(
                isLiveGps = false,
                isLocationEnabled = gpsEnabled,
                isPrecise = false,
                providerName = "Location Permission Denied",
            )
        }
    }

    fun syncLocationStatus(hasAnyPermission: Boolean, hasPrecisePermission: Boolean) {
        val gpsEnabled = locationService.isLocationEnabled()
        val permChanged = hasAnyPermission != _hasLocationPermission.value ||
            hasPrecisePermission != _hasPreciseLocation.value ||
            gpsEnabled != _isDeviceLocationEnabled.value
        _hasLocationPermission.value = hasAnyPermission
        _hasPreciseLocation.value = hasPrecisePermission
        _isDeviceLocationEnabled.value = gpsEnabled
        if (!hasAnyPermission) {
            gpsJob?.cancel()
            _gpsReading.value = _gpsReading.value.copy(
                isLiveGps = false,
                isLocationEnabled = gpsEnabled,
                isPrecise = false,
                providerName = "Location Permission Required",
            )
        } else if (permChanged || gpsJob == null || gpsJob?.isActive != true) {
            restartGpsObserver(settings.value.highAccuracyGps)
        }
    }

    fun restartGpsObserver(highAccuracy: Boolean) {
        if (!_hasLocationPermission.value) return
        val hasPrecise = _hasPreciseLocation.value
        _isDeviceLocationEnabled.value = locationService.isLocationEnabled()
        gpsJob?.cancel()
        gpsJob = viewModelScope.launch {
            locationService.observeGpsLocation(highAccuracy, hasPrecise).collect { reading ->
                _gpsReading.value = reading
                _isDeviceLocationEnabled.value = reading.isLocationEnabled
                if (reading.isLiveGps) {
                    if (!hasAutoCenteredOnLiveGps && _selectedPlace.value == null && _navDestination.value == null) {
                        hasAutoCenteredOnLiveGps = true
                        _mapCamera.value = _mapCamera.value.copy(
                            latitude = reading.latitude,
                            longitude = reading.longitude,
                            zoom = maxOf(_mapCamera.value.zoom, 13.5),
                        )
                    }
                    if (!hasFetchedLiveWeather) {
                        hasFetchedLiveWeather = true
                        fetchWeather(reading.latitude, reading.longitude, "My Area")
                    }
                }
                if (_isNavigatingActive.value) {
                    processLiveGpsNavigation(reading)
                }
            }
        }
    }

    fun requestImmediateLocationFix() {
        val gpsEnabled = locationService.isLocationEnabled()
        _isDeviceLocationEnabled.value = gpsEnabled
        if (!_hasLocationPermission.value || !gpsEnabled) {
            _gpsReading.value = _gpsReading.value.copy(
                isLocationEnabled = gpsEnabled,
                isLiveGps = false,
                providerName = if (!gpsEnabled) "Device GPS Disabled — Turn on Location" else "Location Permission Required",
            )
            return
        }
        val current = _gpsReading.value
        if (current.isLiveGps) {
            centerOnGps()
        }
        locationService.requestSingleFreshFix(
            highAccuracy = settings.value.highAccuracyGps,
            hasPrecisePermission = _hasPreciseLocation.value,
        ) { fresh ->
            if (fresh != null) {
                _gpsReading.value = fresh
                _mapCamera.value = _mapCamera.value.copy(
                    latitude = fresh.latitude,
                    longitude = fresh.longitude,
                    zoom = 15.0,
                )
            }
        }
    }

    private fun observeCompass() {
        compassJob = viewModelScope.launch {
            locationService.observeCompassBearing().collect { deg ->
                _compassBearing.value = deg
                if (settings.value.compassFollowHeading && settings.value.mapRotationEnabled) {
                    _mapCamera.value = _mapCamera.value.copy(bearing = deg.toDouble())
                }
            }
        }
    }

    fun toggleCompassFollowHeading() {
        val next = !settings.value.compassFollowHeading
        viewModelScope.launch { prefsStore.setCompassFollowHeading(next) }
        if (!next) resetNorth()
    }

    fun toggleTrafficOverlay() {
        _showTrafficOverlay.value = !_showTrafficOverlay.value
    }

    fun centerOnGps() {
        val gps = _gpsReading.value
        _mapCamera.value = _mapCamera.value.copy(
            latitude = gps.latitude,
            longitude = gps.longitude,
            zoom = 14.5,
        )
    }

    fun flyToLocation(lat: Double, lon: Double, zoom: Double = 14.0, tilt: Double = _mapCamera.value.tilt) {
        _mapCamera.value = _mapCamera.value.copy(
            latitude = lat,
            longitude = lon,
            zoom = zoom,
            tilt = tilt,
        )
    }

    fun zoomIn() {
        _mapCamera.value = _mapCamera.value.copy(zoom = (_mapCamera.value.zoom + 1.2).coerceAtMost(19.0))
    }

    fun zoomOut() {
        _mapCamera.value = _mapCamera.value.copy(zoom = (_mapCamera.value.zoom - 1.2).coerceAtLeast(4.0))
    }

    fun setTilt(tiltDeg: Double) {
        _mapCamera.value = _mapCamera.value.copy(tilt = tiltDeg.coerceIn(0.0, 60.0))
    }

    fun setBearing(bearingDeg: Double) {
        _mapCamera.value = _mapCamera.value.copy(bearing = ((bearingDeg % 360.0) + 360.0) % 360.0)
    }

    fun resetNorth() {
        _mapCamera.value = _mapCamera.value.copy(bearing = 0.0)
    }

    fun toggle2D3D() {
        val current = _activeLayer.value
        if (current == MapLayerMode.MAP_3D || _mapCamera.value.tilt > 20.0) {
            _activeLayer.value = MapLayerMode.STANDARD
            _mapCamera.value = _mapCamera.value.copy(tilt = 0.0)
        } else {
            _activeLayer.value = MapLayerMode.MAP_3D
            _mapCamera.value = _mapCamera.value.copy(tilt = 50.0, zoom = maxOf(_mapCamera.value.zoom, 15.0))
        }
    }

    fun setMapLayer(mode: MapLayerMode) {
        _activeLayer.value = mode
        if (mode == MapLayerMode.MAP_3D) {
            _mapCamera.value = _mapCamera.value.copy(tilt = 50.0, zoom = maxOf(_mapCamera.value.zoom, 14.5))
        } else if (_mapCamera.value.tilt > 0.0 && (mode == MapLayerMode.STANDARD || mode == MapLayerMode.SATELLITE || mode == MapLayerMode.HYBRID)) {
            _mapCamera.value = _mapCamera.value.copy(tilt = 0.0)
        }
        viewModelScope.launch { prefsStore.setMapType(mode) }
    }

    fun selectProvince(province: PakistanProvince) {
        _selectedProvince.value = province
        val zoom = if (province == PakistanProvince.ALL) 5.4 else 9.0
        flyToLocation(province.centerLat, province.centerLon, zoom)
    }

    fun selectPlace(place: PlaceItem) {
        _selectedPlace.value = place
        flyToLocation(place.latitude, place.longitude, 15.0)
    }

    fun clearSelectedPlace() {
        _selectedPlace.value = null
    }

    // --- Search (Online Nominatim + Offline Room Gazetteer) ---

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
        viewModelScope.launch(Dispatchers.IO) {
            _searchResults.value = placeDao.getAllOnce().take(18).map { it.toDomain() }
            _searchStatusNote.value = null
        }
    }

    fun executeSearch(queryInput: String = _searchQuery.value, offlineOnly: Boolean = settings.value.offlineModeOnly) {
        val trimmed = queryInput.trim()
        _searchQuery.value = trimmed
        viewModelScope.launch {
            _isSearching.value = true
            _searchStatusNote.value = null
            try {
                if (trimmed.isNotEmpty()) {
                    withContext(Dispatchers.IO) {
                        recentSearchDao.upsert(RecentSearchEntity(query = trimmed, provinceFilter = _selectedProvince.value.displayName))
                    }
                }
                val downloadedIds = withContext(Dispatchers.IO) {
                    packageDao.getDownloadedPackages().map { it.packageId }
                }

                val localMatches = withContext(Dispatchers.IO) {
                    val raw = when {
                        trimmed.isEmpty() -> placeDao.getAllOnce()
                        offlineOnly && downloadedIds.isNotEmpty() -> placeDao.searchWithinPackages(trimmed, downloadedIds)
                        else -> placeDao.searchPlaces(trimmed)
                    }
                    raw.map { it.toDomain() }
                        .filter { _selectedProvince.value == PakistanProvince.ALL || it.province.equals(_selectedProvince.value.displayName, true) }
                }

                if (!offlineOnly && isNetworkConnected() && trimmed.length >= 2) {
                    val remote = runCatching {
                        val provinceSuffix = if (_selectedProvince.value == PakistanProvince.ALL) "" else " ${_selectedProvince.value.displayName}"
                        NetworkModule.nominatimApi.searchPakistan(query = "$trimmed$provinceSuffix")
                    }.getOrNull()

                    if (!remote.isNullOrEmpty()) {
                        val mappedRemote = remote.map { it.toDomain() }
                        val combined = (localMatches + mappedRemote).distinctBy { "${it.name}_${it.latitude.toInt()}_${it.longitude.toInt()}" }
                        _searchResults.value = combined
                        _searchStatusNote.value = "Showing ${combined.size} results (OpenStreetMap + TA MAPS)"
                    } else {
                        _searchResults.value = localMatches
                        _searchStatusNote.value = if (localMatches.isEmpty()) "No online/local matches found." else "Showing ${localMatches.size} verified local results"
                    }
                } else {
                    _searchResults.value = localMatches
                    _searchStatusNote.value = if (offlineOnly || !isNetworkConnected()) {
                        if (downloadedIds.isEmpty()) {
                            "Offline Search: showing pre-bundled Pakistan gazetteer (${localMatches.size} matches). Download city packs for detailed local tiles."
                        } else {
                            "Offline Search in ${downloadedIds.size} downloaded region(s): ${localMatches.size} matches"
                        }
                    } else null
                }
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun deleteRecentSearch(query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            recentSearchDao.deleteByQuery(query)
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch(Dispatchers.IO) {
            recentSearchDao.clearAll()
        }
    }

    // --- Nearby Places ---

    fun refreshNearbyPlaces(category: PoiCategory, topThree: Boolean = _topThreeOnly.value) {
        _nearbyCategory.value = category
        _topThreeOnly.value = topThree
        viewModelScope.launch {
            val gps = _gpsReading.value
            val localByCat = withContext(Dispatchers.IO) {
                placeDao.getByCategory(category.id).map { it.toDomain() }
            }
            val onlineResults = if (!settings.value.offlineModeOnly && isNetworkConnected()) {
                runCatching {
                    val nearestCity = findNearestCityName(gps.latitude, gps.longitude)
                    NetworkModule.nominatimApi.searchPakistan(
                        query = "${category.osmTag} in $nearestCity Pakistan",
                        limit = 12
                    ).map { it.toDomain(forcedCategory = category.id) }
                }.getOrElse { emptyList() }
            } else emptyList()

            val merged = (onlineResults + localByCat)
                .distinctBy { it.name.lowercase() }
                .sortedBy { haversineMeters(gps.latitude, gps.longitude, it.latitude, it.longitude) }

            _nearbyPlaces.value = if (topThree) merged.take(3) else merged
        }
    }

    fun toggleTopThreeOnly(enabled: Boolean) {
        refreshNearbyPlaces(_nearbyCategory.value, enabled)
    }

    // --- Multi-Stop Waypoints & Routing ---

    fun addWaypoint(place: PlaceItem) {
        if (_waypoints.value.none { it.id == place.id }) {
            _waypoints.value = _waypoints.value + place
            _navDestination.value?.let { calculateRoutesTo(it) }
        }
    }

    fun removeWaypoint(index: Int) {
        val current = _waypoints.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            _waypoints.value = current
            _navDestination.value?.let { calculateRoutesTo(it) }
        }
    }

    fun moveWaypointUp(index: Int) {
        val current = _waypoints.value.toMutableList()
        if (index > 0 && index in current.indices) {
            val item = current.removeAt(index)
            current.add(index - 1, item)
            _waypoints.value = current
            _navDestination.value?.let { calculateRoutesTo(it) }
        }
    }

    fun clearWaypoints() {
        _waypoints.value = emptyList()
        _navDestination.value?.let { calculateRoutesTo(it) }
    }

    fun setRoutePreference(pref: RoutePreference) {
        _routePreference.value = pref
        _navDestination.value?.let { calculateRoutesTo(it) }
    }

    fun setTravelMode(mode: TravelMode) {
        _travelMode.value = mode
        _navDestination.value?.let { calculateRoutesTo(it) }
    }

    fun selectRouteOption(index: Int) {
        if (index in _routeOptions.value.indices) {
            _selectedRouteIndex.value = index
            _currentStepIndex.value = 0
            val chosen = _routeOptions.value[index]
            notifyShortcutIfVerified(chosen)
        }
    }

    fun calculateRoutesTo(destination: PlaceItem) {
        _navDestination.value = destination
        _selectedPlace.value = destination
        _isOffRouteAlert.value = false
        viewModelScope.launch {
            _isCalculatingRoute.value = true
            _routeError.value = null
            _currentStepIndex.value = 0
            try {
                val origin = _gpsReading.value
                val mode = _travelMode.value
                val pref = _routePreference.value
                val offlineOnly = settings.value.offlineModeOnly

                if (!offlineOnly && isNetworkConnected()) {
                    val stopChain = listOf(origin.latitude to origin.longitude) +
                        _waypoints.value.map { it.latitude to it.longitude } +
                        listOf(destination.latitude to destination.longitude)
                    val coords = stopChain.joinToString(";") { "${it.second},${it.first}" }

                    val response = runCatching {
                        NetworkModule.osrmApi.getRoutes(profile = mode.osrmProfile, coordinates = coords)
                    }.getOrNull()

                    if (response != null && response.code == "Ok" && response.routes.isNotEmpty()) {
                        val sorted = when (pref) {
                            RoutePreference.FASTEST -> response.routes.sortedBy { it.duration }
                            RoutePreference.SHORTEST -> response.routes.sortedBy { it.distance }
                            RoutePreference.BALANCED -> response.routes.sortedBy { it.duration * 0.6 + (it.distance / 15.0) * 0.4 }
                        }
                        val baseDist = sorted.first().distance
                        val options = sorted.mapIndexed { idx, dto ->
                            val isShortcut = idx > 0 && dto.distance < baseDist * 0.96
                            dto.toRouteOption(idx, mode, isShortcut)
                        }
                        _routeOptions.value = options
                        _selectedRouteIndex.value = 0
                        flyToLocation(
                            (origin.latitude + destination.latitude) / 2.0,
                            (origin.longitude + destination.longitude) / 2.0,
                            zoom = 9.5,
                        )
                        return@launch
                    }
                }

                // Offline corridor / fallback route when downloaded or offline
                val downloaded = withContext(Dispatchers.IO) { packageDao.getDownloadedPackages() }
                val fallbackRoute = buildOfflineCorridorRoute(origin.latitude, origin.longitude, _waypoints.value, destination, mode)
                _routeOptions.value = listOf(fallbackRoute)
                _selectedRouteIndex.value = 0
                if (downloaded.isEmpty() && !isNetworkConnected()) {
                    _routeError.value = "Offline corridor estimate shown (no internet and no regional routing pack downloaded)."
                }
            } catch (e: Exception) {
                Log.e(TAG, "Route calculation failed", e)
                _routeError.value = e.localizedMessage ?: "Unable to calculate route."
            } finally {
                _isCalculatingRoute.value = false
            }
        }
    }

    fun startActiveNavigation() {
        val route = _routeOptions.value.getOrNull(_selectedRouteIndex.value) ?: return
        _isNavigatingActive.value = true
        _currentStepIndex.value = 0
        _isOffRouteAlert.value = false
        _navigationBannerStatus.value = null
        approachSpokenForTrip = false
        _sheruState.value = SheruState.NAVIGATING

        val firstStep = route.steps.firstOrNull()
        if (firstStep != null) {
            flyToLocation(firstStep.latitude, firstStep.longitude, zoom = 16.0, tilt = if (settings.value.mapTiltEnabled) 45.0 else 0.0)
            if (settings.value.voiceGuidanceEnabled) {
                val lang = settings.value.voiceLanguage
                val speech = if (lang == "ur") firstStep.instructionUrdu else firstStep.instruction
                voiceEngine.speak(speech, lang, settings.value.voiceVolume)
            }
        }
        notifyShortcutIfVerified(route)
        startTenMinuteReminderLoop()
    }

    private fun startTenMinuteReminderLoop() {
        tenMinuteReminderJob?.cancel()
        tenMinuteReminderJob = viewModelScope.launch {
            while (_isNavigatingActive.value) {
                delay(TEN_MINUTES_MS)
                if (_isNavigatingActive.value && !_isOffRouteAlert.value && settings.value.correctRouteReminderEnabled) {
                    val lang = settings.value.voiceLanguage
                    val msg = if (lang == "ur") "آپ بالکل صحیح راستے پر جا رہے ہیں۔" else "You are going on the right path."
                    _navigationBannerStatus.value = msg
                    if (settings.value.voiceGuidanceEnabled) {
                        voiceEngine.speak(msg, lang, settings.value.voiceVolume)
                    }
                }
            }
        }
    }

    private fun notifyShortcutIfVerified(option: RouteOption) {
        if (!option.isShortcut || !settings.value.shortcutNotificationsEnabled) return
        val key = "${option.id}_${option.distanceMeters.toInt()}"
        if (notifiedShortcutIds.add(key)) {
            _shortcutNoticeBanner.value = "Verified shortcut selected (${formatCompactMeters(option.distanceMeters)})."
            if (settings.value.buzzerAlertsEnabled) {
                voiceEngine.playShortcutChime(settings.value.voiceVolume)
            }
        }
    }

    fun dismissShortcutBanner() {
        _shortcutNoticeBanner.value = null
    }

    private fun processLiveGpsNavigation(gps: GpsReading) {
        val route = _routeOptions.value.getOrNull(_selectedRouteIndex.value) ?: return
        val dest = _navDestination.value ?: return
        if (!gps.isLiveGps || gps.accuracyMeters > 65f) return

        // 1. Check destination arrival / near destination
        val distToDest = haversineMeters(gps.latitude, gps.longitude, dest.latitude, dest.longitude)
        if (distToDest <= 35.0) {
            _sheruState.value = SheruState.CELEBRATING
            _isNavigatingActive.value = false
            tenMinuteReminderJob?.cancel()
            val lang = settings.value.voiceLanguage
            val arrivedMsg = if (lang == "ur") "آپ اپنی منزل پر پہنچ گئے ہیں۔" else "You have arrived at your destination."
            _navigationBannerStatus.value = arrivedMsg
            if (settings.value.voiceGuidanceEnabled) {
                voiceEngine.speak(arrivedMsg, lang, settings.value.voiceVolume)
            }
            return
        } else if (distToDest <= 180.0 && !approachSpokenForTrip) {
            approachSpokenForTrip = true
            val lang = settings.value.voiceLanguage
            val nearMsg = if (lang == "ur") "بہت خوب! آپ اپنی منزل کے بالکل قریب پہنچ گئے ہیں۔" else "Wonderful! You are near to your location."
            _navigationBannerStatus.value = nearMsg
            if (settings.value.voiceGuidanceEnabled) {
                voiceEngine.speak(nearMsg, lang, settings.value.voiceVolume)
            }
        }

        // 2. Check off-route distance from verified route geometry
        if (route.geometryPoints.isNotEmpty()) {
            val minRouteDist = route.geometryPoints.minOf { pt ->
                haversineMeters(gps.latitude, gps.longitude, pt.first, pt.second)
            }
            val now = System.currentTimeMillis()
            if (minRouteDist > 95.0) {
                _isOffRouteAlert.value = true
                _sheruState.value = SheruState.WARNING
                if (now - lastOffRouteAlertMs > 25_000L) {
                    lastOffRouteAlertMs = now
                    if (settings.value.buzzerAlertsEnabled) {
                        voiceEngine.playWarningBuzzer(settings.value.voiceVolume)
                    }
                    val lang = settings.value.voiceLanguage
                    val warnMsg = if (lang == "ur") "آپ راستے سے ہٹ گئے ہیں۔" else "You have left the route."
                    _navigationBannerStatus.value = warnMsg
                    if (settings.value.voiceGuidanceEnabled) {
                        voiceEngine.speak(warnMsg, lang, settings.value.voiceVolume)
                    }
                    if (settings.value.autoRerouteEnabled) {
                        triggerReroute()
                    }
                }
            } else {
                _isOffRouteAlert.value = false
                if (_sheruState.value == SheruState.WARNING) _sheruState.value = SheruState.NAVIGATING
            }
        }

        // 3. Auto-advance step when within 30m of next maneuver
        val nextIdx = _currentStepIndex.value + 1
        if (nextIdx < route.steps.size) {
            val nextStep = route.steps[nextIdx]
            val distToNext = haversineMeters(gps.latitude, gps.longitude, nextStep.latitude, nextStep.longitude)
            if (distToNext <= 30.0) {
                _currentStepIndex.value = nextIdx
                if (settings.value.voiceGuidanceEnabled) {
                    val lang = settings.value.voiceLanguage
                    voiceEngine.speak(if (lang == "ur") nextStep.instructionUrdu else nextStep.instruction, lang, settings.value.voiceVolume)
                }
            }
        }

        // 4. Camera follow when heading-follow active
        if (settings.value.compassFollowHeading) {
            val heading = if (gps.bearing != 0f) gps.bearing.toDouble() else _compassBearing.value.toDouble()
            _mapCamera.value = _mapCamera.value.copy(
                latitude = gps.latitude,
                longitude = gps.longitude,
                bearing = if (settings.value.mapRotationEnabled) heading else 0.0,
                tilt = if (settings.value.mapTiltEnabled) 45.0 else 0.0,
            )
        }
    }

    fun advanceNavigationStep() {
        val route = _routeOptions.value.getOrNull(_selectedRouteIndex.value) ?: return
        val next = _currentStepIndex.value + 1
        if (next < route.steps.size) {
            _currentStepIndex.value = next
            val step = route.steps[next]
            flyToLocation(step.latitude, step.longitude, 16.0, tilt = if (settings.value.mapTiltEnabled) 45.0 else 0.0)
            if (settings.value.voiceGuidanceEnabled) {
                val lang = settings.value.voiceLanguage
                voiceEngine.speak(if (lang == "ur") step.instructionUrdu else step.instruction, lang, settings.value.voiceVolume)
            }
        } else {
            _sheruState.value = SheruState.CELEBRATING
            if (settings.value.voiceGuidanceEnabled) {
                val lang = settings.value.voiceLanguage
                val msg = if (lang == "ur") "آپ اپنی منزل پر پہنچ گئے ہیں۔" else "You have arrived at your destination."
                voiceEngine.speak(msg, lang, settings.value.voiceVolume)
            }
            _isNavigatingActive.value = false
            tenMinuteReminderJob?.cancel()
        }
    }

    fun triggerReroute() {
        val dest = _navDestination.value ?: return
        _sheruState.value = SheruState.THINKING
        calculateRoutesTo(dest)
    }

    fun stopNavigation() {
        _isNavigatingActive.value = false
        _isOffRouteAlert.value = false
        _navigationBannerStatus.value = null
        tenMinuteReminderJob?.cancel()
        _sheruState.value = SheruState.IDLE
        voiceEngine.stop()
    }

    // --- Parking & Trusted Contacts ---

    fun saveCurrentParking(note: String = "My Parked Vehicle") {
        val gps = _gpsReading.value
        val spot = ParkingSpot(
            latitude = gps.latitude,
            longitude = gps.longitude,
            note = note.ifBlank { "My Parked Vehicle" },
            savedAtMillis = System.currentTimeMillis(),
        )
        val json = JSONObject().apply {
            put("lat", spot.latitude)
            put("lon", spot.longitude)
            put("note", spot.note)
            put("ts", spot.savedAtMillis)
        }.toString()
        viewModelScope.launch {
            prefsStore.setSavedParkingRaw(json)
            _offlineMessage.value = "Parking location saved at current GPS coordinates."
        }
    }

    fun clearSavedParking() {
        viewModelScope.launch {
            prefsStore.setSavedParkingRaw("")
            _offlineMessage.value = "Saved parking location cleared."
        }
    }

    fun buildParkedCarPlace(spot: ParkingSpot): PlaceItem = PlaceItem(
        id = "parked_car",
        name = spot.note,
        address = String.format("%.5f° N, %.5f° E", spot.latitude, spot.longitude),
        category = "Parking Spot",
        province = "Pakistan",
        latitude = spot.latitude,
        longitude = spot.longitude,
        description = "Saved parked vehicle coordinates.",
        sourceAttribution = "Device GPS Parking Pin",
    )

    fun addTrustedContact(name: String, phone: String) {
        if (name.isBlank() || phone.isBlank()) return
        val updated = trustedContacts.value + TrustedContact(
            id = "tc_${System.currentTimeMillis()}",
            name = name.trim(),
            phone = phone.trim(),
        )
        persistTrustedContacts(updated)
    }

    fun removeTrustedContact(id: String) {
        val updated = trustedContacts.value.filterNot { it.id == id }
        persistTrustedContacts(updated)
    }

    private fun persistTrustedContacts(list: List<TrustedContact>) {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(JSONObject().apply {
                put("id", c.id)
                put("name", c.name)
                put("phone", c.phone)
            })
        }
        viewModelScope.launch { prefsStore.setTrustedContactsRaw(arr.toString()) }
    }

    // --- Weather (Open-Meteo + Room Cache) ---

    fun fetchWeather(lat: Double, lon: Double, locationName: String) {
        viewModelScope.launch {
            _isLoadingWeather.value = true
            _weatherError.value = null
            val key = "${(lat * 10).toInt()}_${(lon * 10).toInt()}"
            try {
                if (!settings.value.offlineModeOnly && isNetworkConnected()) {
                    val res = NetworkModule.openMeteoApi.getForecast(lat, lon)
                    val cur = res.current
                    val daily = res.daily
                    if (cur != null) {
                        val forecastList = if (daily != null) {
                            daily.time.indices.map { i ->
                                val code = daily.weatherCode.getOrElse(i) { 0 }
                                WeatherDayForecast(
                                    dateLabel = daily.time[i].takeLast(5),
                                    condition = wmoCodeToLabel(code),
                                    weatherCode = code,
                                    maxTempC = daily.temperature2mMax.getOrElse(i) { cur.temperature2m },
                                    minTempC = daily.temperature2mMin.getOrElse(i) { cur.temperature2m - 6 },
                                )
                            }
                        } else emptyList()

                        val now = System.currentTimeMillis()
                        val data = WeatherData(
                            locationName = locationName,
                            latitude = lat,
                            longitude = lon,
                            temperatureC = cur.temperature2m,
                            humidityPercent = cur.relativeHumidity2m,
                            windSpeedKmh = cur.windSpeed10m,
                            weatherCode = cur.weatherCode,
                            conditionLabel = wmoCodeToLabel(cur.weatherCode),
                            forecast = forecastList,
                            lastUpdatedMillis = now,
                            isCachedOffline = false,
                        )
                        _weatherState.value = data
                        withContext(Dispatchers.IO) {
                            weatherDao.upsert(
                                WeatherCacheEntity(
                                    locationKey = key,
                                    locationName = locationName,
                                    latitude = lat,
                                    longitude = lon,
                                    temperatureC = data.temperatureC,
                                    humidityPercent = data.humidityPercent,
                                    windSpeedKmh = data.windSpeedKmh,
                                    weatherCode = data.weatherCode,
                                    conditionLabel = data.conditionLabel,
                                    forecastJson = serializeForecast(forecastList),
                                    lastUpdatedMillis = now,
                                )
                            )
                        }
                        return@launch
                    }
                }

                val cached = withContext(Dispatchers.IO) {
                    weatherDao.getByKey(key) ?: weatherDao.getLatest()
                }
                if (cached != null) {
                    _weatherState.value = WeatherData(
                        locationName = cached.locationName,
                        latitude = cached.latitude,
                        longitude = cached.longitude,
                        temperatureC = cached.temperatureC,
                        humidityPercent = cached.humidityPercent,
                        windSpeedKmh = cached.windSpeedKmh,
                        weatherCode = cached.weatherCode,
                        conditionLabel = cached.conditionLabel,
                        forecast = deserializeForecast(cached.forecastJson),
                        lastUpdatedMillis = cached.lastUpdatedMillis,
                        isCachedOffline = true,
                    )
                } else {
                    _weatherError.value = "Weather unavailable offline — no cached forecast saved yet."
                }
            } catch (e: Exception) {
                Log.w(TAG, "Weather fetch failed, checking cache", e)
                val cached = withContext(Dispatchers.IO) { weatherDao.getByKey(key) ?: weatherDao.getLatest() }
                if (cached != null) {
                    _weatherState.value = WeatherData(
                        locationName = cached.locationName,
                        latitude = cached.latitude,
                        longitude = cached.longitude,
                        temperatureC = cached.temperatureC,
                        humidityPercent = cached.humidityPercent,
                        windSpeedKmh = cached.windSpeedKmh,
                        weatherCode = cached.weatherCode,
                        conditionLabel = cached.conditionLabel,
                        forecast = deserializeForecast(cached.forecastJson),
                        lastUpdatedMillis = cached.lastUpdatedMillis,
                        isCachedOffline = true,
                    )
                } else {
                    _weatherError.value = e.localizedMessage ?: "Failed to load weather."
                }
            } finally {
                _isLoadingWeather.value = false
            }
        }
    }

    // --- Offline Maps Management ---

    fun downloadOfflinePackage(pkg: OfflinePackageEntity, quality: DownloadQuality) {
        if (!isNetworkConnected()) {
            _offlineMessage.value = "Internet connection required to download map tiles."
            return
        }
        offlineMapManager.startDownload(pkg, quality) { err ->
            _offlineMessage.value = err
        }
    }

    fun downloadCustomBoundingArea(
        areaName: String,
        minLat: Double,
        minLon: Double,
        maxLat: Double,
        maxLon: Double,
        quality: DownloadQuality,
    ) {
        val customPkg = OfflinePackageEntity(
            packageId = "custom_${System.currentTimeMillis()}",
            name = areaName.ifBlank { "Custom Selected Area" },
            region = "Custom Map Selection",
            province = _selectedProvince.value.displayName,
            estimatedSizeMb = 45,
            latestVersion = "2026.12",
            minLat = minLat,
            minLon = minLon,
            maxLat = maxLat,
            maxLon = maxLon,
            hasOfflineRouting = true,
            hasSatelliteCache = true,
        )
        viewModelScope.launch(Dispatchers.IO) {
            packageDao.upsert(customPkg)
        }
        downloadOfflinePackage(customPkg, quality)
    }

    fun pauseOfflinePackage(pkg: OfflinePackageEntity) {
        offlineMapManager.pauseDownload(pkg)
    }

    fun resumeOfflinePackage(pkg: OfflinePackageEntity) {
        offlineMapManager.resumeDownload(pkg) { err ->
            _offlineMessage.value = err
        }
    }

    fun deleteOfflinePackage(pkg: OfflinePackageEntity) {
        offlineMapManager.deleteDownload(pkg) {
            _offlineMessage.value = "Deleted ${pkg.name} offline data."
        }
    }

    fun clearOfflineMessage() {
        _offlineMessage.value = null
    }

    // --- Sheru Guidance ---

    fun setSheruState(state: SheruState) {
        _sheruState.value = state
    }

    fun getContextualGuidance(screenId: String): ContextualGuidance {
        val downloadedCount = offlinePackages.value.count { it.status == DownloadStatus.COMPLETED.name }
        val ctx = GuidanceContextState(
            hasLocationPermission = _hasLocationPermission.value,
            isOffline = settings.value.offlineModeOnly || !isNetworkConnected(),
            downloadedPacksCount = downloadedCount,
            hasSelectedPlace = _selectedPlace.value != null,
            hasCalculatedRoutes = _routeOptions.value.isNotEmpty(),
            isNavigatingActive = _isNavigatingActive.value,
        )
        return SheruGuidanceRepository.getGuidanceForScreen(screenId, ctx)
    }

    fun getContextualTip(screenName: String): String =
        getContextualGuidance(screenName).shortSummary

    fun shouldAutoShowGuidance(
        screenId: String,
        settingsState: UserSettingsState,
        dismissedInSession: Set<String>,
    ): Boolean {
        if (!settingsState.guidanceAutoShowEnabled) return false
        if (screenId in dismissedInSession || screenId in settingsState.seenGuidanceScreens) return false
        return getContextualGuidance(screenId).showAutomaticallyOnFirstVisit
    }

    fun dismissGuidance(screenId: String, rememberDismissal: Boolean = true) {
        _sessionDismissedScreens.value = _sessionDismissedScreens.value + screenId
        if (rememberDismissal) {
            viewModelScope.launch {
                prefsStore.markGuidanceScreenSeen(screenId)
            }
        }
    }

    fun resetGuidanceTips() {
        _sessionDismissedScreens.value = emptySet()
        viewModelScope.launch {
            prefsStore.resetSeenGuidanceScreens()
        }
    }

    fun setGuidanceAutoShow(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.setGuidanceAutoShowEnabled(enabled)
        }
    }

    fun speakMessage(text: String) {
        voiceEngine.speak(text, settings.value.voiceLanguage, settings.value.voiceVolume)
    }

    override fun onCleared() {
        super.onCleared()
        tenMinuteReminderJob?.cancel()
        voiceEngine.shutdown()
    }

    // --- Helpers ---

    private fun OfflinePlaceEntity.toDomain() = PlaceItem(
        id = placeId,
        name = name,
        address = address,
        category = category,
        province = province,
        latitude = latitude,
        longitude = longitude,
        description = description,
        sourceAttribution = "TA MAPS Verified Pakistan Gazetteer",
        isOfflineVerified = true,
    )

    private fun NominatimPlaceDto.toDomain(forcedCategory: String? = null): PlaceItem {
        val title = name?.takeIf { it.isNotBlank() }
            ?: displayName.substringBefore(",").trim().ifEmpty { "Marked Location" }
        val prov = address?.state ?: "Pakistan"
        val cat = forcedCategory ?: type?.replace('_', ' ')?.replaceFirstChar { it.uppercase() } ?: "Place"
        return PlaceItem(
            id = "osm_$placeId",
            name = title,
            address = displayName,
            category = cat,
            province = prov,
            latitude = lat.toDoubleOrNull() ?: 33.6844,
            longitude = lon.toDoubleOrNull() ?: 73.0479,
            description = "$cat in $prov, Pakistan.",
            openingHours = extratags?.openingHours,
            contactPhone = extratags?.phone,
            sourceAttribution = "OpenStreetMap Nominatim",
            isOfflineVerified = false,
        )
    }

    private fun OsrmRouteDto.toRouteOption(index: Int, mode: TravelMode, isShortcut: Boolean): RouteOption {
        val points = geometry.coordinates.mapNotNull { pair ->
            if (pair.size >= 2) pair[1] to pair[0] else null
        }
        val adjustedDuration = if (mode == TravelMode.MOTORCYCLE) duration * 1.1 else duration
        val steps = legs.flatMap { it.steps }.map { step ->
            val road = step.name.ifBlank { "Main Road" }
            val action = when (step.maneuver.type) {
                "depart" -> "Head onto $road"
                "arrive" -> "Arrive at destination"
                "turn" -> "Turn ${step.maneuver.modifier ?: "ahead"} onto $road"
                "roundabout" -> "Enter roundabout toward $road"
                "fork" -> "Keep ${step.maneuver.modifier ?: "straight"} onto $road"
                else -> "Continue along $road"
            }
            val urdu = when (step.maneuver.type) {
                "depart" -> "$road پر سفر شروع کریں"
                "arrive" -> "آپ اپنی منزل پر پہنچ گئے ہیں"
                "turn" -> if (step.maneuver.modifier?.contains("left") == true) "$road پر بائیں مڑیں" else "$road پر دائیں مڑیں"
                else -> "$road پر سیدھے چلتے رہیں"
            }
            val lat = step.maneuver.location.getOrElse(1) { points.firstOrNull()?.first ?: 33.6844 }
            val lon = step.maneuver.location.getOrElse(0) { points.firstOrNull()?.second ?: 73.0479 }
            val lanes = step.intersections.firstOrNull()?.lanes?.map { lane ->
                val dir = lane.indications.firstOrNull() ?: "straight"
                if (lane.valid) "*$dir" else dir
            } ?: emptyList()

            RouteStep(
                instruction = action,
                instructionUrdu = urdu,
                roadName = road,
                distanceMeters = step.distance,
                durationSeconds = step.duration,
                maneuverType = step.maneuver.type,
                modifier = step.maneuver.modifier.orEmpty(),
                latitude = lat,
                longitude = lon,
                lanes = lanes,
            )
        }
        val label = when {
            index == 0 -> "Recommended Route"
            isShortcut -> "Verified Shortcut $index"
            else -> "Alternative Route $index"
        }
        return RouteOption(
            id = "route_$index",
            label = label,
            isRecommended = index == 0,
            distanceMeters = distance,
            durationSeconds = adjustedDuration,
            geometryPoints = points,
            steps = steps.ifEmpty {
                listOf(
                    RouteStep("Follow highlighted route", "نشاندہی شدہ راستے پر چلیں", "Highway", distance, adjustedDuration, "depart", "", points.firstOrNull()?.first ?: 33.6844, points.firstOrNull()?.second ?: 73.0479)
                )
            },
            isOfflineEstimate = false,
            isShortcut = isShortcut,
        )
    }

    private fun buildOfflineCorridorRoute(
        startLat: Double,
        startLon: Double,
        waypoints: List<PlaceItem>,
        destination: PlaceItem,
        mode: TravelMode,
    ): RouteOption {
        val chain = listOf(startLat to startLon) + waypoints.map { it.latitude to it.longitude } + listOf(destination.latitude to destination.longitude)
        var totalMeters = 0.0
        val steps = mutableListOf<RouteStep>()
        for (i in 0 until chain.lastIndex) {
            val a = chain[i]
            val b = chain[i + 1]
            val segDist = haversineMeters(a.first, a.second, b.first, b.second) * 1.25
            totalMeters += segDist
            val segDur = (segDist / 1000.0) / mode.avgSpeedKmh * 3600.0
            val targetName = if (i < waypoints.size) waypoints[i].name else destination.name
            steps.add(
                RouteStep(
                    instruction = if (i == chain.lastIndex - 1) "Proceed toward $targetName" else "Stop ${i + 1}: Head to $targetName",
                    instructionUrdu = "$targetName کی طرف بڑھیں",
                    roadName = destination.province,
                    distanceMeters = segDist,
                    durationSeconds = segDur,
                    maneuverType = if (i == chain.lastIndex - 1) "arrive" else "depart",
                    modifier = "",
                    latitude = b.first,
                    longitude = b.second,
                )
            )
        }
        val durationSec = (totalMeters / 1000.0) / mode.avgSpeedKmh * 3600.0
        return RouteOption(
            id = "offline_corridor",
            label = "Offline Corridor Route",
            isRecommended = true,
            distanceMeters = totalMeters,
            durationSeconds = durationSec,
            geometryPoints = chain,
            steps = steps,
            isOfflineEstimate = true,
        )
    }

    private fun findNearestCityName(lat: Double, lon: Double): String {
        val cities = listOf(
            "Islamabad" to (33.6844 to 73.0479),
            "Lahore" to (31.5204 to 74.3587),
            "Karachi" to (24.8607 to 67.0011),
            "Peshawar" to (34.0151 to 71.5249),
            "Quetta" to (30.1798 to 66.9750),
            "Multan" to (30.1575 to 71.5249),
            "Faisalabad" to (31.4504 to 73.1350),
            "Gilgit" to (35.9208 to 74.3089),
            "Muzaffarabad" to (34.3700 to 73.4711),
        )
        return cities.minByOrNull { haversineMeters(lat, lon, it.second.first, it.second.second) }?.first ?: "Islamabad"
    }

    private fun formatCompactMeters(meters: Double): String =
        if (meters < 1000) "${meters.toInt()} m" else String.format("%.1f km", meters / 1000.0)

    private fun wmoCodeToLabel(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1, 2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55 -> "Light Drizzle"
        61, 63, 65 -> "Rain"
        71, 73, 75 -> "Snowfall"
        80, 81, 82 -> "Rain Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Fair"
    }

    private fun parseParkingSpot(raw: String): ParkingSpot? = runCatching {
        if (raw.isBlank()) return null
        val obj = JSONObject(raw)
        ParkingSpot(
            latitude = obj.getDouble("lat"),
            longitude = obj.getDouble("lon"),
            note = obj.optString("note", "Parked Vehicle"),
            savedAtMillis = obj.optLong("ts", System.currentTimeMillis()),
        )
    }.getOrNull()

    private fun parseTrustedContacts(raw: String): List<TrustedContact> = runCatching {
        if (raw.isBlank()) return emptyList()
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            TrustedContact(
                id = obj.getString("id"),
                name = obj.getString("name"),
                phone = obj.getString("phone"),
            )
        }
    }.getOrElse { emptyList() }

    private fun serializeForecast(list: List<WeatherDayForecast>): String {
        val arr = JSONArray()
        list.forEach { day ->
            arr.put(
                JSONObject().apply {
                    put("dateLabel", day.dateLabel)
                    put("condition", day.condition)
                    put("weatherCode", day.weatherCode)
                    put("maxTempC", day.maxTempC)
                    put("minTempC", day.minTempC)
                }
            )
        }
        return arr.toString()
    }

    private fun deserializeForecast(raw: String): List<WeatherDayForecast> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            WeatherDayForecast(
                dateLabel = obj.getString("dateLabel"),
                condition = obj.getString("condition"),
                weatherCode = obj.getInt("weatherCode"),
                maxTempC = obj.getDouble("maxTempC"),
                minTempC = obj.getDouble("minTempC"),
            )
        }
    }.getOrElse { emptyList() }
}

fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371000.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    return 2 * r * atan2(sqrt(a), sqrt(1 - a))
}
