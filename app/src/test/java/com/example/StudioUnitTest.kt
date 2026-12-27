package com.example

import com.example.data.AdminBootstrapConfig
import com.example.studio.CloudAppRelease
import com.example.studio.CloudStudioBackup
import com.example.studio.CloudStudioConfig
import com.example.studio.DiagnosticCategory
import com.example.studio.DiagnosticSeverity
import com.example.studio.StudioDiagnosticsLog
import com.example.studio.StudioValidators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioUnitTest {

    @Test
    fun officialAdminEmailsGrantEqualAccessCaseInsensitiveAndRejectOthers() {
        assertTrue(AdminBootstrapConfig.isOfficialStudioAdminEmail("mguate764@gmail.com"))
        assertTrue(AdminBootstrapConfig.isOfficialStudioAdminEmail("MGUATE764@GMAIL.COM"))
        assertTrue(AdminBootstrapConfig.isOfficialStudioAdminEmail("Luisalbertoarenalesmuj5@gmail.com"))
        assertTrue(AdminBootstrapConfig.isOfficialStudioAdminEmail("  luisalbertoarenalesmuj5@gmail.com  "))

        assertFalse(AdminBootstrapConfig.isOfficialStudioAdminEmail("arenalesmujluisalberto071@gmail.com"))
        assertFalse(AdminBootstrapConfig.isOfficialStudioAdminEmail("attacker@gmail.com"))
        assertFalse(AdminBootstrapConfig.isOfficialStudioAdminEmail(""))
        assertFalse(AdminBootstrapConfig.isOfficialStudioAdminEmail(null))
        assertEquals(2, AdminBootstrapConfig.OFFICIAL_ADMIN_EMAILS.size)
    }

    @Test
    fun validatorsEnforceHttpsApkUrlsAndOptionalSha256() {
        assertTrue(StudioValidators.isValidHttpsApkUrl("https://github.com/org/repo/releases/download/v2.0/app.apk"))
        assertFalse(StudioValidators.isValidHttpsApkUrl("http://example.com/app.apk"))
        assertFalse(StudioValidators.isValidHttpsApkUrl("https://example.com/bad url.apk"))
        assertFalse(StudioValidators.isValidHttpsApkUrl("https://a"))

        assertTrue(StudioValidators.isValidOptionalSha256(""))
        assertTrue(StudioValidators.isValidOptionalSha256("a".repeat(64)))
        assertTrue(StudioValidators.isValidOptionalSha256("0123456789ABCDEF".repeat(4)))
        assertFalse(StudioValidators.isValidOptionalSha256("short"))
        assertFalse(StudioValidators.isValidOptionalSha256("z".repeat(64)))
    }

    @Test
    fun semanticVersionComparisonHandlesPrefixesAndLengthMismatch() {
        assertTrue(StudioValidators.isSemanticVersionNewer("2.1.0", "2.0.9"))
        assertTrue(StudioValidators.isSemanticVersionNewer("v3.0", "2.9.9"))
        assertTrue(StudioValidators.isSemanticVersionNewer("2.0.1", "2.0"))
        assertFalse(StudioValidators.isSemanticVersionNewer("2.0.0", "2.0"))
        assertFalse(StudioValidators.isSemanticVersionNewer("1.9.9", "2.0.0"))
    }

    @Test
    fun configAndReleaseDiffsDetectChangedFields() {
        val backup = CloudStudioBackup(themePresetId = "OBSIDIAN_PRO", heroTitle = "VEXORA TV", showSportsRail = true)
        val current = CloudStudioConfig(themePresetId = "ELECTRIC_VIOLET", heroTitle = "VEXORA PRO", showSportsRail = false)
        val configDiffs = StudioValidators.computeConfigDiff(current, backup)
        assertTrue(configDiffs.any { it.field == "Tema" })
        assertTrue(configDiffs.any { it.field == "Título Hero" })
        assertTrue(configDiffs.any { it.field == "Carril Deportes" })

        val older = CloudAppRelease(versionName = "2.0.0", versionCode = 10, releaseName = "Base", changelog = "Old")
        val newer = CloudAppRelease(versionName = "2.1.0", versionCode = 11, releaseName = "Studio", changelog = "New")
        val releaseDiffs = StudioValidators.computeReleaseDiff(older, newer)
        assertTrue(releaseDiffs.any { it.field == "Versión" })
        assertTrue(releaseDiffs.any { it.field == "Nombre" })
    }

    @Test
    fun diagnosticsRingBufferBoundsSizeAndFormatsSummary() {
        StudioDiagnosticsLog.clear()
        for (i in 1..100) {
            StudioDiagnosticsLog.record(
                category = DiagnosticCategory.PLAYBACK,
                severity = DiagnosticSeverity.ERROR,
                source = "Test",
                message = "Error #$i"
            )
        }
        assertEquals(80, StudioDiagnosticsLog.events.value.size)
        assertTrue(StudioDiagnosticsLog.buildDiagnosticsSummary(5).contains("Error #100"))
        StudioDiagnosticsLog.clear()
        assertEquals(0, StudioDiagnosticsLog.events.value.size)
    }

    @Test
    fun updatePromptGeneratorIncludesVersionConfigDiagnosticsAndNotes() {
        assertEquals("2.1.1", com.example.studio.StudioPromptGenerator.suggestNextVersionName("2.1.0"))
        assertEquals("2.2.0", com.example.studio.StudioPromptGenerator.suggestNextVersionName("v2.1"))
        val diag = com.example.studio.StudioDiagnosticEvent(
            id = "d1",
            timestampMs = 1L,
            category = DiagnosticCategory.PLAYBACK,
            severity = DiagnosticSeverity.ERROR,
            source = "Player",
            message = "HTTP 403 en canal prueba"
        )
        val repair = com.example.studio.CloudStudioAiRepair(
            issueSummary = "Botón deportes lento",
            status = "APPROVED"
        )
        val prompt = com.example.studio.StudioPromptGenerator.buildUpdateBuildPrompt(
            currentVersionName = "2.1.0",
            currentVersionCode = 34,
            config = CloudStudioConfig(themePresetId = "CYBER_BLUE", heroTitle = "VEXORA ULTRA"),
            diagnostics = listOf(diag),
            repairs = listOf(repair),
            customChangesNote = "Agregar botón de deportes en inicio"
        )
        assertTrue(prompt.contains("v2.1.1 (Comp. 35)"))
        assertTrue(prompt.contains("Agregar botón de deportes en inicio"))
        assertTrue(prompt.contains("CYBER_BLUE"))
        assertTrue(prompt.contains("HTTP 403 en canal prueba"))
        assertTrue(prompt.contains("Botón deportes lento"))
    }
}
