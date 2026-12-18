package com.example.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.DownloadQuality
import com.example.data.model.MapLayerMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ta_maps_prefs")

data class UserSettingsState(
    val mapType: MapLayerMode = MapLayerMode.STANDARD,
    val voiceLanguage: String = "en",
    val voiceGuidanceEnabled: Boolean = true,
    val voiceVolume: Float = 1.0f,
    val buzzerAlertsEnabled: Boolean = true,
    val shortcutNotificationsEnabled: Boolean = true,
    val correctRouteReminderEnabled: Boolean = true,
    val units: String = "metric",
    val speedUnits: String = "kmh",
    val offlineModeOnly: Boolean = false,
    val downloadQuality: DownloadQuality = DownloadQuality.STANDARD,
    val notificationsEnabled: Boolean = true,
    val historyRecordingEnabled: Boolean = true,
    val highContrastMode: Boolean = false,
    val reduceMotion: Boolean = false,
    val mapTiltEnabled: Boolean = true,
    val mapRotationEnabled: Boolean = true,
    val buildings3DEnabled: Boolean = true,
    val autoRerouteEnabled: Boolean = true,
    val darkMapAppearance: Boolean = true,
    val themeMode: String = "dark", // "dark", "light", "auto"
    val compassFollowHeading: Boolean = false,
    val highAccuracyGps: Boolean = true,
    val locationSharingEnabled: Boolean = false,
    val locationShareMinutes: Int = 60,
    val savedParkingRaw: String = "",
    val trustedContactsRaw: String = "",
    val guidanceAutoShowEnabled: Boolean = true,
    val seenGuidanceScreens: Set<String> = emptySet(),
)

class UserPreferencesStore(private val context: Context) {

    private object Keys {
        val MAP_TYPE = stringPreferencesKey("map_type")
        val VOICE_LANG = stringPreferencesKey("voice_lang")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val VOICE_VOLUME = floatPreferencesKey("voice_volume")
        val BUZZER_ALERTS = booleanPreferencesKey("buzzer_alerts")
        val SHORTCUT_NOTIFS = booleanPreferencesKey("shortcut_notifs")
        val CORRECT_ROUTE_REMINDER = booleanPreferencesKey("correct_route_reminder")
        val UNITS = stringPreferencesKey("units")
        val SPEED_UNITS = stringPreferencesKey("speed_units")
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode")
        val DOWNLOAD_QUALITY = stringPreferencesKey("download_quality")
        val NOTIFICATIONS = booleanPreferencesKey("notifications")
        val HISTORY_RECORDING = booleanPreferencesKey("history_recording")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val MAP_TILT = booleanPreferencesKey("map_tilt")
        val MAP_ROTATION = booleanPreferencesKey("map_rotation")
        val BUILDINGS_3D = booleanPreferencesKey("buildings_3d")
        val AUTO_REROUTE = booleanPreferencesKey("auto_reroute")
        val DARK_APPEARANCE = booleanPreferencesKey("dark_appearance")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COMPASS_FOLLOW_HEADING = booleanPreferencesKey("compass_follow_heading")
        val HIGH_ACCURACY_GPS = booleanPreferencesKey("high_accuracy_gps")
        val LOCATION_SHARING = booleanPreferencesKey("location_sharing")
        val LOCATION_SHARE_MINS = intPreferencesKey("location_share_mins")
        val SAVED_PARKING = stringPreferencesKey("saved_parking")
        val TRUSTED_CONTACTS = stringPreferencesKey("trusted_contacts")
        val GUIDANCE_AUTO_SHOW = booleanPreferencesKey("guidance_auto_show")
        val SEEN_GUIDANCE_SCREENS = stringSetPreferencesKey("seen_guidance_screens")
    }

