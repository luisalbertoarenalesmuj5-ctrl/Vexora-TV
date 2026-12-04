package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.remote.AppUpdateCheckResult
import com.example.data.remote.AppUpdateDownloadState
import com.example.data.remote.AppUpdatePreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppUpdatePreferencesTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        AppUpdatePreferences.clearWhenUpToDate(context)
    }

    private fun sampleUpdate(
        versionName: String = "1.2.0",
        versionCode: Int = 3,
        tag: String = "v1.2.0",
        checkedAtLabel: String = "12:00:00",
        remoteShaShort: String = "333333333333"
    ) = AppUpdateCheckResult(
        isUpdateAvailable = true,
        localVersionName = "1.1.0",
        localVersionCode = 2,
        localSha256Short = "111111111111",
        remoteVersionName = versionName,
        remoteVersionCode = versionCode,
        remoteTag = tag,
        releaseTitle = "Vexora TV $versionName",
        releaseSizeLabel = "31.0 MB",
        publishedAtLabel = "04/12/2026",
        changelog = "Mejoras",
        remoteSha256Short = remoteShaShort,
        integrityMatched = false,
        checkedAtLabel = checkedAtLabel
    )

    @Test
    fun updateAvailableNotification_persistsAcrossRestartsAndResetsForNewerVersion() {
        val v120FirstOpen = sampleUpdate(versionName = "1.2.0", versionCode = 3, tag = "v1.2.0")
        assertFalse(AppUpdatePreferences.hasNotifiedAvailable(context, v120FirstOpen))

        AppUpdatePreferences.markAvailableNotified(context, v120FirstOpen)

        // Exiting and re-entering app with slightly different timestamp/metadata still recognizes same update
        val v120SecondOpen = sampleUpdate(
            versionName = "1.2.0",
            versionCode = 3,
            tag = "v1.2.0",
            checkedAtLabel = "14:35:10",
            remoteShaShort = "verificado"
        )
        assertTrue(AppUpdatePreferences.hasNotifiedAvailable(context, v120SecondOpen))

        // A genuinely newer version must notify again
        val v130 = sampleUpdate(versionName = "1.3.0", versionCode = 4, tag = "v1.3.0")
        assertFalse(AppUpdatePreferences.hasNotifiedAvailable(context, v130))
    }

    @Test
    fun downloadedUpdate_restoresOnceWhileFileExistsAndClearsWhenDeletedOrInstalled() {
        val update = sampleUpdate(versionName = "1.2.0", versionCode = 3, tag = "v1.2.0")
        val tempApk = File(context.cacheDir, "vexora_test_1_2_0.apk").apply {
            writeBytes(ByteArray(2048) { 0x50 })
        }

        val downloaded = AppUpdateDownloadState.Downloaded(
            fileName = "VexoraTV-v1.2.0.apk",
            savedLocationLabel = "Carpeta Descargas/VexoraTV-v1.2.0.apk",
            versionName = "1.2.0",
            fileSizeLabel = "31.0 MB",
            sha256Short = "333333333333",
            sha256Verified = true,
            localFilePath = tempApk.absolutePath,
            savedViaMediaStore = false
        )

        AppUpdatePreferences.saveDownloadedUpdate(context, update, downloaded)
        AppUpdatePreferences.markDownloadedNotified(context, update)

        // Re-entering app: download state is restored & notifications are suppressed
        val restored = AppUpdatePreferences.loadValidDownloadedUpdate(context, update)
        assertNotNull(restored)
        assertEquals("VexoraTV-v1.2.0.apk", restored?.fileName)
        assertEquals(tempApk.absolutePath, restored?.localFilePath)
        assertTrue(AppUpdatePreferences.hasNotifiedAvailable(context, update))
        assertTrue(AppUpdatePreferences.hasNotifiedDownloaded(context, update))

        // If a newer version (1.3.0) comes out later, old download does not block 1.3.0
        val v130 = sampleUpdate(versionName = "1.3.0", versionCode = 4, tag = "v1.3.0")
        assertNull(AppUpdatePreferences.loadValidDownloadedUpdate(context, v130))
        assertFalse(AppUpdatePreferences.hasNotifiedDownloaded(context, v130))

        // If user deletes downloaded APK file, allows downloading again
        tempApk.delete()
        assertNull(AppUpdatePreferences.loadValidDownloadedUpdate(context, update))
    }
}
