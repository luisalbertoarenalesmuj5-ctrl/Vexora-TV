package com.example.data.remote

import android.content.Context
import android.content.SharedPreferences
import android.content.res.AssetFileDescriptor
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

object AppUpdatePreferences {

    private const val PREFS_NAME = "vexora_update_prefs"
    private const val KEY_NOTIFIED_UPDATE = "notified_update_key"
    private const val KEY_DOWNLOAD_NOTIFIED_UPDATE = "download_notified_update_key"
    private const val KEY_DOWNLOADED_UPDATE = "downloaded_update_key"
    private const val KEY_DL_FILE_NAME = "dl_file_name"
    private const val KEY_DL_LOCATION_LABEL = "dl_location_label"
    private const val KEY_DL_VERSION_NAME = "dl_version_name"
    private const val KEY_DL_SIZE_LABEL = "dl_size_label"
    private const val KEY_DL_SHA_SHORT = "dl_sha_short"
    private const val KEY_DL_SHA_VERIFIED = "dl_sha_verified"
    private const val KEY_DL_LOCAL_PATH = "dl_local_path"
    private const val KEY_DL_VIA_MEDIASTORE = "dl_via_mediastore"

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Canonical identifier for an update release/version across app restarts.
     * Deliberately excludes volatile fields like timestamps or branch checksum strings.
     */
    fun buildUpdateKey(info: AppUpdateCheckResult): String {
        val cleanVersion = info.remoteVersionName.trim().ifBlank { info.remoteVersionCode.toString() }
        val cleanTag = info.remoteTag.trim().ifBlank { cleanVersion }
        return "${info.remoteVersionCode}|$cleanVersion|$cleanTag"
    }

    fun hasNotifiedAvailable(
        context: Context,
        info: AppUpdateCheckResult,
        existsChecker: (Context, String) -> Boolean = ::isApkLocationPresent
    ): Boolean {
        val updateKey = buildUpdateKey(info)
        val p = prefs(context)
        if (p.getString(KEY_NOTIFIED_UPDATE, null) == updateKey) return true
        return loadValidDownloadedUpdate(context, info, existsChecker) != null
    }

    fun markAvailableNotified(context: Context, info: AppUpdateCheckResult) {
        prefs(context).edit()
            .putString(KEY_NOTIFIED_UPDATE, buildUpdateKey(info))
            .apply()
    }

    fun hasNotifiedDownloaded(context: Context, info: AppUpdateCheckResult): Boolean {
        val updateKey = buildUpdateKey(info)
        return prefs(context).getString(KEY_DOWNLOAD_NOTIFIED_UPDATE, null) == updateKey
    }

    fun markDownloadedNotified(context: Context, info: AppUpdateCheckResult) {
        val updateKey = buildUpdateKey(info)
        prefs(context).edit()
            .putString(KEY_DOWNLOAD_NOTIFIED_UPDATE, updateKey)
            .putString(KEY_NOTIFIED_UPDATE, updateKey)
            .apply()
    }

    fun saveDownloadedUpdate(
        context: Context,
        info: AppUpdateCheckResult,
        downloaded: AppUpdateDownloadState.Downloaded
    ) {
        val updateKey = buildUpdateKey(info)
        prefs(context).edit()
            .putString(KEY_DOWNLOADED_UPDATE, updateKey)
            .putString(KEY_NOTIFIED_UPDATE, updateKey)
            .putString(KEY_DL_FILE_NAME, downloaded.fileName)
            .putString(KEY_DL_LOCATION_LABEL, downloaded.savedLocationLabel)
            .putString(KEY_DL_VERSION_NAME, downloaded.versionName)
            .putString(KEY_DL_SIZE_LABEL, downloaded.fileSizeLabel)
            .putString(KEY_DL_SHA_SHORT, downloaded.sha256Short)
            .putBoolean(KEY_DL_SHA_VERIFIED, downloaded.sha256Verified)
            .putString(KEY_DL_LOCAL_PATH, downloaded.localFilePath)
            .putBoolean(KEY_DL_VIA_MEDIASTORE, downloaded.savedViaMediaStore)
            .apply()
    }

