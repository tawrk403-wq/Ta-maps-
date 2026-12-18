package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.TaMapsFirestoreRepository
import com.example.data.model.AdminAuditLog
import com.example.data.model.AppConfigItem
import com.example.data.model.CommunitySubmission
import com.example.data.model.LocationHistoryEntry
import com.example.data.model.PlaceItem
import com.example.data.model.RoadReport
import com.example.data.model.SavedPlace
import com.example.data.model.SupportReport
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "CloudUserViewModel"

class CloudUserViewModel(
    private val repository: TaMapsFirestoreRepository,
    val currentUserId: String,
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(errorLabel: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, errorLabel, rootError)
                emit(UiState.Error(rootError.message ?: errorLabel))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiStateFlow("Failed to load user profile")

    val savedPlaces: StateFlow<UiState<List<SavedPlace>>> =
        repository.observeSavedPlaces(currentUserId).toUiStateFlow("Failed to load saved places")

    val locationHistory: StateFlow<UiState<List<LocationHistoryEntry>>> =
        repository.observeLocationHistory(currentUserId).toUiStateFlow("Failed to load location history")

    val userSubmissions: StateFlow<UiState<List<CommunitySubmission>>> =
        repository.observeUserSubmissions(currentUserId).toUiStateFlow("Failed to load submissions")

    val roadReports: StateFlow<UiState<List<RoadReport>>> =
        repository.observeRoadReports(currentUserId).toUiStateFlow("Failed to load road reports")

    val userSupportReports: StateFlow<UiState<List<SupportReport>>> =
        repository.observeUserSupportReports(currentUserId).toUiStateFlow("Failed to load support tickets")

    val appConfig: StateFlow<UiState<List<AppConfigItem>>> =
        repository.observeAppConfig(currentUserId).toUiStateFlow("Failed to load app configuration")

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    // Admin streams (collected only when admin panel screens are active and user is verified admin)
    val adminUsers: StateFlow<UiState<List<UserProfile>>> =
        repository.observeAllUsersAdmin(currentUserId).toUiStateFlow("Admin authorization required to list users")

    val adminSubmissions: StateFlow<UiState<List<CommunitySubmission>>> =
        repository.observeAllSubmissionsAdmin(currentUserId).toUiStateFlow("Admin authorization required to moderate submissions")

    val adminSupportReports: StateFlow<UiState<List<SupportReport>>> =
        repository.observeAllSupportReportsAdmin(currentUserId).toUiStateFlow("Admin authorization required to view reports")

    val adminAuditLogs: StateFlow<UiState<List<AdminAuditLog>>> =
        repository.observeAuditLogsAdmin(currentUserId).toUiStateFlow("Admin authorization required to view audit logs")

    init {
        viewModelScope.launch {
            repository.ensureUserProfile()
            _isAdmin.value = repository.checkAdminAccess(currentUserId)
        }
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun savePlace(place: PlaceItem, listName: String = "Favourites", notes: String? = null) {
        viewModelScope.launch {
            val res = repository.savePlace(place, listName, notes)
            _actionMessage.value = res.fold(
                onSuccess = { "Saved ${place.name} to $listName" },
                onFailure = { it.localizedMessage ?: "Failed to save place" },
            )
        }
    }

    fun deleteSavedPlace(placeId: String) {
        viewModelScope.launch {
            val res = repository.deleteSavedPlace(placeId)
            res.onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to remove saved place" }
        }
    }

    fun recordHistoryIfEnabled(place: PlaceItem, actionType: String, enabled: Boolean) {
        if (!enabled) return
        viewModelScope.launch {
            repository.recordHistory(place, actionType)
        }
    }

    fun deleteHistoryEntry(entryId: String) {
        viewModelScope.launch {
            repository.deleteHistoryEntry(entryId)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            val res = repository.clearAllHistory()
            _actionMessage.value = res.fold(
                onSuccess = { "Location history cleared." },
                onFailure = { it.localizedMessage ?: "Failed to clear history" },
            )
        }
    }

    fun updateProfile(
        fullName: String? = null,
        homeProvince: String? = null,
        voiceLanguage: String? = null,
        units: String? = null,
        preferredMapType: String? = null,
        historyRecordingEnabled: Boolean? = null,
    ) {
        viewModelScope.launch {
            val res = repository.updateUserProfilePreferences(
                fullName, homeProvince, voiceLanguage, units, preferredMapType, historyRecordingEnabled
            )
            _actionMessage.value = res.fold(
                onSuccess = { "Profile & preferences synced to cloud." },
                onFailure = { it.localizedMessage ?: "Failed to update profile" },
            )
        }
    }

    fun submitContribution(
        authorName: String,
        submissionType: String,
        title: String,
        description: String,
        category: String,
        province: String,
        latitude: Double,
        longitude: Double,
    ) {
        viewModelScope.launch {
            val res = repository.submitContribution(
                authorName, submissionType, title, description, category, province, latitude, longitude
            )
            _actionMessage.value = res.fold(
                onSuccess = { status ->
                    if (status == "auto_approved") {
                        "Verified & auto-approved by TA MAPS validation!"
                    } else {
                        "Submitted to moderation queue for review."
                    }
                },
                onFailure = { it.localizedMessage ?: "Contribution failed" },
            )
        }
    }

    fun submitRoadReport(
        title: String,
        roadName: String,
        city: String,
        province: String,
        severity: String,
        description: String,
        latitude: Double,
        longitude: Double,
    ) {
        viewModelScope.launch {
            val res = repository.submitRoadReport(title, roadName, city, province, severity, description, latitude, longitude)
            _actionMessage.value = res.fold(
                onSuccess = { "Road report published to TA MAPS community feed." },
                onFailure = { it.localizedMessage ?: "Failed to publish road report" },
            )
        }
    }

    fun submitSupportReport(subject: String, category: String, description: String, screenName: String) {
        viewModelScope.launch {
            val res = repository.submitSupportReport(subject, category, description, screenName)
            _actionMessage.value = res.fold(
                onSuccess = { "Report submitted to Taha Ali Brothers support." },
                onFailure = { it.localizedMessage ?: "Failed to submit report" },
            )
        }
    }

    fun deleteAccountData(onComplete: () -> Unit) {
        viewModelScope.launch {
            val res = repository.deleteAccountData()
            res.onSuccess { onComplete() }
            res.onFailure { _actionMessage.value = it.localizedMessage ?: "Account deletion failed" }
        }
    }

    // --- Admin Actions ---

    fun adminModerateSubmission(submissionId: String, status: String, note: String) {
        viewModelScope.launch {
            val res = repository.adminModerateSubmission(submissionId, status, note)
            _actionMessage.value = res.fold(
                onSuccess = { "Submission marked $status" },
                onFailure = { it.localizedMessage ?: "Moderation denied" },
            )
        }
    }

    fun adminUpdateUserStatus(targetUid: String, newStatus: String, newRole: String) {
        viewModelScope.launch {
            val res = repository.adminUpdateUserStatus(targetUid, newStatus, newRole)
            _actionMessage.value = res.fold(
                onSuccess = { "Updated account $targetUid ($newStatus)" },
                onFailure = { it.localizedMessage ?: "User update denied" },
            )
        }
    }

    fun adminResolveSupportReport(reportId: String, status: String, reply: String) {
        viewModelScope.launch {
            val res = repository.adminResolveSupportReport(reportId, status, reply)
            _actionMessage.value = res.fold(
                onSuccess = { "Support ticket updated ($status)" },
                onFailure = { it.localizedMessage ?: "Report update denied" },
            )
        }
    }

    fun adminToggleRoadReport(reportId: String, active: Boolean) {
        viewModelScope.launch {
            val res = repository.adminToggleRoadReport(reportId, active)
            _actionMessage.value = res.fold(
                onSuccess = { if (active) "Road incident activated" else "Road incident cleared" },
                onFailure = { it.localizedMessage ?: "Action denied" },
            )
        }
    }

    fun adminCreateConfig(configType: String, title: String, subtitle: String, value: String) {
        viewModelScope.launch {
            val res = repository.adminCreateConfigItem(configType, title, subtitle, value)
            _actionMessage.value = res.fold(
                onSuccess = { "Published $configType: $title" },
                onFailure = { it.localizedMessage ?: "Configuration denied" },
            )
        }
    }

    fun adminToggleConfig(configId: String, enabled: Boolean) {
        viewModelScope.launch {
            val res = repository.adminToggleConfigItem(configId, enabled)
            _actionMessage.value = res.fold(
                onSuccess = { "Configuration updated" },
                onFailure = { it.localizedMessage ?: "Configuration update denied" },
            )
        }
    }
}
