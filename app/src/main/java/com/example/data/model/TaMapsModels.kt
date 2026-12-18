package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MapLayerMode(val key: String, val label: String, val subtitle: String) {
    STANDARD("standard", "Street Map", "OpenStreetMap road network & city streets"),
    SATELLITE("satellite", "Satellite", "Esri World Imagery aerial view"),
    HYBRID("hybrid", "Hybrid", "Satellite imagery with road & city labels"),
    TERRAIN("terrain", "Terrain", "OpenTopoMap elevation contours & peaks"),
    MAP_3D("3d", "3D Map", "Tilted 3D buildings & terrain perspective");

    companion object {
        fun fromKey(key: String?): MapLayerMode =
            entries.firstOrNull { it.key == key } ?: STANDARD
    }
}

enum class RoutePreference(val label: String) {
    FASTEST("Fastest"),
    SHORTEST("Shortest"),
    BALANCED("Balanced")
}

enum class TravelMode(val osrmProfile: String, val label: String, val avgSpeedKmh: Double) {
    DRIVING("driving", "Driving", 52.0),
    MOTORCYCLE("driving", "Motorcycle", 45.0),
    CYCLING("cycling", "Cycling", 16.0),
    WALKING("foot", "Walking", 4.8)
}

enum class SheruState {
    IDLE,
    WALKING,
    TALKING,
    WAVING,
    POINTING,
    THINKING,
    CELEBRATING,
    WARNING,
    NAVIGATING
}

enum class PakistanProvince(val displayName: String, val centerLat: Double, val centerLon: Double) {
    ALL("All Pakistan", 30.3753, 69.3451),
    ISLAMABAD("Islamabad Capital Territory", 33.6844, 73.0479),
    PUNJAB("Punjab", 31.1704, 72.7097),
    SINDH("Sindh", 25.8943, 68.5247),
    KPK("Khyber Pakhtunkhwa", 34.9526, 72.3311),
    BALOCHISTAN("Balochistan", 28.4907, 65.0958),
    GILGIT_BALTISTAN("Gilgit-Baltistan", 35.8026, 74.9832),
    AJK("Azad Jammu & Kashmir", 34.3700, 73.4711)
}

enum class PoiCategory(val id: String, val label: String, val osmTag: String) {
    RESTAURANT("Restaurant", "Restaurants", "restaurant"),
    HOSPITAL("Hospital", "Hospitals", "hospital"),
    PETROL("Petrol Station", "Petrol Stations", "fuel"),
    HOTEL("Hotel", "Hotels", "hotel"),
    ATM("ATM", "ATMs", "atm"),
    SHOPPING("Shopping", "Shopping", "marketplace"),
    MOSQUE("Mosque", "Mosques", "mosque"),
    PARK("Park", "Parks", "park"),
    ATTRACTION("Tourist Attraction", "Tourist Places", "attraction"),
    UNIVERSITY("University", "Universities", "university"),
    SCHOOL("School", "Schools", "school"),
    PHARMACY("Pharmacy", "Pharmacies", "pharmacy"),
    GOVT_OFFICE("Government Office", "Govt. Offices", "townhall")
}

data class PlaceItem(
    val id: String,
    val name: String,
    val address: String,
    val category: String,
    val province: String,
    val latitude: Double,
    val longitude: Double,
    val description: String = "",
    val openingHours: String? = null,
    val contactPhone: String? = null,
    val photoUrl: String? = null,
    val sourceAttribution: String = "OpenStreetMap / TA MAPS Gazetteer",
    val isOfflineVerified: Boolean = false,
)

data class RouteStep(
    val instruction: String,
    val instructionUrdu: String,
    val roadName: String,
    val distanceMeters: Double,
    val durationSeconds: Double,
    val maneuverType: String,
    val modifier: String,
    val latitude: Double,
    val longitude: Double,
    val lanes: List<String> = emptyList(),
)

data class RouteOption(
    val id: String,
    val label: String,
    val isRecommended: Boolean,
    val distanceMeters: Double,
    val durationSeconds: Double,
    val geometryPoints: List<Pair<Double, Double>>,
    val steps: List<RouteStep>,
    val isOfflineEstimate: Boolean = false,
    val isShortcut: Boolean = false,
)

data class ParkingSpot(
    val latitude: Double,
    val longitude: Double,
    val note: String = "Parked Vehicle",
    val savedAtMillis: Long = System.currentTimeMillis(),
)

data class TrustedContact(
    val id: String,
    val name: String,
    val phone: String,
)

data class WeatherDayForecast(
    val dateLabel: String,
    val condition: String,
    val weatherCode: Int,
    val maxTempC: Double,
    val minTempC: Double,
)

data class WeatherData(
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val temperatureC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val weatherCode: Int,
    val conditionLabel: String,
    val forecast: List<WeatherDayForecast>,
    val lastUpdatedMillis: Long,
    val isCachedOffline: Boolean,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val homeProvince: String = "Punjab",
    val photoUrl: String? = null,
    val role: String = "user",
    val accountStatus: String = "active",
    val voiceLanguage: String = "en",
    val units: String = "metric",
    val preferredMapType: String = "standard",
    val historyRecordingEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SavedPlace(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val address: String = "",
    val category: String = "Landmark",
    val listName: String = "Favourites",
    val province: String = "Punjab",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LocationHistoryEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val placeName: String = "",
    val address: String = "",
    val category: String = "Place",
    val actionType: String = "searched",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CommunitySubmission(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val submissionType: String = "missing_place",
    val title: String = "",
    val description: String = "",
    val category: String = "Landmark",
    val province: String = "Punjab",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val status: String = "pending",
    val validationRisk: String = "medium",
    val moderatorNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RoadReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val roadName: String = "",
    val city: String = "",
    val province: String = "Punjab",
    val severity: String = "moderate",
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SupportReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val category: String = "Bug",
    val description: String = "",
    val screenName: String = "General",
    val status: String = "open",
    val adminReply: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppConfigItem(
    @DocumentId val id: String = "",
    val configType: String = "announcement",
    val title: String = "",
    val subtitle: String = "",
    val value: String = "",
    val enabled: Boolean = true,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminAuditLog(
    @DocumentId val id: String = "",
    val adminId: String = "",
    val adminEmail: String = "",
    val action: String = "",
    val targetPath: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

data class ChatMessage(
    val id: String,
    val isFromUser: Boolean,
    val text: String,
    val isOfflineFallback: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis(),
)
