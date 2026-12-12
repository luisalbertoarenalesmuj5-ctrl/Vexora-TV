package com.example.data.remote

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File

sealed interface ApkInstallLaunchResult {
    data object LaunchedInstaller : ApkInstallLaunchResult
    data class NeedsUnknownSourcesPermission(val settingsIntent: Intent) : ApkInstallLaunchResult
    data object FileMissing : ApkInstallLaunchResult
    data class Error(val message: String) : ApkInstallLaunchResult
}

object AppUpdateInstaller {

    const val APK_MIME_TYPE = "application/vnd.android.package-archive"

    fun canRequestPackageInstalls(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return true
        return runCatching { context.packageManager.canRequestPackageInstalls() }.getOrDefault(false)
    }

    fun buildUnknownSourcesIntent(context: Context): Intent {
        val packageUri = Uri.parse("package:${context.packageName}")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manageIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, packageUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (manageIntent.resolveActivity(context.packageManager) != null) {
                return manageIntent
            }
        }
        return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun resolveApkContentUri(context: Context, localFilePath: String): Uri? {
        if (localFilePath.isBlank()) return null
        if (localFilePath.startsWith("content://")) {
            return runCatching { Uri.parse(localFilePath) }.getOrNull()
        }
        val file = File(localFilePath)
        if (!file.exists() || file.length() <= 1024L) return null
        return runCatching {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    fun buildInstallIntent(context: Context, localFilePath: String): Intent? {
        val contentUri = resolveApkContentUri(context, localFilePath) ?: return null
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(contentUri, APK_MIME_TYPE)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
        }
        if (viewIntent.resolveActivity(context.packageManager) != null) {
            return viewIntent
        }

        val installPackageIntent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
            setDataAndType(contentUri, APK_MIME_TYPE)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
        }
        return if (installPackageIntent.resolveActivity(context.packageManager) != null) {
            installPackageIntent
        } else {
            viewIntent
        }
    }

    fun launchInstaller(context: Context, localFilePath: String): ApkInstallLaunchResult {
        val contentUri = resolveApkContentUri(context, localFilePath)
            ?: return ApkInstallLaunchResult.FileMissing

        if (!canRequestPackageInstalls(context)) {
            return ApkInstallLaunchResult.NeedsUnknownSourcesPermission(
                settingsIntent = buildUnknownSourcesIntent(context)
            )
        }

        val installIntent = buildInstallIntent(context, localFilePath)?.apply {
            if (data == null) setDataAndType(contentUri, APK_MIME_TYPE)
        } ?: return ApkInstallLaunchResult.FileMissing

        return runCatching {
            context.startActivity(installIntent)
            ApkInstallLaunchResult.LaunchedInstaller
        }.getOrElse { err ->
            ApkInstallLaunchResult.Error(
                err.localizedMessage ?: "No se pudo abrir el instalador automático de Android."
            )
        }
    }
}