    fun loadValidDownloadedUpdate(
        context: Context,
        info: AppUpdateCheckResult,
        existsChecker: (Context, String) -> Boolean = ::isApkLocationPresent
    ): AppUpdateDownloadState.Downloaded? {
        val p = prefs(context)
        val savedKey = p.getString(KEY_DOWNLOADED_UPDATE, null) ?: return null
        val currentKey = buildUpdateKey(info)
        if (savedKey != currentKey) return null

        val localPath = p.getString(KEY_DL_LOCAL_PATH, null)?.takeIf { it.isNotBlank() } ?: return null
        if (!existsChecker(context.applicationContext, localPath)) {
            clearDownloadedMetadata(p)
            return null
        }

        val fileName = p.getString(KEY_DL_FILE_NAME, null)?.takeIf { it.isNotBlank() }
            ?: "VexoraTV-v${info.remoteVersionName}.apk"
        val savedLocationLabel = p.getString(KEY_DL_LOCATION_LABEL, null)?.takeIf { it.isNotBlank() }
            ?: "Descargas/$fileName"
        val versionName = p.getString(KEY_DL_VERSION_NAME, null)?.takeIf { it.isNotBlank() }
            ?: info.remoteVersionName
        val sizeLabel = p.getString(KEY_DL_SIZE_LABEL, null).orEmpty()
        val shaShort = p.getString(KEY_DL_SHA_SHORT, null).orEmpty()
        val shaVerified = p.getBoolean(KEY_DL_SHA_VERIFIED, false)
        val viaMediaStore = p.getBoolean(KEY_DL_VIA_MEDIASTORE, false)

        return AppUpdateDownloadState.Downloaded(
            fileName = fileName,
            savedLocationLabel = savedLocationLabel,
            versionName = versionName,
            fileSizeLabel = sizeLabel,
            sha256Short = shaShort,
            sha256Verified = shaVerified,
            localFilePath = localPath,
            savedViaMediaStore = viaMediaStore
        )
    }

    fun clearWhenUpToDate(context: Context) {
        val p = prefs(context)
        p.edit()
            .remove(KEY_NOTIFIED_UPDATE)
            .remove(KEY_DOWNLOAD_NOTIFIED_UPDATE)
            .apply()
        clearDownloadedMetadata(p)
    }

    private fun clearDownloadedMetadata(p: SharedPreferences) {
        p.edit()
            .remove(KEY_DOWNLOADED_UPDATE)
            .remove(KEY_DL_FILE_NAME)
            .remove(KEY_DL_LOCATION_LABEL)
            .remove(KEY_DL_VERSION_NAME)
            .remove(KEY_DL_SIZE_LABEL)
            .remove(KEY_DL_SHA_SHORT)
            .remove(KEY_DL_SHA_VERIFIED)
            .remove(KEY_DL_LOCAL_PATH)
            .remove(KEY_DL_VIA_MEDIASTORE)
            .apply()
    }

    fun isApkLocationPresent(context: Context, localPath: String): Boolean {
        if (localPath.isBlank()) return false
        return if (localPath.startsWith("content://")) {
            val uri = runCatching { Uri.parse(localPath) }.getOrNull() ?: return false
            val resolver = context.contentResolver
            val queriedSize = runCatching {
                resolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                    if (!cursor.moveToFirst()) return@use -1L
                    val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (idx >= 0 && !cursor.isNull(idx)) cursor.getLong(idx) else 0L
                }
            }.getOrNull()
            if (queriedSize != null && queriedSize > 1024L) return true
            if (queriedSize == -1L) return false
            runCatching {
                resolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                    afd.length > 1024L || afd.length == AssetFileDescriptor.UNKNOWN_LENGTH
                } ?: false
            }.getOrDefault(false)
        } else {
            val file = File(localPath)
            file.exists() && file.length() > 1024L
        }
    }
}
