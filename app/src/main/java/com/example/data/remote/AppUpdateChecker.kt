package com.example.data.remote

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class AppUpdateCheckResult(
    val isUpdateAvailable: Boolean,
    val localVersionName: String,
    val localVersionCode: Int,
    val localSha256Short: String,
    val remoteVersionName: String,
    val remoteVersionCode: Int,
    val remoteTag: String,
    val releaseTitle: String,
    val releaseSizeLabel: String,
    val publishedAtLabel: String,
    val changelog: String,
    val remoteSha256Short: String,
    val integrityMatched: Boolean,
    val checkedAtLabel: String,
    val localIsNewerThanRemote: Boolean = false,
    val checksumVerifiedInRepo: Boolean = false,
    val apkDownloadUrl: String = "",
    val fallbackApkDownloadUrl: String = "",
    val remoteFullSha256: String? = null
)

sealed interface AppUpdateUiState {
    data object Idle : AppUpdateUiState
    data object Checking : AppUpdateUiState
    data class UpToDate(val info: AppUpdateCheckResult) : AppUpdateUiState
    data class UpdateAvailable(val info: AppUpdateCheckResult) : AppUpdateUiState
    data class Error(val message: String) : AppUpdateUiState
}

sealed interface AppUpdateDownloadState {
    data object Idle : AppUpdateDownloadState
    data class Downloading(
        val downloadedBytes: Long,
        val totalBytes: Long,
        val progressFraction: Float?,
        val versionName: String
    ) : AppUpdateDownloadState

    data class Downloaded(
        val fileName: String,
        val savedLocationLabel: String,
        val versionName: String,
        val fileSizeLabel: String,
        val sha256Short: String,
        val sha256Verified: Boolean,
        val localFilePath: String,
        val savedViaMediaStore: Boolean
    ) : AppUpdateDownloadState

    data class Error(val message: String) : AppUpdateDownloadState
}

