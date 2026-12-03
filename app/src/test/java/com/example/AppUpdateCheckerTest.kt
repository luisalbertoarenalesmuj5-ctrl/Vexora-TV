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

    @Test
    fun evaluateUpdateResponse_doesNotFlagOlderDec2DebugReleaseWhenLocalBuildIsNewer() {
        val olderReleaseJson = """
            {
              "tag_name": "debug-apk-build-10-1",
              "name": "Vexora TV Debug APK (debug-apk-build-10-1)",
              "published_at": "2026-12-02T19:41:00Z",
              "body": "Prebuilt debug APK compiled in Google AI Studio. SHA-256: b483898c1380722bf684fbf88557a541f72d4a6ef77307616e0a0ec55b91df32",
              "assets": [{"name": "app-debug.apk", "size": 32505856}]
            }
        """.trimIndent()
        val mainGradleAfterPush = """
            versionCode = 2
            versionName = "1.1.0"
        """.trimIndent()
        val dec3BuildEpoch = checker.parseUtcIsoToSeconds("2026-12-03T11:45:00Z")!!

        val result = checker.evaluateUpdateResponse(
            releaseJsonStr = olderReleaseJson,
            commitsJsonStr = null,
            rawGradleStr = mainGradleAfterPush,
            rawShaStr = "411f3cbbcab44a4f74bfc41f6d4ccf4e5c0bb1cd898009ba9924b88801bd9c8d  app-debug.apk",
            localVersionName = "1.1.0",
            localVersionCode = 2,
            localSha256 = "9999999999999999999999999999999999999999999999999999999999999999",
            localBuildEpochSeconds = dec3BuildEpoch
        )

        assertFalse(result.isUpdateAvailable)
        assertTrue(result.checksumVerifiedInRepo)
        assertEquals("debug-apk-build-10-1", result.remoteTag)
        assertEquals("b483898c1380", result.remoteSha256Short)
    }

    @Test
    fun evaluateUpdateResponse_detectsUpdateFromNewerReleaseForOlderInstalledApk() {
        val newerReleaseJson = """
            {
              "tag_name": "v1.1.0-b12",
              "name": "Vexora TV v1.1.0 (Comp. 2)",
              "published_at": "2026-12-03T12:00:00.000Z",
              "body": "Lanzamiento oficial de **Vexora TV v1.1.0** (Compilación 2).\n\n- **SHA-256:** `411f3cbbcab44a4f74bfc41f6d4ccf4e5c0bb1cd898009ba9924b88801bd9c8d`"
            }
        """.trimIndent()

        val result = checker.evaluateUpdateResponse(
            releaseJsonStr = newerReleaseJson,
            commitsJsonStr = null,
            rawGradleStr = null,
            rawShaStr = null,
            localVersionName = "1.0",
            localVersionCode = 1,
            localSha256 = "b483898c1380722bf684fbf88557a541f72d4a6ef77307616e0a0ec55b91df32",
            localBuildEpochSeconds = checker.parseUtcIsoToSeconds("2026-12-02T19:41:00Z")!!
        )

        assertTrue(result.isUpdateAvailable)
        assertFalse(result.localIsNewerThanRemote)
        assertTrue(result.checksumVerifiedInRepo)
        assertEquals(2, result.remoteVersionCode)
        assertEquals("1.1.0", result.remoteVersionName)
        assertTrue(result.changelog.contains("Vexora TV v1.1.0"))
    }

    @Test
    fun parseUtcIsoToSeconds_supportsStandardFractionalAndOffsetFormats() {
        val zulu = checker.parseUtcIsoToSeconds("2026-12-03T11:45:00Z")
        val millis = checker.parseUtcIsoToSeconds("2026-12-03T11:45:00.456Z")
        val offset = checker.parseUtcIsoToSeconds("2026-12-03T03:45:00-08:00")

        assertEquals(zulu, millis)
        assertEquals(zulu, offset)
    }

    @Test
    fun evaluateUpdateResponse_detectsMainBumpFrom110To120EvenWhenLatestReleaseIsOlder() {
        val olderReleaseJson = """
            {
              "tag_name": "v1.1.0",
              "name": "Vexora TV v1.1.0 (Comp. 2)",
              "published_at": "2026-12-03T12:00:00Z",
              "body": "Lanzamiento 1.1.0 SHA-256: 1111111111111111111111111111111111111111111111111111111111111111",
              "assets": [
                {
                  "name": "app-debug.apk",
                  "size": 31457280,
                  "browser_download_url": "https://github.com/luisalbertoarenalesmuj5-ctrl/Vexora-TV/releases/download/v1.1.0/app-debug.apk"
                }
              ]
            }
        """.trimIndent()
        val bumpedGradle = """
            versionCode = 3
            versionName = "1.2.0"
        """.trimIndent()
        val bumpedSha = "2222222222222222222222222222222222222222222222222222222222222222"

        val result = checker.evaluateUpdateResponse(
            releaseJsonStr = olderReleaseJson,
            commitsJsonStr = null,
            rawGradleStr = bumpedGradle,
            rawShaStr = "$bumpedSha  app-debug.apk",
            localVersionName = "1.1.0",
            localVersionCode = 2,
            localSha256 = "1111111111111111111111111111111111111111111111111111111111111111"
        )

        assertTrue(result.isUpdateAvailable)
        assertEquals("1.2.0", result.remoteVersionName)
        assertEquals(3, result.remoteVersionCode)
        assertEquals(bumpedSha, result.remoteFullSha256)
        assertEquals(
            "https://raw.githubusercontent.com/luisalbertoarenalesmuj5-ctrl/Vexora-TV/main/apk-distribution/app-debug.apk",
            result.apkDownloadUrl
        )
        assertEquals(
            "https://github.com/luisalbertoarenalesmuj5-ctrl/Vexora-TV/releases/download/v1.1.0/app-debug.apk",
            result.fallbackApkDownloadUrl
        )
    }

    @Test
    fun evaluateUpdateResponse_detectsRelease120WithDirectAssetUrlFor110Client() {
        val releaseSha = "3333333333333333333333333333333333333333333333333333333333333333"
        val assetUrl =
            "https://github.com/luisalbertoarenalesmuj5-ctrl/Vexora-TV/releases/download/v1.2.0/app-debug.apk"
        val release120Json = """
            {
              "tag_name": "v1.2.0",
              "name": "Vexora TV v1.2.0 (Comp. 3)",
              "published_at": "2026-12-03T14:30:00Z",
              "body": "Nueva versión 1.2.0 SHA-256: $releaseSha",
              "assets": [
                {
                  "name": "app-debug.apk",
                  "size": 32505856,
                  "browser_download_url": "$assetUrl"
                }
              ]
            }
        """.trimIndent()
        val gradle120 = """
            versionCode = 3
            versionName = "1.2.0"
        """.trimIndent()

        val result = checker.evaluateUpdateResponse(
            releaseJsonStr = release120Json,
            commitsJsonStr = null,
            rawGradleStr = gradle120,
            rawShaStr = "$releaseSha  app-debug.apk",
            localVersionName = "1.1.0",
            localVersionCode = 2,
            localSha256 = "1111111111111111111111111111111111111111111111111111111111111111"
        )

        assertTrue(result.isUpdateAvailable)
        assertEquals("1.2.0", result.remoteVersionName)
        assertEquals(3, result.remoteVersionCode)
        assertEquals(assetUrl, result.apkDownloadUrl)
        assertEquals(
            "https://raw.githubusercontent.com/luisalbertoarenalesmuj5-ctrl/Vexora-TV/main/apk-distribution/app-debug.apk",
            result.fallbackApkDownloadUrl
        )
        assertEquals(releaseSha, result.remoteFullSha256)
    }
}
