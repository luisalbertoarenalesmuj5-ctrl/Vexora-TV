package com.example

import com.example.data.remote.AppUpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateCheckerTest {

    private val checker = AppUpdateChecker()

    @Test
    fun parseVersionAndShaHelpers_extractExpectedValues() {
        val gradleSample = """
            android {
                defaultConfig {
                    versionCode = 12
                    versionName = "1.4.2"
                }
            }
        """.trimIndent()

        assertEquals(12, checker.parseVersionCode(gradleSample))
        assertEquals("1.4.2", checker.parseVersionName(gradleSample))

        val shaSample = "b483898c0123456789abcdef0123456789abcdef0123456789abcdef01234567  app-debug.apk"
        assertEquals(
            "b483898c0123456789abcdef0123456789abcdef0123456789abcdef01234567",
            checker.extractSha256(shaSample)
        )
        assertNull(checker.extractSha256("sin huella"))
    }

    @Test
    fun isVersionNewer_comparesSemanticVersions() {
        assertTrue(checker.isVersionNewer("1.1.0", "1.0"))
        assertTrue(checker.isVersionNewer("2.0", "1.9.9"))
        assertFalse(checker.isVersionNewer("1.0", "1.0"))
        assertFalse(checker.isVersionNewer("1.0.0", "1.2"))
    }

    @Test
    fun evaluateUpdateResponse_reportsUpdateAvailableWhenRemoteVersionCodeIsHigher() {
        val releaseJson = """
            {
              "tag_name": "v1.1.0",
              "name": "Vexora TV v1.1.0",
              "published_at": "2026-12-03T10:00:00Z",
              "body": "Nuevos canales y mejoras",
              "assets": [{"size": 33554432}]
            }
        """.trimIndent()
        val gradleRaw = """
            versionCode = 2
            versionName = "1.1"
        """.trimIndent()
        val commitsJson = """
            [
              {
                "sha": "abc1234def5678",
                "commit": {
                  "message": "Actualizacion de catalogo",
                  "committer": {"date": "2026-12-03T10:00:00Z"}
                }
              }
            ]
        """.trimIndent()

        val result = checker.evaluateUpdateResponse(
            releaseJsonStr = releaseJson,
            commitsJsonStr = commitsJson,
            rawGradleStr = gradleRaw,
            rawShaStr = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa  app-debug.apk",
            localVersionName = "1.0",
            localVersionCode = 1,
            localSha256 = "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
            cutoffUtcIso = "2026-12-02T13:30:00Z"
        )

        assertTrue(result.isUpdateAvailable)
        assertEquals("1.1", result.remoteVersionName)
        assertEquals(2, result.remoteVersionCode)
        assertEquals("v1.1.0", result.remoteTag)
        assertFalse(result.integrityMatched)
        assertTrue(result.changelog.contains("Actualizacion de catalogo"))
    }

    @Test
    fun evaluateUpdateResponse_reportsUpToDateWhenSha256MatchesEvenIfPublishedLater() {
        val matchingSha = "c123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"
        val releaseJson = """
            {
              "tag_name": "debug-apk-build-12-1",
              "name": "Vexora TV Debug APK",
              "published_at": "2026-12-04T15:00:00Z",
              "body": "SHA-256: $matchingSha"
            }
        """.trimIndent()
        val gradleRaw = """
            versionCode = 1
            versionName = "1.0"
        """.trimIndent()

        val result = checker.evaluateUpdateResponse(
            releaseJsonStr = releaseJson,
            commitsJsonStr = null,
            rawGradleStr = gradleRaw,
            rawShaStr = "$matchingSha  app-debug.apk",
            localVersionName = "1.0",
            localVersionCode = 1,
            localSha256 = matchingSha,
            cutoffUtcIso = "2026-12-02T13:30:00Z"
        )

        assertFalse(result.isUpdateAvailable)
        assertTrue(result.integrityMatched)
        assertEquals("c123456789ab", result.localSha256Short)
        assertEquals("c123456789ab", result.remoteSha256Short)
    }

    @Test
    fun evaluateUpdateResponse_reportsUpdateAvailableWhenNewerReleaseHasDifferentSha() {
        val releaseJson = """
            {
              "tag_name": "debug-apk-build-15-1",
              "name": "Vexora TV Debug APK",
              "published_at": "2026-12-04T15:00:00Z",
              "body": "Nuevo build disponible"
            }
        """.trimIndent()

        val result = checker.evaluateUpdateResponse(
            releaseJsonStr = releaseJson,
            commitsJsonStr = null,
            rawGradleStr = "versionCode = 1\nversionName = \"1.0\"",
            rawShaStr = "dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd",
            localVersionName = "1.0",
            localVersionCode = 1,
            localSha256 = "eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee",
            cutoffUtcIso = "2026-12-02T13:30:00Z"
        )

        assertTrue(result.isUpdateAvailable)
        assertFalse(result.integrityMatched)
    }
}
