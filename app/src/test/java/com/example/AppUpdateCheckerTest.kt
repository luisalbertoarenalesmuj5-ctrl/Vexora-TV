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

    @Test
    fun parseReleaseVersionName_handlesBareVersionsWithoutLeadingVAndIgnoresSizes() {
        assertEquals(
            "1.2.0",
            checker.parseReleaseVersionName(
                bodyText = "Tamaño APK: 31.4 MB - Mejoras en IPTV",
                releaseName = "Vexora TV 1.2.0",
                tagName = "1.2.0"
            )
        )
        assertEquals(
            "1.2.5",
            checker.parseReleaseVersionName(
                bodyText = "Publicada versión 1.2.5 hoy 2026.12.04",
                releaseName = "Lanzamiento oficial",
                tagName = "release-1.2.5"
            )
        )
    }

    @Test
    fun pickBestReleaseJson_selectsHighestNonDraftVersionFromReleasesList() {
        val releasesList = """
            [
              {"tag_name": "v9.9.9", "name": "Draft 9.9.9", "draft": true, "published_at": "2026-12-04T12:00:00Z"},
              {"tag_name": "v1.1.0", "name": "Vexora TV v1.1.0", "draft": false, "published_at": "2026-12-03T12:00:00Z"},
              {"tag_name": "1.2.0", "name": "Vexora TV 1.2.0", "prerelease": true, "draft": false, "published_at": "2026-12-04T11:00:00Z"}
            ]
        """.trimIndent()

        val chosen = checker.pickBestReleaseJson(releasesList)
        val result = checker.evaluateUpdateResponse(
            releaseJsonStr = chosen,
            commitsJsonStr = null,
            rawGradleStr = "versionCode = 2\nversionName = \"1.1.0\"",
            rawShaStr = "1111111111111111111111111111111111111111111111111111111111111111",
            localVersionName = "1.1.0",
            localVersionCode = 2,
            localSha256 = "1111111111111111111111111111111111111111111111111111111111111111"
        )

        assertTrue(result.isUpdateAvailable)
        assertEquals("1.2.0", result.remoteVersionName)
        assertEquals("1.2.0", result.remoteTag)
        assertFalse(result.expectedShaAppliesToReleaseAsset)
    }

    @Test
    fun parseBestAtomReleaseAsJson_and_tagsDetectUpdateWithoutRestApi() {
        val sha120 = "4444444444444444444444444444444444444444444444444444444444444444"
        val atomXml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <feed xmlns="http://www.w3.org/2005/Atom">
              <entry>
                <title>Vexora TV 1.2.0</title>
                <updated>2026-12-04T11:20:00Z</updated>
                <link rel="alternate" type="text/html" href="https://github.com/luisalbertoarenalesmuj5-ctrl/Vexora-TV/releases/tag/1.2.0"/>
                <content type="html">&lt;p&gt;Nueva versión 1.2.0 SHA-256: $sha120&lt;/p&gt;</content>
              </entry>
            </feed>
        """.trimIndent()

        val releaseJson = checker.parseBestAtomReleaseAsJson(atomXml)
        val result = checker.evaluateUpdateResponse(
            releaseJsonStr = releaseJson,
            commitsJsonStr = null,
            rawGradleStr = "versionCode = 2\nversionName = \"1.1.0\"",
            rawShaStr = "1111111111111111111111111111111111111111111111111111111111111111",
            localVersionName = "1.1.0",
            localVersionCode = 2,
            localSha256 = "1111111111111111111111111111111111111111111111111111111111111111"
        )

        assertTrue(result.isUpdateAvailable)
        assertEquals("1.2.0", result.remoteVersionName)
        assertEquals("1.2.0", result.remoteTag)
        assertEquals(sha120, result.remoteFullSha256)
        assertTrue(result.expectedShaAppliesToReleaseAsset)
        assertEquals(
            "https://github.com/luisalbertoarenalesmuj5-ctrl/Vexora-TV/releases/download/1.2.0/app-debug.apk",
            result.apkDownloadUrl
        )

        // Also test tag-only push (e.g., user tagged v1.3.0 without creating a GitHub Release yet)
        val tagResult = checker.evaluateUpdateResponse(
            releaseJsonStr = null,
            commitsJsonStr = null,
            rawGradleStr = "versionCode = 2\nversionName = \"1.1.0\"",
            rawShaStr = null,
            localVersionName = "1.1.0",
            localVersionCode = 2,
            localSha256 = null,
            tagsJsonStr = """[{"name": "v1.3.0"}, {"name": "v1.1.0"}]"""
        )

        assertTrue(tagResult.isUpdateAvailable)
        assertEquals("1.3.0", tagResult.remoteVersionName)
        assertEquals("v1.3.0", tagResult.remoteTag)
    }

    @Test
    fun buildDownloadCandidateUrls_prioritizesCommitShaImmutableUrlOverStaleBranchCache() {
        val commitsJson = """
            [
              {
                "sha": "3bd7b30deadbeef1234567890abcdef123456789",
                "commit": {
                  "message": "bump to 1.3.0",
                  "committer": {"date": "2026-12-08T14:41:00Z"}
                }
              }
            ]
        """.trimIndent()
        val olderRelease = """
            {
              "tag_name": "v1.2.0-b26",
              "name": "Vexora TV v1.2.0 (Comp. 3)",
              "published_at": "2026-12-08T12:00:00Z",
              "body": "versionCode 3 SHA-256: 463f20981bac0e8e8d00a6a629d74733e28f72dc09887c1d06558f0d26cc874e"
            }
        """.trimIndent()
        val info = checker.evaluateUpdateResponse(
            releaseJsonStr = olderRelease,
            commitsJsonStr = commitsJson,
            rawGradleStr = "versionCode = 5\nversionName = \"1.3.1\"",
            rawShaStr = "90b58ea7a4f50000000000000000000000000000000000000000000000000000  app-debug.apk",
            localVersionName = "1.2.0",
            localVersionCode = 3,
            localSha256 = "463f20981bac0e8e8d00a6a629d74733e28f72dc09887c1d06558f0d26cc874e"
        )

        val urls = checker.buildDownloadCandidateUrls(info, cacheBuster = 999L)
        assertEquals(
            "https://raw.githubusercontent.com/luisalbertoarenalesmuj5-ctrl/Vexora-TV/3bd7b30deadbeef1234567890abcdef123456789/apk-distribution/app-debug.apk",
            urls.first()
        )
        assertTrue(urls.any { it.contains("/releases/latest/download/app-debug.apk") })
        assertTrue(urls.any { it.contains("?cb=999") })
    }
}
