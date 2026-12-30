package com.example.studio

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class StudioThemePreset(
    val id: String,
    val labelEs: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long
) {
    OBSIDIAN_PRO("OBSIDIAN_PRO", "Obsidian Pro", 0xFF00E5FF, 0xFF8B5CF6, 0xFF2979FF),
    ELECTRIC_VIOLET("ELECTRIC_VIOLET", "Morado Eléctrico", 0xFFA855F7, 0xFF2979FF, 0xFF00E5FF),
    CYBER_BLUE("CYBER_BLUE", "Azul Eléctrico", 0xFF2979FF, 0xFF00E5FF, 0xFF7C3AED),
    CRIMSON_CINEMA("CRIMSON_CINEMA", "Cine Rubí", 0xFFFF3D71, 0xFF8B5CF6, 0xFF00E5FF),
    EMERALD_ULTRA("EMERALD_ULTRA", "Esmeralda Ultra", 0xFF00E676, 0xFF00E5FF, 0xFF7C3AED);

    companion object {
        fun fromId(id: String?): StudioThemePreset =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: OBSIDIAN_PRO
    }
}

@Keep
@IgnoreExtraProperties
data class CloudStudioConfig(
    @DocumentId val id: String = "global_config",
    val updatedByUid: String = "",
    val updatedByEmail: String = "",
    val themePresetId: String = StudioThemePreset.OBSIDIAN_PRO.id,
    val heroTitle: String = "VEXORA TV",
    val heroSubtitle: String = "Películas • Series • Deportes • TV en Vivo y Mucho Más...",
    val heroBadgeText: String = "TU PLATAFORMA DE STREAMING PREMIUM",
    val heroCtaLabel: String = "Ver Ahora",
    val showSportsRail: Boolean = true,
    val showMoviesRail: Boolean = true,
    val showSeriesRail: Boolean = true,
    val showLiveTvRail: Boolean = true,
    val maintenanceNoticeEnabled: Boolean = false,
    val maintenanceNoticeText: String = "",
    val revision: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudStudioBackup(
    @DocumentId val id: String = "",
    val createdByUid: String = "",
    val createdByEmail: String = "",
    val label: String = "",
    val themePresetId: String = StudioThemePreset.OBSIDIAN_PRO.id,
    val heroTitle: String = "VEXORA TV",
    val heroSubtitle: String = "",
    val heroBadgeText: String = "",
    val heroCtaLabel: String = "Ver Ahora",
    val showSportsRail: Boolean = true,
    val showMoviesRail: Boolean = true,
    val showSeriesRail: Boolean = true,
    val showLiveTvRail: Boolean = true,
    val revision: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudStudioAuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val actionType: String = "SECURITY_CHECK",
    val targetId: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudStudioAiRepair(
    @DocumentId val id: String = "",
    val createdByUid: String = "",
    val createdByEmail: String = "",
    val issueSummary: String = "",
    val diagnosis: String = "",
    val proposedSolution: String = "",
    val proposedCodePatch: String = "",
    val severity: String = "MEDIUM",
    val status: String = "PENDING",
    val reviewedByEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudAppRelease(
    @DocumentId val id: String = "",
    val publishedByUid: String = "",
    val publishedByEmail: String = "",
    val versionName: String = "",
    val versionCode: Long = 1L,
    val releaseName: String = "",
    val changelog: String = "",
    val apkUrl: String = "",
    val sha256Hash: String = "",
    val minSdk: Long = 24L,
    val targetSdk: Long = 36L,
    val compatibilityNote: String = "Android 7.0+ (API 24+)",
    val fileSizeLabel: String = "APK oficial",
    val isLatest: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class StudioDiffEntry(
    val field: String,
    val before: String,
    val after: String
)

object StudioValidators {
    private val SHA256_REGEX = Regex("^[a-fA-F0-9]{64}$")

    fun isValidHttpsApkUrl(url: String): Boolean {
        val clean = url.trim()
        return clean.startsWith("https://", ignoreCase = true) && clean.length in 10..1000 && !clean.contains(" ")
    }

    fun isValidOptionalSha256(hash: String): Boolean {
        val clean = hash.trim()
        return clean.isEmpty() || SHA256_REGEX.matches(clean)
    }

    fun isSemanticVersionNewer(remoteVersion: String, localVersion: String): Boolean {
        val rParts = remoteVersion.trim().removePrefix("v").removePrefix("V")
            .split('.').map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val lParts = localVersion.trim().removePrefix("v").removePrefix("V")
            .split('.').map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    fun computeConfigDiff(current: CloudStudioConfig, backup: CloudStudioBackup): List<StudioDiffEntry> {
        val diffs = mutableListOf<StudioDiffEntry>()
        if (current.themePresetId != backup.themePresetId) {
            diffs += StudioDiffEntry("Tema", backup.themePresetId, current.themePresetId)
        }
        if (current.heroTitle != backup.heroTitle) {
            diffs += StudioDiffEntry("Título Hero", backup.heroTitle, current.heroTitle)
        }
        if (current.heroSubtitle != backup.heroSubtitle) {
            diffs += StudioDiffEntry("Subtítulo Hero", backup.heroSubtitle, current.heroSubtitle)
        }
        if (current.heroBadgeText != backup.heroBadgeText) {
            diffs += StudioDiffEntry("Etiqueta Hero", backup.heroBadgeText, current.heroBadgeText)
        }
        if (current.heroCtaLabel != backup.heroCtaLabel) {
            diffs += StudioDiffEntry("Botón CTA", backup.heroCtaLabel, current.heroCtaLabel)
        }
        if (current.showSportsRail != backup.showSportsRail) {
            diffs += StudioDiffEntry("Carril Deportes", backup.showSportsRail.toString(), current.showSportsRail.toString())
        }
        if (current.showMoviesRail != backup.showMoviesRail) {
            diffs += StudioDiffEntry("Carril Películas", backup.showMoviesRail.toString(), current.showMoviesRail.toString())
        }
        if (current.showSeriesRail != backup.showSeriesRail) {
            diffs += StudioDiffEntry("Carril Series", backup.showSeriesRail.toString(), current.showSeriesRail.toString())
        }
        if (current.showLiveTvRail != backup.showLiveTvRail) {
            diffs += StudioDiffEntry("Carril TV Vivo", backup.showLiveTvRail.toString(), current.showLiveTvRail.toString())
        }
        return diffs
    }

    fun computeReleaseDiff(older: CloudAppRelease, newer: CloudAppRelease): List<StudioDiffEntry> {
        val diffs = mutableListOf<StudioDiffEntry>()
        if (older.versionName != newer.versionName || older.versionCode != newer.versionCode) {
            diffs += StudioDiffEntry(
                "Versión",
                "v${older.versionName} (${older.versionCode})",
                "v${newer.versionName} (${newer.versionCode})"
            )
        }
        if (older.releaseName != newer.releaseName) {
            diffs += StudioDiffEntry("Nombre", older.releaseName, newer.releaseName)
        }
        if (older.changelog != newer.changelog) {
            diffs += StudioDiffEntry("Cambios", older.changelog.take(120), newer.changelog.take(120))
        }
        if (older.sha256Hash != newer.sha256Hash) {
            diffs += StudioDiffEntry(
                "SHA-256",
                older.sha256Hash.take(12).ifBlank { "Sin hash" },
                newer.sha256Hash.take(12).ifBlank { "Sin hash" }
            )
        }
        if (older.minSdk != newer.minSdk || older.targetSdk != newer.targetSdk) {
            diffs += StudioDiffEntry(
                "Compatibilidad SDK",
                "API ${older.minSdk}-${older.targetSdk}",
                "API ${newer.minSdk}-${newer.targetSdk}"
            )
        }
        if (older.apkUrl != newer.apkUrl) {
            diffs += StudioDiffEntry("URL APK", older.apkUrl.take(80), newer.apkUrl.take(80))
        }
        return diffs
    }
}

object StudioPromptGenerator {
    fun suggestNextVersionName(currentVersionName: String): String {
        val parts = currentVersionName.trim().removePrefix("v").removePrefix("V")
            .split('.')
            .map { it.filter(Char::isDigit).toIntOrNull() }
        return when {
            parts.size >= 3 && parts[0] != null && parts[1] != null && parts[2] != null ->
                "${parts[0]}.${parts[1]}.${parts[2]!! + 1}"
            parts.size == 2 && parts[0] != null && parts[1] != null ->
                "${parts[0]}.${parts[1]!! + 1}.0"
            parts.size == 1 && parts[0] != null ->
                "${parts[0]}.1.0"
            else -> "2.1.1"
        }
    }

    fun buildUpdateBuildPrompt(
        currentVersionName: String,
        currentVersionCode: Int,
        config: CloudStudioConfig?,
        diagnostics: List<StudioDiagnosticEvent>,
        repairs: List<CloudStudioAiRepair>,
        customChangesNote: String,
        adminEmail: String? = null
    ): String {
        val nextVersionName = suggestNextVersionName(currentVersionName)
        val nextVersionCode = currentVersionCode + 1
        val sb = StringBuilder()
        sb.appendLine("Actualiza VEXORA TV de v$currentVersionName (Comp. $currentVersionCode) a v$nextVersionName (Comp. $nextVersionCode) y genera el nuevo APK firmado con su SHA-256.")
        if (!adminEmail.isNullOrBlank()) {
            sb.appendLine("Reportado por administrador oficial: ${adminEmail.trim()}")
        }
        sb.appendLine()

        val trimmedCustom = customChangesNote.trim()
        if (trimmedCustom.isNotEmpty()) {
            sb.appendLine("Cambios, arreglos o errores reportados:")
            sb.appendLine("- $trimmedCustom")
            sb.appendLine()
        }

        if (config != null) {
            val presetLabel = StudioThemePreset.fromId(config.themePresetId).labelEs
            sb.appendLine("Configuración actual de VEXORA TV STUDIO:")
            sb.appendLine("- Tema: $presetLabel (${config.themePresetId})")
            sb.appendLine("- Título Hero: ${config.heroTitle}")
            sb.appendLine("- Carriles activos: Películas=${if (config.showMoviesRail) "Sí" else "No"}, Series=${if (config.showSeriesRail) "Sí" else "No"}, Deportes=${if (config.showSportsRail) "Sí" else "No"}, TV=${if (config.showLiveTvRail) "Sí" else "No"}")
            if (config.maintenanceNoticeEnabled && config.maintenanceNoticeText.isNotBlank()) {
                sb.appendLine("- Aviso de mantenimiento activo: ${config.maintenanceNoticeText}")
            }
            sb.appendLine()
        }

        val approvedOrPending = repairs.filter {
            it.status.equals("APPROVED", ignoreCase = true) || it.status.equals("PENDING", ignoreCase = true)
        }.take(5)
        if (approvedOrPending.isNotEmpty()) {
            sb.appendLine("Reparaciones IA registradas:")
            approvedOrPending.forEach { repair ->
                sb.appendLine("- [${repair.status}] ${repair.issueSummary.ifBlank { repair.diagnosis.take(90) }}")
            }
            sb.appendLine()
        }

        val recentErrors = diagnostics.take(5)
        if (recentErrors.isNotEmpty()) {
            sb.appendLine("Errores recientes detectados en la app:")
            recentErrors.forEach { ev ->
                sb.appendLine("- [${ev.category.name}/${ev.severity.name}] ${ev.source}: ${ev.message.take(140)}")
            }
            sb.appendLine()
        }

        sb.appendLine("Pasos requeridos:")
        sb.appendLine("1. Aplica las correcciones y mejoras sin eliminar funciones existentes.")
        sb.appendLine("2. Sube versionName a \"$nextVersionName\" y versionCode a $nextVersionCode en app/build.gradle.kts.")
        sb.appendLine("3. Ejecuta las pruebas unitarias y compila el APK debug firmado.")
        sb.append("4. Guarda el APK en apk-distribution/app-debug.apk con su SHA-256 actualizado.")
        return sb.toString().trim()
    }
}