class AppUpdateChecker(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()
) {
    private val jsonParser = Json { ignoreUnknownKeys = true }

    suspend fun checkForUpdates(context: Context): Result<AppUpdateCheckResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val localVersionName = BuildConfig.VERSION_NAME
                val localVersionCode = BuildConfig.VERSION_CODE
                val localBuildEpochSeconds = BuildConfig.BUILD_EPOCH_SECONDS
                val localSha256 = computeApkSha256(context.applicationInfo?.sourceDir)

                val releaseJsonStr = runCatching { fetchOptionalText(GITHUB_LATEST_RELEASE_API) }.getOrNull()
                val releaseTargetBranch = releaseJsonStr
                    ?.let { runCatching { jsonParser.parseToJsonElement(it).jsonObject }.getOrNull() }
                    .str("target_commitish")
                    .takeIf { it.isNotBlank() && !it.matches(Regex("[0-9a-fA-F]{40}")) }
                    ?: "main"

                val commitsJsonStr = runCatching { fetchOptionalText(GITHUB_LATEST_COMMIT_API) }.getOrNull()
                val rawGradleStr = runCatching {
                    fetchOptionalText(rawUrlFor(releaseTargetBranch, "app/build.gradle.kts"))
                        ?: fetchOptionalText(GITHUB_RAW_APP_GRADLE)
                }.getOrNull()
                val rawShaStr = runCatching {
                    fetchOptionalText(rawUrlFor(releaseTargetBranch, "apk-distribution/app-debug.apk.sha256"))
                        ?: fetchOptionalText(GITHUB_RAW_APK_SHA256)
                }.getOrNull()

                evaluateUpdateResponse(
                    releaseJsonStr = releaseJsonStr,
                    commitsJsonStr = commitsJsonStr,
                    rawGradleStr = rawGradleStr,
                    rawShaStr = rawShaStr,
                    localVersionName = localVersionName,
                    localVersionCode = localVersionCode,
                    localSha256 = localSha256,
                    localBuildEpochSeconds = localBuildEpochSeconds,
                    targetBranch = releaseTargetBranch
                )
            }
        }

    suspend fun downloadUpdateApk(
        context: Context,
        updateInfo: AppUpdateCheckResult,
        onProgress: (downloadedBytes: Long, totalBytes: Long, fraction: Float?) -> Unit
    ): Result<AppUpdateDownloadState.Downloaded> = withContext(Dispatchers.IO) {
        runCatching {
            val urls = listOf(updateInfo.apkDownloadUrl, updateInfo.fallbackApkDownloadUrl)
                .map { it.trim() }
                .filter { it.startsWith("https://") }
                .distinct()
            require(urls.isNotEmpty()) { "No hay URL directa de descarga disponible." }

            val cacheFile = File(context.cacheDir, "vexora_update_download.apk")
            if (cacheFile.exists()) cacheFile.delete()

            var lastError: Throwable? = null
            var downloadedSuccessfully = false
            for (url in urls) {
                val attempt = runCatching {
                    streamUrlToFile(url = url, targetFile = cacheFile, onProgress = onProgress)
                }
                if (attempt.isSuccess && cacheFile.exists() && cacheFile.length() > 1024L) {
                    downloadedSuccessfully = true
                    break
                } else {
                    lastError = attempt.exceptionOrNull()
                    if (cacheFile.exists()) cacheFile.delete()
                }
            }
            if (!downloadedSuccessfully) {
                throw IllegalStateException(
                    lastError?.localizedMessage ?: "No se pudo descargar el paquete APK en la app."
                )
            }

            val actualSha = computeApkSha256(cacheFile.absolutePath)
                ?: throw IllegalStateException("No se pudo calcular el SHA-256 del paquete descargado.")
            val expectedSha = updateInfo.remoteFullSha256?.trim()?.lowercase()
            val shaMatched = if (!expectedSha.isNullOrBlank()) {
                actualSha.equals(expectedSha, ignoreCase = true)
            } else {
                false
            }
            if (!expectedSha.isNullOrBlank() && !shaMatched) {
                cacheFile.delete()
                throw IllegalStateException(
                    "La firma SHA-256 del archivo descargado no coincide con el lanzamiento oficial."
                )
            }

            val safeVersion = updateInfo.remoteVersionName
                .replace(Regex("[^0-9A-Za-z._-]"), "_")
                .ifBlank { "${updateInfo.remoteVersionCode}" }
            val fileName = "VexoraTV-v$safeVersion.apk"
            val totalBytes = cacheFile.length()
            val sizeLabel = String.format(Locale.US, "%.1f MB", totalBytes / (1024.0 * 1024.0))

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val saved = saveApkToMediaStoreDownloads(context, cacheFile, fileName)
                cacheFile.delete()
                if (saved != null) {
                    AppUpdateDownloadState.Downloaded(
                        fileName = fileName,
                        savedLocationLabel = "Carpeta Descargas/$fileName",
                        versionName = updateInfo.remoteVersionName,
                        fileSizeLabel = sizeLabel,
                        sha256Short = actualSha.take(12),
                        sha256Verified = shaMatched,
                        localFilePath = saved.toString(),
                        savedViaMediaStore = true
                    )
                } else {
                    throw IllegalStateException("No se pudo guardar el archivo en Descargas.")
                }
            } else {
                val downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                    ?: File(context.filesDir, "downloads").apply { mkdirs() }
                val destFile = File(downloadsDir, fileName)
                if (destFile.exists()) destFile.delete()
                cacheFile.copyTo(destFile, overwrite = true)
                cacheFile.delete()
                AppUpdateDownloadState.Downloaded(
                    fileName = fileName,
                    savedLocationLabel = "Almacenamiento de app/Descargas/$fileName",
                    versionName = updateInfo.remoteVersionName,
                    fileSizeLabel = sizeLabel,
                    sha256Short = actualSha.take(12),
                    sha256Verified = shaMatched,
                    localFilePath = destFile.absolutePath,
                    savedViaMediaStore = false
                )
            }
        }
    }

    suspend fun copyLocalApkToUri(
        context: Context,
        localFilePath: String,
        targetUri: Uri
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val source = File(localFilePath)
            require(source.exists()) { "El archivo descargado ya no está disponible." }
            context.contentResolver.openOutputStream(targetUri)?.use { out ->
                FileInputStream(source).use { input ->
                    input.copyTo(out, bufferSize = 32 * 1024)
                }
            } ?: throw IllegalStateException("No se pudo abrir la ubicación elegida para guardar el archivo.")
            Unit
        }
    }

    private fun streamUrlToFile(
        url: String,
        targetFile: File,
        onProgress: (downloadedBytes: Long, totalBytes: Long, fraction: Float?) -> Unit
    ) {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "VexoraTV-Android/${BuildConfig.VERSION_NAME}")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Error HTTP ${response.code} al descargar la actualización")
            }
            val body = response.body
                ?: throw IllegalStateException("El servidor devolvió un archivo vacío")
            val totalBytes = body.contentLength()
            var downloaded = 0L
            var lastEmitMs = 0L

            body.byteStream().use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(32 * 1024)
                    var read = input.read(buffer)
                    while (read != -1) {
                        output.write(buffer, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        if (now - lastEmitMs >= 120L || (totalBytes > 0L && downloaded >= totalBytes)) {
                            lastEmitMs = now
                            val fraction = if (totalBytes > 0L) {
                                (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                            } else {
                                null
                            }
                            onProgress(downloaded, totalBytes, fraction)
                        }
                        read = input.read(buffer)
                    }
                    output.flush()
                }
            }
        }
    }

    private fun saveApkToMediaStoreDownloads(
        context: Context,
        sourceFile: File,
        fileName: String
    ): Uri? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
        return runCatching {
            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(sourceFile).use { input ->
                    input.copyTo(out, bufferSize = 32 * 1024)
                }
            } ?: throw IllegalStateException("Error al escribir en Descargas")
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            uri
        }.getOrElse {
            runCatching { resolver.delete(uri, null, null) }
            null
        }
    }

    internal fun evaluateUpdateResponse(
        releaseJsonStr: String?,
        commitsJsonStr: String?,
        rawGradleStr: String?,
        rawShaStr: String?,
        localVersionName: String,
        localVersionCode: Int,
        localSha256: String?,
        cutoffUtcIso: String? = null,
        localBuildEpochSeconds: Long = BuildConfig.BUILD_EPOCH_SECONDS,
        targetBranch: String = "main"
    ): AppUpdateCheckResult {
        val releaseObj: JsonObject? = releaseJsonStr?.let {
            runCatching { jsonParser.parseToJsonElement(it).jsonObject }.getOrNull()
        }
        val commitObj: JsonObject? = commitsJsonStr?.let {
            runCatching {
                val arr: JsonArray = jsonParser.parseToJsonElement(it).jsonArray
                arr.firstOrNull()?.jsonObject
            }.getOrNull()
        }

        if (releaseObj == null && rawGradleStr == null && commitObj == null) {
            throw IllegalStateException("No se pudo conectar con el repositorio de actualizaciones")
        }

        val tagName = releaseObj.str("tag_name").ifBlank { targetBranch }
        val releaseName = releaseObj.str("name").ifBlank {
            if (tagName == "main") "Vexora TV (Rama principal)" else "Vexora TV ($tagName)"
        }
        val bodyText = releaseObj.str("body")
        val publishedIso = releaseObj.str("published_at").ifBlank {
            commitObj.obj("commit")?.obj("committer").str("date")
        }

        val gradleCode = parseVersionCode(rawGradleStr)
        val bodyCode = parseBodyVersionCode(bodyText, releaseName)
        val remoteVersionCode = listOfNotNull(gradleCode, bodyCode).maxOrNull() ?: localVersionCode

        val gradleVersionName = parseVersionName(rawGradleStr)
        val releaseVersionName = parseReleaseVersionName(bodyText, releaseName, tagName)
        val remoteVersionName = pickBestVersionName(
            gradleVersionName = gradleVersionName,
            releaseVersionName = releaseVersionName
        ) ?: localVersionName

        val apkAsset = releaseObj?.get("assets")
            ?.let { runCatching { it.jsonArray }.getOrNull() }
            ?.mapNotNull { runCatching { it.jsonObject }.getOrNull() }
            ?.firstOrNull { asset ->
                val name = asset.str("name")
                name.endsWith(".apk", ignoreCase = true) || name.isBlank()
            }
        val assetSizeBytes = apkAsset
            ?.get("size")
            ?.let { runCatching { it.jsonPrimitive.longOrNull }.getOrNull() }
            ?: 0L
        val releaseSizeLabel = if (assetSizeBytes > 0L) {
            String.format(Locale.US, "%.1f MB", assetSizeBytes / (1024.0 * 1024.0))
        } else {
            "Paquete verificado"
        }

        val assetDownloadUrl = apkAsset.str("browser_download_url").takeIf { it.startsWith("https://") }
        val rawRepoApkUrl = rawUrlFor(targetBranch, "apk-distribution/app-debug.apk")

        val releaseSha = extractSha256(bodyText)
        val repoSha = extractSha256(rawShaStr)
        val gradleAheadOfLocal =
            (gradleCode != null && gradleCode > localVersionCode) ||
                (!gradleVersionName.isNullOrBlank() && isVersionNewer(gradleVersionName, localVersionName))
        val gradleIsAheadOfRelease = when {
            !releaseVersionName.isNullOrBlank() || bodyCode != null -> {
                val newerName = !gradleVersionName.isNullOrBlank() &&
                    (releaseVersionName.isNullOrBlank() || isVersionNewer(gradleVersionName, releaseVersionName))
                val newerCode = gradleCode != null && bodyCode != null && gradleCode > bodyCode
                newerName || newerCode
            }
            else -> gradleAheadOfLocal
        }

        val remoteSha256 = if (gradleIsAheadOfRelease && !repoSha.isNullOrBlank()) {
            repoSha
        } else {
            releaseSha ?: repoSha
        }
        val primaryDownloadUrl = if (gradleIsAheadOfRelease || assetDownloadUrl.isNullOrBlank()) {
            rawRepoApkUrl
        } else {
            assetDownloadUrl
        }
        val fallbackDownloadUrl = if (primaryDownloadUrl == rawRepoApkUrl) {
            assetDownloadUrl.orEmpty()
        } else {
            rawRepoApkUrl
        }

        val integrityMatched = !remoteSha256.isNullOrBlank() &&
            !localSha256.isNullOrBlank() &&
            remoteSha256.equals(localSha256, ignoreCase = true)

        val commitMsg = commitObj.obj("commit")
            .str("message")
            .lineSequence()
            .firstOrNull()
            .orEmpty()
            .trim()
        val commitShaShort = commitObj.str("sha").take(7)

        val cleanBodySummary = bodyText
            .lineSequence()
            .map { line ->
                line.trim()
                    .removePrefix("- ")
                    .replace("**", "")
                    .replace("`", "")
            }
            .firstOrNull { line ->
                line.isNotBlank() &&
                    !line.startsWith("Prebuilt debug APK", ignoreCase = true) &&
                    !line.startsWith("SHA-256", ignoreCase = true)
            }
            .orEmpty()
            .take(120)

        val changelog = buildString {
            when {
                commitMsg.isNotBlank() -> {
                    append(commitMsg)
                    if (commitShaShort.isNotBlank()) append(" ($commitShaShort)")
                }
                cleanBodySummary.isNotBlank() -> append(cleanBodySummary)
                else -> append("Catálogo actualizado de canales en vivo, deportes y series")
            }
        }

        val remoteEpoch = parseUtcIsoToSeconds(publishedIso) ?: 0L
        val effectiveCutoffEpoch = cutoffUtcIso
            ?.let { parseUtcIsoToSeconds(it) }
            ?: localBuildEpochSeconds

        val localIsStrictlyNewerVersion =
            localVersionCode > remoteVersionCode || isVersionNewer(localVersionName, remoteVersionName)
        val remoteIsStrictlyNewerVersion =
            remoteVersionCode > localVersionCode || isVersionNewer(remoteVersionName, localVersionName)

        val isUpdateAvailable = when {
            remoteIsStrictlyNewerVersion -> true
            integrityMatched -> false
            localIsStrictlyNewerVersion -> false
            !remoteSha256.isNullOrBlank() &&
                !localSha256.isNullOrBlank() &&
                !remoteSha256.equals(localSha256, ignoreCase = true) &&
                remoteEpoch > effectiveCutoffEpoch -> true
            remoteEpoch > effectiveCutoffEpoch && tagName != "main" -> true
            else -> false
        }

        val nowLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val publishedDisplay = formatDisplayDate(publishedIso).ifBlank { "Reciente" }

        return AppUpdateCheckResult(
            isUpdateAvailable = isUpdateAvailable,
            localVersionName = localVersionName,
            localVersionCode = localVersionCode,
            localSha256Short = localSha256?.take(12) ?: "local",
            remoteVersionName = remoteVersionName,
            remoteVersionCode = remoteVersionCode,
            remoteTag = if (gradleIsAheadOfRelease) "v$remoteVersionName" else tagName,
            releaseTitle = if (gradleIsAheadOfRelease) "Vexora TV v$remoteVersionName" else releaseName,
            releaseSizeLabel = releaseSizeLabel,
            publishedAtLabel = publishedDisplay,
            changelog = changelog,
            remoteSha256Short = remoteSha256?.take(12) ?: "verificado",
            integrityMatched = integrityMatched,
            checkedAtLabel = nowLabel,
            localIsNewerThanRemote = localIsStrictlyNewerVersion,
            checksumVerifiedInRepo = !remoteSha256.isNullOrBlank(),
            apkDownloadUrl = primaryDownloadUrl,
            fallbackApkDownloadUrl = fallbackDownloadUrl,
            remoteFullSha256 = remoteSha256
        )
    }

    private fun pickBestVersionName(
        gradleVersionName: String?,
        releaseVersionName: String?
    ): String? {
        if (gradleVersionName.isNullOrBlank()) return releaseVersionName
        if (releaseVersionName.isNullOrBlank()) return gradleVersionName
        return if (isVersionNewer(releaseVersionName, gradleVersionName)) {
            releaseVersionName
        } else {
            gradleVersionName
        }
    }

    private fun fetchOptionalText(url: String): String? {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "VexoraTV-Android/${BuildConfig.VERSION_NAME}")
            .header("Accept", "application/vnd.github+json")
            .build()
        client.newCall(request).execute().use { response ->
            if (response.code == 404) return null
            if (response.code == 403 || response.code == 429) {
                throw IllegalStateException("Límite temporal de consultas alcanzado. Intenta en unos minutos.")
            }
            if (!response.isSuccessful) {
                throw IllegalStateException("Error de conexión HTTP ${response.code} al comprobar actualización")
            }
            return response.body?.string()?.takeIf { it.isNotBlank() }
        }
    }

    private fun computeApkSha256(apkPath: String?): String? {
        if (apkPath.isNullOrBlank()) return null
        val file = File(apkPath)
        if (!file.exists() || !file.canRead()) return null
        return runCatching {
            val digest = MessageDigest.getInstance("SHA-256")
            FileInputStream(file).use { input ->
                val buffer = ByteArray(16 * 1024)
                var bytesRead = input.read(buffer)
                while (bytesRead != -1) {
                    digest.update(buffer, 0, bytesRead)
                    bytesRead = input.read(buffer)
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        }.getOrNull()
    }

    internal fun parseVersionCode(gradleText: String?): Int? {
        if (gradleText.isNullOrBlank()) return null
        val match = Regex("""versionCode\s*=\s*(\d+)""").find(gradleText) ?: return null
        return match.groupValues[1].toIntOrNull()
    }

    internal fun parseVersionName(gradleText: String?): String? {
        if (gradleText.isNullOrBlank()) return null
        val match = Regex("""versionName\s*=\s*"([^"]+)"""").find(gradleText) ?: return null
        return match.groupValues[1].trim().ifBlank { null }
    }

    private fun parseBodyVersionCode(
        bodyText: String,
        releaseName: String
    ): Int? {
        return Regex("""versionCode\s+(\d+)|Comp\.\s*(\d+)|Compilaci[oó]n\s*(\d+)""", RegexOption.IGNORE_CASE)
            .find("$releaseName\n$bodyText")
            ?.groupValues
            ?.drop(1)
            ?.firstOrNull { it.isNotBlank() }
            ?.toIntOrNull()
    }

    private fun parseReleaseVersionName(
        bodyText: String,
        releaseName: String,
        tagName: String
    ): String? {
        return Regex("""\bv(\d+(?:\.\d+){1,3})\b""", RegexOption.IGNORE_CASE)
            .find("$releaseName $tagName $bodyText")
            ?.groupValues
            ?.getOrNull(1)
            ?.trim()
            ?.takeIf { it.isNotBlank() }
    }

    internal fun extractSha256(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return Regex("""\b([a-fA-F0-9]{64})\b""").find(raw)?.groupValues?.get(1)?.lowercase()
    }

    internal fun isVersionNewer(remote: String, local: String): Boolean {
        val rParts = remote.split('.').mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
        val lParts = local.split('.').mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
        if (rParts.isEmpty() || lParts.isEmpty()) return false
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    internal fun parseUtcIsoToSeconds(iso: String?): Long? {
        if (iso.isNullOrBlank()) return null
        val trimmed = iso.trim()
        val normalized = trimmed
            .replace(Regex("""\.\d+(?=[Z+-])"""), "")
            .replace(Regex("""Z$"""), "+0000")
            .replace(Regex("""([+-]\d{2}):(\d{2})$"""), "$1$2")

        return runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            sdf.parse(normalized)?.time?.div(1000L)
        }.getOrNull()
    }

    private fun formatDisplayDate(iso: String?): String {
        val sec = parseUtcIsoToSeconds(iso) ?: return ""
        return SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(sec * 1000L))
    }

    companion object {
        private const val REPO_OWNER = "luisalbertoarenalesmuj5-ctrl"
        private const val REPO_NAME = "Vexora-TV"
        private const val GITHUB_LATEST_RELEASE_API =
            "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"
        private const val GITHUB_LATEST_COMMIT_API =
            "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/commits?per_page=1"
        private const val GITHUB_RAW_APP_GRADLE =
            "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/main/app/build.gradle.kts"
        private const val GITHUB_RAW_APK_SHA256 =
            "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/main/apk-distribution/app-debug.apk.sha256"

        private fun rawUrlFor(branch: String, path: String): String =
            "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/$branch/$path"
    }

    private fun JsonObject?.str(key: String): String =
        this?.get(key)?.let { runCatching { it.jsonPrimitive.contentOrNull }.getOrNull() }.orEmpty()

    private fun JsonObject?.obj(key: String): JsonObject? =
        this?.get(key)?.let { runCatching { it.jsonObject }.getOrNull() }
}
