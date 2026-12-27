package com.example.studio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.remote.StudioRepository
import com.example.ui.studio.ReleasePublishDraft
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StudioUiState(
    val config: CloudStudioConfig? = null,
    val appReleases: List<CloudAppRelease> = emptyList(),
    val backups: List<CloudStudioBackup> = emptyList(),
    val auditLogs: List<CloudStudioAuditLog> = emptyList(),
    val aiRepairs: List<CloudStudioAiRepair> = emptyList(),
    val diagnosticEvents: List<StudioDiagnosticEvent> = emptyList(),
    val isAnalyzingAi: Boolean = false,
    val lastAiError: String? = null,
    val statusMessage: String? = null,
    val isAdminStreamsActive: Boolean = false
) {
    val latestRelease: CloudAppRelease?
        get() = appReleases.firstOrNull { it.isLatest }
            ?: appReleases.maxByOrNull { it.versionCode }
}

/**
 * Focused ViewModel managing VEXORA TV STUDIO cloud state, backups, immutable
 * activity logs, Gemini AI diagnostics/repairs (via Firebase AI Logic), and
 * the Firestore-backed app update server.
 */
class StudioViewModel(
    private val repository: StudioRepository?,
    private val aiRepairService: StudioAiRepairService = FirebaseAiStudioRepairService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private var adminJobs: List<Job> = emptyList()

    init {
        viewModelScope.launch {
            StudioDiagnosticsLog.events.collect { events ->
                _uiState.update { it.copy(diagnosticEvents = events) }
            }
        }

        if (repository != null) {
            viewModelScope.launch {
                repository.observeStudioConfig().collect { cfg ->
                    _uiState.update { it.copy(config = cfg) }
                }
            }
            viewModelScope.launch {
                repository.observeAppReleases().collect { releases ->
                    _uiState.update { it.copy(appReleases = releases) }
                }
            }
        }
    }

    fun setAdminAccess(isAdmin: Boolean) {
        if (repository == null || !isAdmin) {
            cancelAdminStreams()
            return
        }
        if (_uiState.value.isAdminStreamsActive) return
        _uiState.update { it.copy(isAdminStreamsActive = true) }
        adminJobs = listOf(
            viewModelScope.launch {
                repository.observeStudioBackups().collect { list ->
                    _uiState.update { it.copy(backups = list) }
                }
            },
            viewModelScope.launch {
                repository.observeStudioAuditLogs().collect { list ->
                    _uiState.update { it.copy(auditLogs = list) }
                }
            },
            viewModelScope.launch {
                repository.observeAiRepairs().collect { list ->
                    _uiState.update { it.copy(aiRepairs = list) }
                }
            }
        )
    }

    private fun cancelAdminStreams() {
        adminJobs.forEach { it.cancel() }
        adminJobs = emptyList()
        _uiState.update {
            it.copy(
                isAdminStreamsActive = false,
                backups = emptyList(),
                auditLogs = emptyList(),
                aiRepairs = emptyList()
            )
        }
    }

    fun saveConfigWithBackup(newConfig: CloudStudioConfig, backupLabel: String) {
        val repo = repository ?: run {
            postStatus("Inicia sesión con una cuenta autorizada para guardar cambios.")
            return
        }
        val previous = _uiState.value.config
        viewModelScope.launch {
            repo.saveStudioConfigWithBackup(newConfig, previous, backupLabel)
                .onSuccess { postStatus("Configuración publicada con respaldo automático.") }
                .onFailure { err ->
                    postStatus(err.localizedMessage ?: "No se pudo guardar la configuración.")
                }
        }
    }

    fun createManualBackup(label: String) {
        val repo = repository ?: run {
            postStatus("Inicia sesión con una cuenta autorizada para crear respaldos.")
            return
        }
        val current = _uiState.value.config ?: CloudStudioConfig()
        viewModelScope.launch {
            repo.createManualBackup(current, label)
                .onSuccess { postStatus("Respaldo manual creado correctamente.") }
                .onFailure { err ->
                    postStatus(err.localizedMessage ?: "No se pudo crear el respaldo.")
                }
        }
    }

    fun restoreBackup(backup: CloudStudioBackup) {
        val repo = repository ?: return
        val current = _uiState.value.config
        viewModelScope.launch {
            repo.restoreBackup(backup, current)
                .onSuccess { postStatus("Copia '${backup.label}' restaurada.") }
                .onFailure { err ->
                    postStatus(err.localizedMessage ?: "No se pudo restaurar la copia.")
                }
        }
    }

    fun deleteBackup(backupId: String) {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.deleteBackup(backupId)
                .onSuccess { postStatus("Respaldo eliminado.") }
                .onFailure { err ->
                    postStatus(err.localizedMessage ?: "No se pudo eliminar el respaldo.")
                }
        }
    }

    fun analyzeWithAi(problemDescription: String) {
        if (_uiState.value.isAnalyzingAi) return
        val repo = repository
        val logsSummary = StudioDiagnosticsLog.buildDiagnosticsSummary(limit = 20)
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingAi = true, lastAiError = null) }
            aiRepairService.analyzeIssue(problemDescription, logsSummary)
                .onSuccess { analysis ->
                    _uiState.update { it.copy(isAnalyzingAi = false, lastAiError = null) }
                    if (repo != null) {
                        repo.saveAiRepairProposal(
                            issueSummary = analysis.issueSummary,
                            diagnosis = analysis.diagnosis,
                            proposedSolution = analysis.proposedSolution,
                            proposedCodePatch = analysis.proposedCodePatch,
                            severity = analysis.severity
                        ).onSuccess {
                            postStatus("Diagnóstico IA guardado pendiente de aprobación.")
                        }.onFailure { err ->
                            postStatus(err.localizedMessage ?: "Análisis completado, pero no se pudo guardar en servidor.")
                        }
                    } else {
                        postStatus("Diagnóstico IA completado.")
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isAnalyzingAi = false,
                            lastAiError = err.localizedMessage
                                ?: "No se pudo completar el análisis con Firebase AI Logic."
                        )
                    }
                }
        }
    }

    fun updateAiRepairStatus(repairId: String, newStatus: String) {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.updateAiRepairStatus(repairId, newStatus)
                .onSuccess {
                    val label = if (newStatus == "APPROVED") "aprobada" else "rechazada"
                    postStatus("Propuesta IA $label y registrada en auditoría.")
                }
                .onFailure { err ->
                    postStatus(err.localizedMessage ?: "No se pudo actualizar el estado de la reparación.")
                }
        }
    }

    fun publishRelease(draft: ReleasePublishDraft) {
        val repo = repository ?: run {
            postStatus("Inicia sesión con una cuenta autorizada para publicar versiones.")
            return
        }
        viewModelScope.launch {
            repo.publishRelease(
                versionName = draft.versionName,
                versionCode = draft.versionCode,
                releaseName = draft.releaseName,
                changelog = draft.changelog,
                apkUrl = draft.apkUrl,
                sha256Hash = draft.sha256Hash,
                minSdk = draft.minSdk,
                targetSdk = 36L,
                compatibilityNote = draft.compatibilityNote,
                fileSizeLabel = draft.fileSizeLabel
            ).onSuccess {
                postStatus("Actualización v${draft.versionName} publicada oficialmente.")
            }.onFailure { err ->
                postStatus(err.localizedMessage ?: "No se pudo publicar la actualización.")
            }
        }
    }

    fun deleteRelease(releaseId: String) {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.deleteRelease(releaseId)
                .onSuccess { postStatus("Versión eliminada del historial.") }
                .onFailure { err ->
                    postStatus(err.localizedMessage ?: "No se pudo eliminar la versión.")
                }
        }
    }

    fun logSecurityCheck() {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.logAuditEvent(
                actionType = "SECURITY_CHECK",
                targetId = "studio_security",
                summary = "Verificación manual de seguridad ejecutada (v${BuildConfig.VERSION_NAME})"
            ).onSuccess {
                postStatus("Verificación de seguridad registrada en auditoría.")
            }.onFailure { err ->
                postStatus(err.localizedMessage ?: "No se pudo registrar la verificación.")
            }
        }
    }

    fun clearDiagnostics() {
        StudioDiagnosticsLog.clear()
        postStatus("Registros locales de sesión limpiados.")
    }

    fun dismissStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun postStatus(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    override fun onCleared() {
        cancelAdminStreams()
        super.onCleared()
    }
}
