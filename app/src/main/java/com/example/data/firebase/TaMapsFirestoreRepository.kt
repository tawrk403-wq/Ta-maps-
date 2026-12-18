package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.AdminAuditLog
import com.example.data.model.AppConfigItem
import com.example.data.model.CommunitySubmission
import com.example.data.model.LocationHistoryEntry
import com.example.data.model.PlaceItem
import com.example.data.model.RoadReport
import com.example.data.model.SavedPlace
import com.example.data.model.SupportReport
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val BOOTSTRAPPED_ADMIN_EMAIL = "tawrk403@gmail.com"

class TaMapsFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.wrapFirestoreErrors(
        uid: String,
        operation: OperationType,
        path: String,
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operation, path)
        }
        throw error
    }

    // --- User Profile ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    suspend fun ensureUserProfile(
        fullNameOverride: String? = null,
        homeProvince: String = "Punjab",
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = (fullNameOverride?.takeIf { it.trim().length >= 2 }
                    ?: user.displayName?.takeIf { it.trim().length >= 2 }
                    ?: "TA Explorer").trim().take(80)
                val safeEmail = (user.email ?: "$uid@tamaps.pk").take(120)
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "fullName" to safeName,
                    "email" to safeEmail,
                    "homeProvince" to homeProvince.ifBlank { "Punjab" }.take(60),
                    "role" to "user",
                    "accountStatus" to "active",
                    "voiceLanguage" to "en",
                    "units" to "metric",
                    "preferredMapType" to "standard",
                    "historyRecordingEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                user.photoUrl?.toString()?.take(500)?.let { payload["photoUrl"] = it }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfilePreferences(
        fullName: String? = null,
        homeProvince: String? = null,
        voiceLanguage: String? = null,
        units: String? = null,
        preferredMapType: String? = null,
        historyRecordingEnabled: Boolean? = null,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            fullName?.trim()?.takeIf { it.length in 2..80 }?.let { updates["fullName"] = it }
            homeProvince?.trim()?.takeIf { it.length in 2..60 }?.let { updates["homeProvince"] = it }
            voiceLanguage?.takeIf { it in listOf("en", "ur") }?.let { updates["voiceLanguage"] = it }
            units?.takeIf { it in listOf("metric", "imperial") }?.let { updates["units"] = it }
            preferredMapType?.takeIf { it in listOf("standard", "satellite", "terrain", "3d") }?.let {
                updates["preferredMapType"] = it
            }
            historyRecordingEnabled?.let { updates["historyRecordingEnabled"] = it }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAccountData(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val savedSnap = db.collection("users").document(uid).collection("saved_places").get().await()
            for (doc in savedSnap.documents) {
                doc.reference.delete().await()
            }
            val histSnap = db.collection("users").document(uid).collection("location_history").get().await()
            for (doc in histSnap.documents) {
                doc.reference.delete().await()
            }
            db.collection("users").document(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid")
            Result.failure(e)
        }
    }

    // --- Saved Places ---

    fun observeSavedPlaces(userId: String): Flow<List<SavedPlace>> = flow {
        val path = "users/$userId/saved_places"
        emitAll(
            db.collection("users").document(userId).collection("saved_places")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(SavedPlace::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun savePlace(place: PlaceItem, listName: String = "Favourites", notes: String? = null): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid).collection("saved_places").document()
        return try {
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "name" to place.name.trim().ifEmpty { "Marked Location" }.take(120),
                "address" to place.address.trim().take(240),
                "category" to place.category.trim().ifEmpty { "Landmark" }.take(50),
                "listName" to listName.trim().ifEmpty { "Favourites" }.take(60),
                "province" to place.province.trim().ifEmpty { "Pakistan" }.take(60),
                "latitude" to place.latitude.coerceIn(-90.0, 90.0),
                "longitude" to place.longitude.coerceIn(-180.0, 180.0),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            notes?.trim()?.takeIf { it.isNotEmpty() }?.take(400)?.let { payload["notes"] = it }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedPlace(placeId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/saved_places/$placeId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Location History ---

    fun observeLocationHistory(userId: String): Flow<List<LocationHistoryEntry>> = flow {
        val path = "users/$userId/location_history"
        emitAll(
            db.collection("users").document(userId).collection("location_history")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap -> snap.toObjects(LocationHistoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun recordHistory(place: PlaceItem, actionType: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeAction = if (actionType in listOf("visited", "searched", "navigated")) actionType else "searched"
        val docRef = db.collection("users").document(uid).collection("location_history").document()
        return try {
            val payload = mapOf(
                "userId" to uid,
                "placeName" to place.name.trim().ifEmpty { "Location" }.take(120),
                "address" to place.address.trim().take(240),
                "category" to place.category.trim().ifEmpty { "Place" }.take(50),
                "actionType" to safeAction,
                "latitude" to place.latitude.coerceIn(-90.0, 90.0),
                "longitude" to place.longitude.coerceIn(-180.0, 180.0),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteHistoryEntry(entryId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/location_history/$entryId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearAllHistory(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/location_history"
        return try {
            val snap = db.collection("users").document(uid).collection("location_history").get().await()
            for (doc in snap.documents) {
                doc.reference.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Community Submissions ---

    fun observeUserSubmissions(userId: String): Flow<List<CommunitySubmission>> = flow {
        val path = "community_submissions"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap -> snap.toObjects(CommunitySubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun submitContribution(
        authorName: String,
        submissionType: String,
        title: String,
        description: String,
        category: String,
        province: String,
        latitude: Double,
        longitude: Double,
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("community_submissions").document()
        return try {
            val cleanTitle = title.trim()
            val cleanDesc = description.trim()
            require(cleanTitle.length >= 2) { "Title must be at least 2 characters." }
            require(cleanDesc.length >= 4) { "Description must be at least 4 characters." }

            // Automated validation for safe, low-risk additions vs moderation for road/sensitive changes
            val inPakistanBounds = latitude in 23.5..37.5 && longitude in 60.5..78.0
            val isLowRisk = inPakistanBounds &&
                submissionType in listOf("missing_place", "place_details") &&
                cleanTitle.length in 3..80 &&
                cleanDesc.length >= 10
            val risk = when {
                submissionType == "road_closure" || !inPakistanBounds -> "high"
                isLowRisk -> "low"
                else -> "medium"
            }
            val initialStatus = if (isLowRisk) "auto_approved" else "pending"

            val payload = mapOf(
                "userId" to uid,
                "authorName" to authorName.trim().ifEmpty { "Explorer" }.take(80),
                "submissionType" to submissionType,
                "title" to cleanTitle.take(120),
                "description" to cleanDesc.take(600),
                "category" to category.ifBlank { "Landmark" }.take(50),
                "province" to province.ifBlank { "Punjab" }.take(60),
                "latitude" to latitude.coerceIn(-90.0, 90.0),
                "longitude" to longitude.coerceIn(-180.0, 180.0),
                "status" to initialStatus,
                "validationRisk" to risk,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(initialStatus)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Road & Traffic Reports ---

    fun observeRoadReports(userId: String): Flow<List<RoadReport>> = flow {
        val path = "road_reports"
        emitAll(
            db.collection(path)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap -> snap.toObjects(RoadReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun submitRoadReport(
        title: String,
        roadName: String,
        city: String,
        province: String,
        severity: String,
        description: String,
        latitude: Double,
        longitude: Double,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("road_reports").document()
        return try {
            val payload = mapOf(
                "userId" to uid,
                "title" to title.trim().take(120),
                "roadName" to roadName.trim().take(120),
                "city" to city.trim().take(80),
                "province" to province.trim().take(60),
                "severity" to severity.takeIf { it in listOf("smooth", "moderate", "heavy", "closure") }.orEmpty().ifEmpty { "moderate" },
                "description" to description.trim().take(400),
                "latitude" to latitude.coerceIn(-90.0, 90.0),
                "longitude" to longitude.coerceIn(-180.0, 180.0),
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Support & Problem Reports ---

    fun observeUserSupportReports(userId: String): Flow<List<SupportReport>> = flow {
        val path = "support_reports"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap -> snap.toObjects(SupportReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun submitSupportReport(
        subject: String,
        category: String,
        description: String,
        screenName: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("support_reports").document()
        return try {
            val payload = mapOf(
                "userId" to uid,
                "subject" to subject.trim().take(120),
                "category" to category.trim().ifEmpty { "Bug" }.take(60),
                "description" to description.trim().take(1000),
                "screenName" to screenName.trim().ifEmpty { "General" }.take(60),
                "status" to "open",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- App Config (Announcements, Categories, Providers, Package Meta) ---

    fun observeAppConfig(userId: String): Flow<List<AppConfigItem>> = flow {
        val path = "app_config"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(AppConfigItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    // --- Admin Role Check & Operations (Strictly Server-Enforced by firestore.rules) ---

    suspend fun checkAdminAccess(userId: String): Boolean {
        val user = auth.currentUser ?: return false
        if (user.uid != userId) return false
        if (user.isEmailVerified && user.email == BOOTSTRAPPED_ADMIN_EMAIL) return true
        return try {
            val doc = db.collection("admins").document(userId).get().await()
            doc.exists()
        } catch (_: Exception) {
            false
        }
    }

    fun observeAllUsersAdmin(adminUid: String): Flow<List<UserProfile>> = flow {
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap -> snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreErrors(adminUid, OperationType.LIST, "users")
        )
    }

    fun observeAllSubmissionsAdmin(adminUid: String): Flow<List<CommunitySubmission>> = flow {
        emitAll(
            db.collection("community_submissions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(CommunitySubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreErrors(adminUid, OperationType.LIST, "community_submissions")
        )
    }

    fun observeAllSupportReportsAdmin(adminUid: String): Flow<List<SupportReport>> = flow {
        emitAll(
            db.collection("support_reports")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(SupportReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreErrors(adminUid, OperationType.LIST, "support_reports")
        )
    }

    fun observeAuditLogsAdmin(adminUid: String): Flow<List<AdminAuditLog>> = flow {
        emitAll(
            db.collection("admin_audit_logs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { snap -> snap.toObjects(AdminAuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreErrors(adminUid, OperationType.LIST, "admin_audit_logs")
        )
    }

    private suspend fun writeAuditLog(action: String, targetPath: String, summary: String) {
        val user = auth.currentUser ?: return
        val logRef = db.collection("admin_audit_logs").document()
        try {
            logRef.set(
                mapOf(
                    "adminId" to user.uid,
                    "adminEmail" to (user.email ?: "admin@tamaps.pk").take(120),
                    "action" to action.take(80),
                    "targetPath" to targetPath.take(200),
                    "summary" to summary.take(400),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, logRef.path)
        }
    }

    suspend fun adminModerateSubmission(
        submissionId: String,
        newStatus: String,
        moderatorNote: String,
    ): Result<Unit> {
        val path = "community_submissions/$submissionId"
        return try {
            requireUserId()
            val payload = mutableMapOf<String, Any>(
                "status" to newStatus,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (moderatorNote.isNotBlank()) {
                payload["moderatorNote"] = moderatorNote.trim().take(300)
            }
            db.document(path).update(payload).await()
            writeAuditLog("MODERATE_SUBMISSION", path, "Set status=$newStatus ($moderatorNote)")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateUserStatus(targetUserId: String, newStatus: String, newRole: String): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "accountStatus" to newStatus,
                    "role" to newRole,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAuditLog("UPDATE_USER_STATUS", path, "Updated status=$newStatus, role=$newRole")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminResolveSupportReport(reportId: String, status: String, reply: String): Result<Unit> {
        val path = "support_reports/$reportId"
        return try {
            requireUserId()
            val payload = mutableMapOf<String, Any>(
                "status" to status,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (reply.isNotBlank()) payload["adminReply"] = reply.trim().take(600)
            db.document(path).update(payload).await()
            writeAuditLog("RESOLVE_SUPPORT_REPORT", path, "Set status=$status")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminToggleRoadReport(reportId: String, active: Boolean): Result<Unit> {
        val path = "road_reports/$reportId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            writeAuditLog("TOGGLE_ROAD_REPORT", path, "Set active=$active")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminCreateConfigItem(
        configType: String,
        title: String,
        subtitle: String,
        value: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("app_config").document()
        return try {
            docRef.set(
                mapOf(
                    "configType" to configType,
                    "title" to title.trim().take(120),
                    "subtitle" to subtitle.trim().take(240),
                    "value" to value.trim().take(400),
                    "enabled" to true,
                    "updatedBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAuditLog("CREATE_APP_CONFIG", docRef.path, "Created $configType: $title")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminToggleConfigItem(configId: String, enabled: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "app_config/$configId"
        return try {
            db.document(path).update(
                mapOf(
                    "enabled" to enabled,
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAuditLog("TOGGLE_APP_CONFIG", path, "Set enabled=$enabled")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
