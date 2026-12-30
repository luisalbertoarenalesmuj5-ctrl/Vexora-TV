package com.example.data.remote

import com.example.data.AdminBootstrapConfig
import com.example.model.CloudAdminCatalogItem
import com.example.model.CloudAdminRole
import com.example.model.CloudAnnouncement
import com.example.model.CloudBannerPromo
import com.example.model.CloudFavorite
import com.example.model.CloudPlaylist
import com.example.model.CloudUserPermission
import com.example.model.CloudUserPreferences
import com.example.model.CloudUserProfile
import com.example.model.CloudWatchHistory
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

class FirebaseSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth? = runCatching { Firebase.auth }.getOrNull()
) {
    private fun currentAuth(): FirebaseAuth? =
        auth ?: runCatching { Firebase.auth }.getOrNull()

    private fun requireUserId(): String {
        return currentAuth()?.currentUser?.uid
            ?: throw IllegalStateException("El usuario debe iniciar sesión con Google antes de acceder a Firestore.")
    }

    private suspend fun getServerFirst(docRef: DocumentReference): DocumentSnapshot {
        return try {
            docRef.get(Source.SERVER).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
                e.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED
            ) {
                docRef.get().await()
            } else {
                throw e
            }
        }
    }

    private fun isPermissionDenied(error: Throwable): Boolean {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        return fsError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
    }

    fun sanitizeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(120)
        return cleaned.ifBlank { "item_default" }
    }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val docPath = "users/${user.uid}"
        suspend fun writeOnce(): Unit {
            val uid = requireUserId()
            check(uid == user.uid) { "El usuario autenticado cambió; operación cancelada." }
            val docRef = db.collection("users").document(uid)
            val snapshot = getServerFirst(docRef)
            val email = user.email?.trim()?.take(200)?.takeIf { it.length >= 3 } ?: "usuario@vexora.tv"
            val displayName = user.displayName?.trim()?.take(100)?.takeIf { it.isNotBlank() }
                ?: email.substringBefore('@').take(100).ifBlank { "Usuario Vexora" }
            val photoUrl = user.photoUrl?.toString()?.take(500)?.takeIf { it.isNotBlank() }

            if (snapshot.exists()) {
                val updates = mutableMapOf<String, Any?>(
                    "email" to email,
                    "displayName" to displayName,
                    "photoUrl" to photoUrl,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (snapshot.getString("userId").isNullOrBlank()) {
                    updates["userId"] = uid
                }
                if (snapshot.getTimestamp("createdAt") == null) {
                    updates["createdAt"] = FieldValue.serverTimestamp()
                }
                @Suppress("UNCHECKED_CAST")
                val cleanUpdates = updates.filterValues { it != null } as Map<String, Any>
                docRef.update(cleanUpdates).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "email" to email,
                    "displayName" to displayName,
                    "photoUrl" to photoUrl,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                @Suppress("UNCHECKED_CAST")
                val cleanPayload = payload.filterValues { it != null } as Map<String, Any>
                docRef.set(cleanPayload).await()
            }
        }
        return try {
            try {
                writeOnce()
            } catch (e: CancellationException) {
                throw e
            } catch (firstError: Exception) {
                if (!isPermissionDenied(firstError)) throw firstError
                // Force ID token refresh once on transient stale-token or freshly-verified Google session
                runCatching { user.getIdToken(true).await() }
                writeOnce()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<CloudUserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "El usuario autenticado cambió." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        CloudUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeFavorites(userId: String): Flow<List<CloudFavorite>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "El usuario autenticado cambió." }
        val path = "users/$uid/favorites"
        emitAll(
            db.collection("users").document(uid).collection("favorites")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudFavorite::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun setFavorite(
        userId: String,
        itemId: String,
        itemType: String,
        title: String,
        subtitle: String,
        add: Boolean
    ): Result<Unit> {
        val docId = sanitizeDocId(itemId)
        val docPath = "users/$userId/favorites/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "El usuario autenticado cambió." }
            val docRef = db.collection("users").document(uid)
                .collection("favorites").document(docId)
            if (!add) {
                docRef.delete().await()
            } else {
                val safeType = if (itemType == "SERIES") "SERIES" else "CHANNEL"
                val safeTitle = title.trim().take(150).ifBlank { "Elemento Vexora" }
                val safeSubtitle = subtitle.trim().take(250)
                val existing = docRef.get().await()
                if (existing.exists()) {
                    docRef.update(
                        mapOf(
                            "title" to safeTitle,
                            "subtitle" to safeSubtitle,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.set(
                        mapOf(
                            "userId" to uid,
                            "itemType" to safeType,
                            "title" to safeTitle,
                            "subtitle" to safeSubtitle,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (add) OperationType.WRITE else OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeWatchHistory(userId: String): Flow<List<CloudWatchHistory>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "El usuario autenticado cambió." }
        val path = "users/$uid/history"
        emitAll(
            db.collection("users").document(uid).collection("history")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudWatchHistory::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun upsertWatchHistory(
        userId: String,
        itemId: String,
        itemType: String,
        seriesId: String?,
        title: String,
        subtitle: String,
        streamUrl: String,
        positionMs: Long,
        durationMs: Long
    ): Result<Unit> {
        val docId = sanitizeDocId(itemId)
        val docPath = "users/$userId/history/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "El usuario autenticado cambió." }
            val docRef = db.collection("users").document(uid)
                .collection("history").document(docId)

            val safeType = if (itemType == "EPISODE") "EPISODE" else "CHANNEL"
            val safeTitle = title.trim().take(200).ifBlank { "Reproducción" }
            val safeSubtitle = subtitle.trim().take(250)
            val safeUrl = streamUrl.trim().take(1000).ifBlank { "https://vexora.tv" }
            val safePos = positionMs.coerceAtLeast(0L)
            val safeDur = durationMs.coerceAtLeast(0L)

            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to safeTitle,
                        "subtitle" to safeSubtitle,
                        "streamUrl" to safeUrl,
                        "positionMs" to safePos,
                        "durationMs" to safeDur,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "itemType" to safeType,
                    "seriesId" to seriesId?.take(128)?.let { sanitizeDocId(it) },
                    "title" to safeTitle,
                    "subtitle" to safeSubtitle,
                    "streamUrl" to safeUrl,
                    "positionMs" to safePos,
                    "durationMs" to safeDur,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearHistory(userId: String): Result<Unit> {
        val path = "users/$userId/history"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "El usuario autenticado cambió." }
            val snapshot = db.collection("users").document(uid)
                .collection("history").get().await()
            if (!snapshot.isEmpty) {
                val batch = db.batch()
                snapshot.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observePlaylists(userId: String): Flow<List<CloudPlaylist>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "El usuario autenticado cambió." }
        val path = "users/$uid/playlists"
        emitAll(
            db.collection("users").document(uid).collection("playlists")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudPlaylist::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun upsertPlaylist(
        userId: String,
        playlistId: String,
        name: String,
        sourceUrl: String,
        channelCount: Int
    ): Result<Unit> {
        val docId = sanitizeDocId(playlistId)
        val docPath = "users/$userId/playlists/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "El usuario autenticado cambió." }
            val docRef = db.collection("users").document(uid)
                .collection("playlists").document(docId)
            val safeName = name.trim().take(120).ifBlank { "Lista IPTV" }
            val safeUrl = sourceUrl.trim().take(1000)
            val safeCount = channelCount.coerceIn(0, 5000).toLong()

            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "name" to safeName,
                        "sourceUrl" to safeUrl,
                        "channelCount" to safeCount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to safeName,
                        "sourceUrl" to safeUrl,
                        "channelCount" to safeCount,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePlaylist(userId: String, playlistId: String): Result<Unit> {
        val docId = sanitizeDocId(playlistId)
        val docPath = "users/$userId/playlists/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "El usuario autenticado cambió." }
            db.collection("users").document(uid)
                .collection("playlists").document(docId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveUserPreferences(
        userId: String,
        avatarPresetId: String,
        customAvatarUri: String?,
        preferredLanguageCode: String,
        notificationsUpdates: Boolean,
        notificationsNewReleases: Boolean,
        notificationsSports: Boolean,
        parentalControlEnabled: Boolean,
        parentalPinHash: String
    ): Result<Unit> {
        val docPath = "users/$userId/preferences/profile_prefs"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "El usuario autenticado cambió." }
            val docRef = db.collection("users").document(uid)
                .collection("preferences").document("profile_prefs")
            val safePreset = avatarPresetId.trim().take(40).ifBlank { "crown" }
            val safeCustomUri = customAvatarUri?.trim()?.take(500)?.ifBlank { null }
            val safeLang = preferredLanguageCode.trim().take(12).ifBlank { "es" }
            val safePin = parentalPinHash.trim().take(128)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any?>(
                    "avatarPresetId" to safePreset,
                    "preferredLanguageCode" to safeLang,
                    "notificationsUpdates" to notificationsUpdates,
                    "notificationsNewReleases" to notificationsNewReleases,
                    "notificationsSports" to notificationsSports,
                    "parentalControlEnabled" to parentalControlEnabled,
                    "parentalPinHash" to safePin,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeCustomUri != null) {
                    updates["customAvatarUri"] = safeCustomUri
                }
                docRef.update(updates.filterValues { it != null } as Map<String, Any>).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "avatarPresetId" to safePreset,
                    "customAvatarUri" to safeCustomUri,
                    "preferredLanguageCode" to safeLang,
                    "notificationsUpdates" to notificationsUpdates,
                    "notificationsNewReleases" to notificationsNewReleases,
                    "notificationsSports" to notificationsSports,
                    "parentalControlEnabled" to parentalControlEnabled,
                    "parentalPinHash" to safePin,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserPreferences(userId: String): Flow<CloudUserPreferences?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "El usuario autenticado cambió." }
        val path = "users/$uid/preferences/profile_prefs"
        emitAll(
            db.collection("users").document(uid)
                .collection("preferences").document("profile_prefs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        CloudUserPreferences::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun isBootstrapAdminEmail(user: FirebaseUser?): Boolean {
        if (user == null) return false
        return user.isEmailVerified &&
            AdminBootstrapConfig.isOfficialStudioAdminEmail(user.email)
    }

    fun observeIsAdmin(userId: String, currentUser: FirebaseUser?): Flow<Boolean> = flow {
        val uid = requireUserId()
        check(uid == userId) { "El usuario autenticado cambió." }
        val isOfficialAdmin = isBootstrapAdminEmail(currentUser)
        emit(isOfficialAdmin)
    }

    suspend fun ensureBootstrapAdminRecord(user: FirebaseUser): Result<Unit> {
        if (!isBootstrapAdminEmail(user)) return Result.success(Unit)
        val docPath = "admins/${user.uid}"
        suspend fun writeOnce() {
            val uid = requireUserId()
            check(uid == user.uid)
            val docRef = db.collection("admins").document(uid)
            val normalizedEmail = user.email?.trim()?.lowercase(Locale.ROOT).orEmpty()
            val snapshot = getServerFirst(docRef)
            if (!snapshot.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "email" to normalizedEmail,
                        "role" to "ADMIN",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else if (snapshot.getString("role") != "ADMIN" ||
                snapshot.getString("email")?.lowercase(Locale.ROOT) != normalizedEmail
            ) {
                val updates = mutableMapOf<String, Any>(
                    "email" to normalizedEmail,
                    "role" to "ADMIN",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (snapshot.getString("userId").isNullOrBlank()) {
                    updates["userId"] = uid
                }
                if (snapshot.getTimestamp("createdAt") == null) {
                    updates["createdAt"] = FieldValue.serverTimestamp()
                }
                docRef.update(updates).await()
            }
        }
        return try {
            try {
                writeOnce()
            } catch (e: CancellationException) {
                throw e
            } catch (firstError: Exception) {
                if (!isPermissionDenied(firstError)) throw firstError
                runCatching { user.getIdToken(true).await() }
                writeOnce()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeAdminCatalog(): Flow<List<CloudAdminCatalogItem>> = flow {
        val uid = requireUserId()
        val path = "admin_catalog"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudAdminCatalogItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeAdminBanners(): Flow<List<CloudBannerPromo>> = flow {
        val uid = requireUserId()
        val path = "admin_banners"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudBannerPromo::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeAdminAnnouncements(): Flow<List<CloudAnnouncement>> = flow {
        val uid = requireUserId()
        val path = "admin_announcements"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudAnnouncement::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeUserPermissions(): Flow<List<CloudUserPermission>> = flow {
        val uid = requireUserId()
        val path = "user_roles"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudUserPermission::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun upsertAdminCatalogItem(
        itemId: String,
        itemType: String,
        title: String,
        subtitle: String,
        categoryOrGenre: String,
        streamUrl: String,
        imageUrl: String = "",
        year: Long = 2026L,
        ratingLabel: String = "HD",
        seasonNumber: Long = 1L,
        episodeNumber: Long = 1L,
        parentSeriesId: String = "",
        competitionOrCountry: String = "Internacional",
        scheduleLabel: String = "",
        active: Boolean = true
    ): Result<Unit> {
        val docId = sanitizeDocId(itemId)
        val docPath = "admin_catalog/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("admin_catalog").document(docId)
            val safeType = itemType.uppercase().takeIf {
                it in setOf("CHANNEL", "MOVIE", "SERIES", "EPISODE", "CATEGORY", "SPORT")
            } ?: "CHANNEL"
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any?>(
                    "title" to title.trim().take(160).ifBlank { "Elemento Vexora" },
                    "subtitle" to subtitle.trim().take(500),
                    "categoryOrGenre" to categoryOrGenre.trim().take(80).ifBlank { "GENERAL" },
                    "streamUrl" to streamUrl.trim().take(1000),
                    "imageUrl" to imageUrl.trim().take(1000),
                    "year" to year.coerceIn(1900L, 2100L),
                    "ratingLabel" to ratingLabel.trim().take(40).ifBlank { "HD" },
                    "seasonNumber" to seasonNumber.coerceIn(1L, 99L),
                    "episodeNumber" to episodeNumber.coerceIn(1L, 999L),
                    "parentSeriesId" to parentSeriesId.trim().take(128),
                    "competitionOrCountry" to competitionOrCountry.trim().take(120).ifBlank { "Internacional" },
                    "scheduleLabel" to scheduleLabel.trim().take(160),
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "createdBy" to uid,
                    "itemType" to safeType,
                    "title" to title.trim().take(160).ifBlank { "Elemento Vexora" },
                    "subtitle" to subtitle.trim().take(500),
                    "categoryOrGenre" to categoryOrGenre.trim().take(80).ifBlank { "GENERAL" },
                    "streamUrl" to streamUrl.trim().take(1000),
                    "imageUrl" to imageUrl.trim().take(1000),
                    "year" to year.coerceIn(1900L, 2100L),
                    "ratingLabel" to ratingLabel.trim().take(40).ifBlank { "HD" },
                    "seasonNumber" to seasonNumber.coerceIn(1L, 99L),
                    "episodeNumber" to episodeNumber.coerceIn(1L, 999L),
                    "parentSeriesId" to parentSeriesId.trim().take(128),
                    "competitionOrCountry" to competitionOrCountry.trim().take(120).ifBlank { "Internacional" },
                    "scheduleLabel" to scheduleLabel.trim().take(160),
                    "active" to active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminCatalogItem(itemId: String): Result<Unit> {
        val docId = sanitizeDocId(itemId)
        val docPath = "admin_catalog/$docId"
        return try {
            requireUserId()
            db.collection("admin_catalog").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertAdminBanner(
        bannerId: String,
        title: String,
        subtitle: String,
        badgeText: String,
        ctaLabel: String,
        targetType: String,
        targetId: String = "",
        imageUrl: String = "",
        priority: Long = 1L
    ): Result<Unit> {
        val docId = sanitizeDocId(bannerId)
        val docPath = "admin_banners/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("admin_banners").document(docId)
            val safeTargetType = targetType.uppercase().takeIf {
                it in setOf("SERIES", "CHANNEL", "SPORTS", "MOVIES")
            } ?: "SERIES"
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to title.trim().take(160).ifBlank { "Vexora TV" },
                        "subtitle" to subtitle.trim().take(300),
                        "badgeText" to badgeText.trim().take(50).ifBlank { "VIP" },
                        "ctaLabel" to ctaLabel.trim().take(40).ifBlank { "Ver Ahora" },
                        "targetType" to safeTargetType,
                        "targetId" to targetId.trim().take(128),
                        "imageUrl" to imageUrl.trim().take(1000),
                        "priority" to priority.coerceIn(0L, 1000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "createdBy" to uid,
                        "title" to title.trim().take(160).ifBlank { "Vexora TV" },
                        "subtitle" to subtitle.trim().take(300),
                        "badgeText" to badgeText.trim().take(50).ifBlank { "VIP" },
                        "ctaLabel" to ctaLabel.trim().take(40).ifBlank { "Ver Ahora" },
                        "targetType" to safeTargetType,
                        "targetId" to targetId.trim().take(128),
                        "imageUrl" to imageUrl.trim().take(1000),
                        "priority" to priority.coerceIn(0L, 1000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminBanner(bannerId: String): Result<Unit> {
        val docId = sanitizeDocId(bannerId)
        val docPath = "admin_banners/$docId"
        return try {
            requireUserId()
            db.collection("admin_banners").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertAdminAnnouncement(
        announcementId: String,
        title: String,
        body: String,
        category: String,
        pinned: Boolean
    ): Result<Unit> {
        val docId = sanitizeDocId(announcementId)
        val docPath = "admin_announcements/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("admin_announcements").document(docId)
            val safeCategory = category.uppercase().takeIf {
                it in setOf("NOVEDAD", "DEPORTES", "SISTEMA")
            } ?: "NOVEDAD"
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to title.trim().take(160).ifBlank { "Aviso Vexora TV" },
                        "body" to body.trim().take(600).ifBlank { "Actualización disponible." },
                        "category" to safeCategory,
                        "pinned" to pinned,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "createdBy" to uid,
                        "title" to title.trim().take(160).ifBlank { "Aviso Vexora TV" },
                        "body" to body.trim().take(600).ifBlank { "Actualización disponible." },
                        "category" to safeCategory,
                        "pinned" to pinned,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminAnnouncement(announcementId: String): Result<Unit> {
        val docId = sanitizeDocId(announcementId)
        val docPath = "admin_announcements/$docId"
        return try {
            requireUserId()
            db.collection("admin_announcements").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertUserPermission(
        targetUserId: String,
        email: String,
        displayName: String,
        role: String,
        canManageCatalog: Boolean,
        canManageSports: Boolean,
        suspended: Boolean
    ): Result<Unit> {
        val docId = sanitizeDocId(targetUserId)
        val docPath = "user_roles/$docId"
        return try {
            requireUserId()
            val docRef = db.collection("user_roles").document(docId)
            val safeRole = role.uppercase().takeIf { it in setOf("USER", "MODERATOR", "ADMIN") } ?: "USER"
            val safeEmail = email.trim().take(200).ifBlank { "usuario@vexora.tv" }
            val safeName = displayName.trim().take(100).ifBlank { safeEmail.substringBefore('@') }
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "email" to safeEmail,
                        "displayName" to safeName,
                        "role" to safeRole,
                        "canManageCatalog" to canManageCatalog,
                        "canManageSports" to canManageSports,
                        "suspended" to suspended,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to docId,
                        "email" to safeEmail,
                        "displayName" to safeName,
                        "role" to safeRole,
                        "canManageCatalog" to canManageCatalog,
                        "canManageSports" to canManageSports,
                        "suspended" to suspended,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            if (safeRole == "ADMIN") {
                val adminRef = db.collection("admins").document(docId)
                if (!adminRef.get().await().exists()) {
                    adminRef.set(
                        mapOf(
                            "userId" to docId,
                            "email" to safeEmail,
                            "role" to "ADMIN",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteUserPermission(targetUserId: String): Result<Unit> {
        val docId = sanitizeDocId(targetUserId)
        val docPath = "user_roles/$docId"
        return try {
            requireUserId()
            db.collection("user_roles").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun unwrapAndLog(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && currentAuth()?.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