    val settingsFlow: Flow<UserSettingsState> = context.dataStore.data.map { prefs ->
        UserSettingsState(
            mapType = MapLayerMode.fromKey(prefs[Keys.MAP_TYPE]),
            voiceLanguage = prefs[Keys.VOICE_LANG] ?: "en",
            voiceGuidanceEnabled = prefs[Keys.VOICE_ENABLED] ?: true,
            voiceVolume = prefs[Keys.VOICE_VOLUME] ?: 1.0f,
            buzzerAlertsEnabled = prefs[Keys.BUZZER_ALERTS] ?: true,
            shortcutNotificationsEnabled = prefs[Keys.SHORTCUT_NOTIFS] ?: true,
            correctRouteReminderEnabled = prefs[Keys.CORRECT_ROUTE_REMINDER] ?: true,
            units = prefs[Keys.UNITS] ?: "metric",
            speedUnits = prefs[Keys.SPEED_UNITS] ?: "kmh",
            offlineModeOnly = prefs[Keys.OFFLINE_MODE] ?: false,
            downloadQuality = DownloadQuality.entries.firstOrNull { it.name == prefs[Keys.DOWNLOAD_QUALITY] }
                ?: DownloadQuality.STANDARD,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            historyRecordingEnabled = prefs[Keys.HISTORY_RECORDING] ?: true,
            highContrastMode = prefs[Keys.HIGH_CONTRAST] ?: false,
            reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
            mapTiltEnabled = prefs[Keys.MAP_TILT] ?: true,
            mapRotationEnabled = prefs[Keys.MAP_ROTATION] ?: true,
            buildings3DEnabled = prefs[Keys.BUILDINGS_3D] ?: true,
            autoRerouteEnabled = prefs[Keys.AUTO_REROUTE] ?: true,
            darkMapAppearance = prefs[Keys.DARK_APPEARANCE] ?: true,
            themeMode = prefs[Keys.THEME_MODE] ?: "dark",
            compassFollowHeading = prefs[Keys.COMPASS_FOLLOW_HEADING] ?: false,
            highAccuracyGps = prefs[Keys.HIGH_ACCURACY_GPS] ?: true,
            locationSharingEnabled = prefs[Keys.LOCATION_SHARING] ?: false,
            locationShareMinutes = prefs[Keys.LOCATION_SHARE_MINS] ?: 60,
            savedParkingRaw = prefs[Keys.SAVED_PARKING] ?: "",
            trustedContactsRaw = prefs[Keys.TRUSTED_CONTACTS] ?: "",
            guidanceAutoShowEnabled = prefs[Keys.GUIDANCE_AUTO_SHOW] ?: true,
            seenGuidanceScreens = prefs[Keys.SEEN_GUIDANCE_SCREENS] ?: emptySet(),
        )
    }

    suspend fun setMapType(mode: MapLayerMode) {
        context.dataStore.edit { it[Keys.MAP_TYPE] = mode.key }
    }

    suspend fun setVoiceLanguage(lang: String) {
        context.dataStore.edit { it[Keys.VOICE_LANG] = lang }
    }

    suspend fun setVoiceGuidanceEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOICE_ENABLED] = enabled }
    }

    suspend fun setVoiceVolume(volume: Float) {
        context.dataStore.edit { it[Keys.VOICE_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setBuzzerAlertsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BUZZER_ALERTS] = enabled }
    }

    suspend fun setShortcutNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHORTCUT_NOTIFS] = enabled }
    }

    suspend fun setCorrectRouteReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CORRECT_ROUTE_REMINDER] = enabled }
    }

    suspend fun setUnits(units: String) {
        context.dataStore.edit { it[Keys.UNITS] = units }
    }

    suspend fun setSpeedUnits(units: String) {
        context.dataStore.edit { it[Keys.SPEED_UNITS] = units }
    }

    suspend fun setOfflineModeOnly(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OFFLINE_MODE] = enabled }
    }

    suspend fun setDownloadQuality(quality: DownloadQuality) {
        context.dataStore.edit { it[Keys.DOWNLOAD_QUALITY] = quality.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setHistoryRecordingEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HISTORY_RECORDING] = enabled }
    }

    suspend fun setHighContrastMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun setReduceMotion(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCE_MOTION] = enabled }
    }

    suspend fun setMapTiltEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MAP_TILT] = enabled }
    }

    suspend fun setMapRotationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MAP_ROTATION] = enabled }
    }

    suspend fun setBuildings3DEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BUILDINGS_3D] = enabled }
    }

    suspend fun setAutoRerouteEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_REROUTE] = enabled }
    }

    suspend fun setDarkMapAppearance(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_APPEARANCE] = enabled }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit {
            it[Keys.THEME_MODE] = mode
            it[Keys.DARK_APPEARANCE] = mode != "light"
        }
    }

    suspend fun setCompassFollowHeading(enabled: Boolean) {
        context.dataStore.edit { it[Keys.COMPASS_FOLLOW_HEADING] = enabled }
    }

    suspend fun setHighAccuracyGps(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HIGH_ACCURACY_GPS] = enabled }
    }

    suspend fun setLocationSharing(enabled: Boolean, durationMinutes: Int? = null) {
        context.dataStore.edit {
            it[Keys.LOCATION_SHARING] = enabled
            if (durationMinutes != null) it[Keys.LOCATION_SHARE_MINS] = durationMinutes
        }
    }

    suspend fun setSavedParkingRaw(raw: String) {
        context.dataStore.edit { it[Keys.SAVED_PARKING] = raw }
    }

    suspend fun setTrustedContactsRaw(raw: String) {
        context.dataStore.edit { it[Keys.TRUSTED_CONTACTS] = raw }
    }

    suspend fun setGuidanceAutoShowEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.GUIDANCE_AUTO_SHOW] = enabled }
    }

    suspend fun markGuidanceScreenSeen(screenId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SEEN_GUIDANCE_SCREENS] ?: emptySet()
            prefs[Keys.SEEN_GUIDANCE_SCREENS] = current + screenId
        }
    }

    suspend fun resetSeenGuidanceScreens() {
        context.dataStore.edit { it.remove(Keys.SEEN_GUIDANCE_SCREENS) }
    }
}
