package com.example

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import com.example.data.remote.ApkInstallLaunchResult
import com.example.data.remote.AppUpdateInstaller
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppUpdateInstallerTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        clearFileProviderCache()
    }

    private fun clearFileProviderCache() {
        runCatching {
            val cacheField = FileProvider::class.java.getDeclaredField("sCache")
            cacheField.isAccessible = true
            (cacheField.get(null) as? MutableMap<*, *>)?.clear()
        }
    }

    @Test
    fun resolveApkContentUri_usesFileProviderForInternalUpdatesApk() {
        val updatesDir = File(context.filesDir, "updates").apply { mkdirs() }
        val apkFile = File(updatesDir, "VexoraTV-v1.4.6.apk").apply {
            writeBytes(ByteArray(2048) { 0x50 })
        }

        val uri = AppUpdateInstaller.resolveApkContentUri(context, apkFile.absolutePath)
        assertNotNull(uri)
        assertEquals("content", uri?.scheme)
        assertEquals("${context.packageName}.fileprovider", uri?.authority)
        assertTrue(uri.toString().contains("VexoraTV-v1.4.6.apk"))

        apkFile.delete()
    }

    @Test
    fun buildInstallIntent_targetsPackageArchiveWithReadGrant() {
        val updatesDir = File(context.filesDir, "updates").apply { mkdirs() }
        val apkFile = File(updatesDir, "VexoraTV-v1.4.6.apk").apply {
            writeBytes(ByteArray(2048) { 0x50 })
        }

        val intent = AppUpdateInstaller.buildInstallIntent(context, apkFile.absolutePath)
        assertNotNull(intent)
        assertEquals(AppUpdateInstaller.APK_MIME_TYPE, intent?.type)
        assertTrue((intent?.flags ?: 0) and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertTrue((intent?.flags ?: 0) and Intent.FLAG_ACTIVITY_NEW_TASK != 0)

        apkFile.delete()
    }

    @Test
    fun launchInstaller_returnsFileMissingWhenApkAbsent_andUnknownSourcesPromptWhenDenied() {
        val missingResult = AppUpdateInstaller.launchInstaller(context, "/nonexistent/missing.apk")
        assertTrue(missingResult is ApkInstallLaunchResult.FileMissing)

        val updatesDir = File(context.filesDir, "updates").apply { mkdirs() }
        val apkFile = File(updatesDir, "VexoraTV-v1.4.6.apk").apply {
            writeBytes(ByteArray(2048) { 0x50 })
        }

        val shadowPm = Shadows.shadowOf(context.packageManager)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            shadowPm.setCanRequestPackageInstalls(false)
            val deniedResult = AppUpdateInstaller.launchInstaller(context, apkFile.absolutePath)
            assertTrue(deniedResult is ApkInstallLaunchResult.NeedsUnknownSourcesPermission)
            val permIntent = (deniedResult as ApkInstallLaunchResult.NeedsUnknownSourcesPermission).settingsIntent
            assertTrue(
                permIntent.action == Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES ||
                    permIntent.action == Settings.ACTION_APPLICATION_DETAILS_SETTINGS
            )
        }

        shadowPm.setCanRequestPackageInstalls(true)
        assertNull(AppUpdateInstaller.resolveApkContentUri(context, ""))

        apkFile.delete()
    }
}
