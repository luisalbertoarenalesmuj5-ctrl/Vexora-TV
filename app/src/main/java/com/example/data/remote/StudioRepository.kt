package com.example.data.remote

import com.example.data.AdminBootstrapConfig
import com.example.studio.CloudAppRelease
import com.example.studio.CloudStudioAiRepair
import com.example.studio.CloudStudioAuditLog
import com.example.studio.CloudStudioBackup
import com.example.studio.CloudStudioConfig
import com.example.studio.DiagnosticCategory
import com.example.studio.DiagnosticSeverity
import com.example.studio.StudioDiagnosticsLog
import com.example.studio.StudioValidators
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class StudioRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth? = runCatching { Firebase.auth }.getOrNull()
) {
    private fun currentAuth(): FirebaseAuth? =
        auth ?: runCatching { Firebase.auth }.getOrNull()

    private fun requireAdminIdentity(): Pair<String, String> {
        val user = currentAuth()?.currentUser
            ?: throw IllegalStateException("Inicia sesión con una cuenta oficial de administrador.")
        val email = user.email?.trim()?.lowercase(java.util.Locale.ROOT).orEmpty()
        if (!user.isEmailVerified || !AdminBootstrapConfig.isOfficialStudioAdminEmail(email)) {
            throw SecurityException("Acceso denegado: cuenta no autorizada para VEXORA TV STUDIO.")
        }
        return user.uid to email
    }

    private fun requireSignedInUid(): String {
        return currentAuth()?.currentUser?.uid
            ?: throw IllegalStateException("Se requiere iniciar sesión para consultar el servidor.")
    }

    private fun sanitizeId(raw: String): String {
        return raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank {
            "id_${UUID.randomUUID().toString().take(8)}"
        }
    }

    // --- Public to signed-in users (live theme & Update Server) ---

    fun observeStudioConfig(): Flow<CloudStudioConfig?> = flow {
        requireSignedInUid()
        emitAll(
            db.collection("studio_config").document("global_config")
                .snapshots()
                .map { snap ->
                    snap.toObject(
                        CloudStudioConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapError(error, OperationType.GET, "studio_config/global_config")
                    emit(null)
                }
        )
    }

    fun observeAppReleases(): Flow<List<CloudAppRelease>> = flow {
        requireSignedInUid()
        emitAll(
            db.collection("app_releases")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudAppRelease::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<CloudAppRelease> { it.isLatest }
                            .thenByDescending { it.versionCode }
                            .thenByDescending { it.updatedAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    unwrapError(error, OperationType.LIST, "app_releases")
                    emit(emptyList())
                }
        )
    }

    // --- Admin-only real-time streams ---

    fun observeStudioBackups(): Flow<List<CloudStudioBackup>> = flow {
        requireAdminIdentity()
        emitAll(
            db.collection("studio_backups")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudStudioBackup::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    unwrapError(error, OperationType.LIST, "studio_backups")
                    emit(emptyList())
                }
        )
    }

    fun observeStudioAuditLogs(): Flow<List<CloudStudioAuditLog>> = flow {
        requireAdminIdentity()
        emitAll(
            db.collection("studio_audit_logs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudStudioAuditLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    unwrapError(error, OperationType.LIST, "studio_audit_logs")
                    emit(emptyList())
                }
        )
    }

    fun observeAiRepairs(): Flow<List<CloudStudioAiRepair>> = flow {
        requireAdminIdentity()
        emitAll(
            db.collection("studio_ai_repairs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudStudioAiRepair::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    unwrapError(error, OperationType.LIST, "studio_ai_repairs")
                    emit(emptyList())
                }
        )
    }

    // --- Admin actions with automatic audit trail ---

    suspend fun logAuditEvent(
        actionType: String,
        targetId: String,
        summary: String
    ): Result<Unit> = runCatching {
        val (uid, email) = requireAdminIdentity()
        val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        db.collection("studio_audit_logs").document(logId).set(
            mapOf(
                "actorUid" to uid,
                "actorEmail" to email,
                "actionType" to actionType,
                "targetId" to sanitizeId(targetId),
                "summary" to summary.trim().take(400).ifBlank { actionType },
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }.onFailure { if (it is CancellationException) throw it }

    suspend fun saveStudioConfigWithBackup(
        newConfig: CloudStudioConfig,
        previousConfig: CloudStudioConfig?,
        backupLabel: String = "Respaldo automático antes de editar"
    ): Result<Unit> = try {
        val (uid, email) = requireAdminIdentity()
        val nextRevision = ((previousConfig?.revision ?: newConfig.revision) + 1L).coerceIn(1L, 1_000_000L)

        // Always create a pre-edit backup snapshot before applying editor changes
        if (previousConfig != null) {
            createBackupSnapshotInternal(uid, email, previousConfig, backupLabel)
        }

        val docRef = db.collection("studio_config").document("global_config")
        val existing = docRef.get().await()
        if (existing.exists()) {
            docRef.update(
                mapOf(
                    "updatedByUid" to uid,
                    "updatedByEmail" to email,
                    "themePresetId" to newConfig.themePresetId.take(40),
                    "heroTitle" to newConfig.heroTitle.trim().take(100).ifBlank { "VEXORA TV" },
                    "heroSubtitle" to newConfig.heroSubtitle.trim().take(220),
                    "heroBadgeText" to newConfig.heroBadgeText.trim().take(60).ifBlank { "STREAMING PRO" },
                    "heroCtaLabel" to newConfig.heroCtaLabel.trim().take(40).ifBlank { "Ver Ahora" },
                    "showSportsRail" to newConfig.showSportsRail,
                    "showMoviesRail" to newConfig.showMoviesRail,
                    "showSeriesRail" to newConfig.showSeriesRail,
                    "showLiveTvRail" to newConfig.showLiveTvRail,
                    "maintenanceNoticeEnabled" to newConfig.maintenanceNoticeEnabled,
                    "maintenanceNoticeText" to newConfig.maintenanceNoticeText.trim().take(300),
                    "revision" to nextRevision,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            docRef.set(
                mapOf(
                    "updatedByUid" to uid,
                    "updatedByEmail" to email,
                    "themePresetId" to newConfig.themePresetId.take(40),
                    "heroTitle" to newConfig.heroTitle.trim().take(100).ifBlank { "VEXORA TV" },
                    "heroSubtitle" to newConfig.heroSubtitle.trim().take(220),
                    "heroBadgeText" to newConfig.heroBadgeText.trim().take(60).ifBlank { "STREAMING PRO" },
                    "heroCtaLabel" to newConfig.heroCtaLabel.trim().take(40).ifBlank { "Ver Ahora" },
                    "showSportsRail" to newConfig.showSportsRail,
                    "showMoviesRail" to newConfig.showMoviesRail,
                    "showSeriesRail" to newConfig.showSeriesRail,
                    "showLiveTvRail" to newConfig.showLiveTvRail,
                    "maintenanceNoticeEnabled" to newConfig.maintenanceNoticeEnabled,
                    "maintenanceNoticeText" to newConfig.maintenanceNoticeText.trim().take(300),
                    "revision" to nextRevision,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

        logAuditEvent(
            actionType = "CONFIG_UPDATED",
            targetId = "global_config",
            summary = "Editor aplicado rev #$nextRevision (tema ${newConfig.themePresetId})"
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "studio_config/global_config")
        Result.failure(e)
    }

    suspend fun createManualBackup(
        config: CloudStudioConfig,
        label: String
    ): Result<Unit> = try {
        val (uid, email) = requireAdminIdentity()
        val backupId = createBackupSnapshotInternal(
            uid = uid,
            email = email,
            config = config,
            label = label.trim().take(120).ifBlank { "Copia manual rev #${config.revision}" }
        )
        logAuditEvent("BACKUP_CREATED", backupId, "Respaldo manual creado: $label")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "studio_backups")
        Result.failure(e)
    }

    suspend fun restoreBackup(
        backup: CloudStudioBackup,
        currentConfig: CloudStudioConfig?
    ): Result<Unit> {
        val restored = CloudStudioConfig(
            themePresetId = backup.themePresetId,
            heroTitle = backup.heroTitle,
            heroSubtitle = backup.heroSubtitle,
            heroBadgeText = backup.heroBadgeText,
            heroCtaLabel = backup.heroCtaLabel,
            showSportsRail = backup.showSportsRail,
            showMoviesRail = backup.showMoviesRail,
            showSeriesRail = backup.showSeriesRail,
            showLiveTvRail = backup.showLiveTvRail,
            maintenanceNoticeEnabled = currentConfig?.maintenanceNoticeEnabled ?: false,
            maintenanceNoticeText = currentConfig?.maintenanceNoticeText.orEmpty(),
            revision = currentConfig?.revision ?: backup.revision
        )
        return saveStudioConfigWithBackup(
            newConfig = restored,
            previousConfig = currentConfig,
            backupLabel = "Antes de restaurar: ${backup.label}"
        ).onSuccess {
            logAuditEvent("BACKUP_RESTORED", backup.id, "Restaurada copia: ${backup.label}")
        }
    }

    suspend fun deleteBackup(backupId: String): Result<Unit> = try {
        requireAdminIdentity()
        db.collection("studio_backups").document(sanitizeId(backupId)).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun saveAiRepairProposal(
        issueSummary: String,
        diagnosis: String,
        proposedSolution: String,
        proposedCodePatch: String,
        severity: String
    ): Result<String> = try {
        val (uid, email) = requireAdminIdentity()
        val repairId = "rep_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val safeSeverity = severity.uppercase().takeIf {
            it in setOf("LOW", "MEDIUM", "HIGH", "CRITICAL")
        } ?: "MEDIUM"
        db.collection("studio_ai_repairs").document(repairId).set(
            mapOf(
                "createdByUid" to uid,
                "createdByEmail" to email,
                "issueSummary" to issueSummary.trim().take(300).ifBlank { "Diagnóstico IA" },
                "diagnosis" to diagnosis.trim().take(2000).ifBlank { "Sin detalles" },
                "proposedSolution" to proposedSolution.trim().take(2000).ifBlank { "Revisar propuesta" },
                "proposedCodePatch" to proposedCodePatch.take(6000),
                "severity" to safeSeverity,
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        logAuditEvent("AI_DIAGNOSIS_SAVED", repairId, "Diagnóstico IA guardado: ${issueSummary.take(120)}")
        Result.success(repairId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "studio_ai_repairs")
        Result.failure(e)
    }

    suspend fun updateAiRepairStatus(repairId: String, newStatus: String): Result<Unit> = try {
        val (_, email) = requireAdminIdentity()
        val safeStatus = newStatus.uppercase().takeIf {
            it in setOf("APPROVED", "REJECTED", "APPLIED", "PENDING")
        } ?: "PENDING"
        val docId = sanitizeId(repairId)
        db.collection("studio_ai_repairs").document(docId).update(
            mapOf(
                "status" to safeStatus,
                "reviewedByEmail" to email,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        val action = when (safeStatus) {
            "APPROVED", "APPLIED" -> "AI_REPAIR_APPROVED"
            "REJECTED" -> "AI_REPAIR_REJECTED"
            else -> "AI_DIAGNOSIS_SAVED"
        }
        logAuditEvent(action, docId, "Reparación IA marcada como $safeStatus")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "studio_ai_repairs/$repairId")
        Result.failure(e)
    }

    suspend fun publishRelease(
        versionName: String,
        versionCode: Long,
        releaseName: String,
        changelog: String,
        apkUrl: String,
        sha256Hash: String,
        minSdk: Long,
        targetSdk: Long,
        compatibilityNote: String,
        fileSizeLabel: String
    ): Result<String> = try {
        val (uid, email) = requireAdminIdentity()
        val cleanUrl = apkUrl.trim()
        require(StudioValidators.isValidHttpsApkUrl(cleanUrl)) {
            "La URL del APK debe comenzar con https:// y no contener espacios."
        }
        val cleanSha = sha256Hash.trim().lowercase()
        require(StudioValidators.isValidOptionalSha256(cleanSha)) {
            "La firma SHA-256 debe tener exactamente 64 caracteres hexadecimales (o dejarse vacía)."
        }

        val cleanVersion = versionName.trim().removePrefix("v").removePrefix("V").take(40)
        require(cleanVersion.isNotBlank()) { "Ingresa un número de versión válido (ej. 2.1.0)." }
        require(versionCode in 1L..1_000_000L) { "El código de compilación debe ser mayor a 0." }

        val releaseId = sanitizeId("rel_${cleanVersion}_${versionCode}")
        val existingReleases = db.collection("app_releases").get().await()
        val batch = db.batch()
        for (doc in existingReleases.documents) {
            if (doc.id != releaseId && doc.getBoolean("isLatest") == true) {
                batch.update(
                    doc.reference,
                    mapOf(
                        "isLatest" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }

        val releaseRef = db.collection("app_releases").document(releaseId)
        val payload = mutableMapOf<String, Any?>(
            "publishedByUid" to uid,
            "publishedByEmail" to email,
            "versionName" to cleanVersion,
            "versionCode" to versionCode,
            "releaseName" to releaseName.trim().take(120).ifBlank { "Vexora TV v$cleanVersion" },
            "changelog" to changelog.trim().take(2000).ifBlank { "Mejoras de rendimiento y estabilidad." },
            "apkUrl" to cleanUrl,
            "sha256Hash" to cleanSha.ifBlank { null },
            "minSdk" to minSdk.coerceIn(21L, 40L),
            "targetSdk" to targetSdk.coerceIn(24L, 40L),
            "compatibilityNote" to compatibilityNote.trim().take(300).ifBlank { "Android 7.0+ (API $minSdk+)" },
            "fileSizeLabel" to fileSizeLabel.trim().take(40).ifBlank { "APK oficial" },
            "isLatest" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null } as Map<String, Any>

        val targetExists = existingReleases.documents.any { it.id == releaseId }
        if (targetExists) {
            val updateMap = payload.toMutableMap().apply {
                remove("publishedByUid")
                remove("publishedByEmail")
                remove("versionName")
                remove("versionCode")
                remove("minSdk")
                remove("targetSdk")
                remove("createdAt")
            }
            batch.update(releaseRef, updateMap)
        } else {
            batch.set(releaseRef, payload)
        }

        batch.commit().await()
        logAuditEvent(
            actionType = "RELEASE_PUBLISHED",
            targetId = releaseId,
            summary = "Publicada v$cleanVersion (Comp. $versionCode) - ${releaseName.take(80)}"
        )
        Result.success(releaseId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "app_releases")
        Result.failure(e)
    }

    suspend fun deleteRelease(releaseId: String): Result<Unit> = try {
        requireAdminIdentity()
        val docId = sanitizeId(releaseId)
        db.collection("app_releases").document(docId).delete().await()
        logAuditEvent("RELEASE_DELETED", docId, "Eliminada versión $docId del historial")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "app_releases/$releaseId")
        Result.failure(e)
    }

    private suspend fun createBackupSnapshotInternal(
        uid: String,
        email: String,
        config: CloudStudioConfig,
        label: String
    ): String {
        val backupId = "bkp_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        db.collection("studio_backups").document(backupId).set(
            mapOf(
                "createdByUid" to uid,
                "createdByEmail" to email,
                "label" to label.trim().take(120).ifBlank { "Respaldo rev #${config.revision}" },
                "themePresetId" to config.themePresetId.take(40),
                "heroTitle" to config.heroTitle.take(100),
                "heroSubtitle" to config.heroSubtitle.take(220),
                "heroBadgeText" to config.heroBadgeText.take(60),
                "heroCtaLabel" to config.heroCtaLabel.take(40),
                "showSportsRail" to config.showSportsRail,
                "showMoviesRail" to config.showMoviesRail,
                "showSeriesRail" to config.showSeriesRail,
                "showLiveTvRail" to config.showLiveTvRail,
                "revision" to config.revision.coerceIn(1L, 1_000_000L),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        return backupId
    }

    private fun unwrapError(error: Throwable, operationType: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        StudioDiagnosticsLog.record(
            category = DiagnosticCategory.FIRESTORE,
            severity = DiagnosticSeverity.ERROR,
            source = path,
            message = (firestoreError ?: error).localizedMessage ?: error.javaClass.simpleName
        )
        if (firestoreError != null) {
            handleFirestoreError(firestoreError, operationType, path)
        }
    }
}
