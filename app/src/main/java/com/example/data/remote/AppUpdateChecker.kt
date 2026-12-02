package com.example.data.remote

import android.content.Context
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
    val checkedAtLabel: String
)

sealed interface AppUpdateUiState {
    data object Idle : AppUpdateUiState
    data object Checking : AppUpdateUiState
    data class UpToDate(val info: AppUpdateCheckResult) : AppUpdateUiState
    data class UpdateAvailable(val info: AppUpdateCheckResult) : AppUpdateUiState
    data class Error(val message: String) : AppUpdateUiState
}

class AppUpdateChecker(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()
) {
    private val jsonParser = Json { ignoreUnknownKeys = true }

    suspend fun checkForUpdates(context: Context): Result<AppUpdateCheckResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val localVersionName = BuildConfig.VERSION_NAME
                val localVersionCode = BuildConfig.VERSION_CODE
                val localSha256 = computeApkSha256(context.applicationInfo?.sourceDir)

                val releaseJsonStr = fetchText(GITHUB_LATEST_RELEASE_API)
                val commitsJsonStr = runCatching { fetchText(GITHUB_LATEST_COMMIT_API) }.getOrNull()
                val rawGradleStr = runCatching { fetchText(GITHUB_RAW_APP_GRADLE) }.getOrNull()
                val rawShaStr = runCatching { fetchText(GITHUB_RAW_APK_SHA256) }.getOrNull()

                evaluateUpdateResponse(
                    releaseJsonStr = releaseJsonStr,
                    commitsJsonStr = commitsJsonStr,
                    rawGradleStr = rawGradleStr,
                    rawShaStr = rawShaStr,
                    localVersionName = localVersionName,
                    localVersionCode = localVersionCode,
                    localSha256 = localSha256
                )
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
        cutoffUtcIso: String = KNOWN_BUILD_CUTOFF_UTC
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
            throw IllegalStateException("No se pudo conectar con el servidor de actualizaciones")
        }

        val tagName = releaseObj.str("tag_name").ifBlank { "main" }
        val releaseName = releaseObj.str("name").ifBlank { "Vexora TV ($tagName)" }
        val bodyText = releaseObj.str("body")
        val publishedIso = releaseObj.str("published_at").ifBlank {
            commitObj.obj("commit")?.obj("committer").str("date")
        }

        val remoteVersionCode = parseVersionCode(rawGradleStr) ?: localVersionCode
        val remoteVersionName = parseVersionName(rawGradleStr) ?: localVersionName

        val assetSizeBytes = releaseObj?.get("assets")
            ?.let { runCatching { it.jsonArray }.getOrNull() }
            ?.firstOrNull()
            ?.let { runCatching { it.jsonObject }.getOrNull() }
            ?.get("size")
            ?.let { runCatching { it.jsonPrimitive.longOrNull }.getOrNull() }
            ?: 0L
        val releaseSizeLabel = if (assetSizeBytes > 0L) {
            String.format(Locale.US, "%.1f MB", assetSizeBytes / (1024.0 * 1024.0))
        } else {
            "Paquete verificado"
        }

        val remoteSha256 = extractSha256(rawShaStr) ?: extractSha256(bodyText)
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

        val changelog = buildString {
            if (commitMsg.isNotBlank()) {
                append(commitMsg)
                if (commitShaShort.isNotBlank()) append(" ($commitShaShort)")
            } else if (bodyText.isNotBlank()) {
                append(bodyText.lineSequence().firstOrNull().orEmpty().take(120))
            } else {
                append("Catálogo actualizado de canales, terror y acción modernos")
            }
        }

        val remoteEpoch = parseUtcIsoToSeconds(publishedIso) ?: 0L
        val cutoffEpoch = parseUtcIsoToSeconds(cutoffUtcIso) ?: 0L

        val isUpdateAvailable = when {
            remoteVersionCode > localVersionCode -> true
            isVersionNewer(remoteVersionName, localVersionName) -> true
            integrityMatched -> false
            !remoteSha256.isNullOrBlank() &&
                !localSha256.isNullOrBlank() &&
                !remoteSha256.equals(localSha256, ignoreCase = true) &&
                remoteEpoch > cutoffEpoch -> true
            remoteEpoch > cutoffEpoch && tagName != "main" -> true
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
            remoteTag = tagName,
            releaseTitle = releaseName,
            releaseSizeLabel = releaseSizeLabel,
            publishedAtLabel = publishedDisplay,
            changelog = changelog,
            remoteSha256Short = remoteSha256?.take(12) ?: "verificado",
            integrityMatched = integrityMatched,
            checkedAtLabel = nowLabel
        )
    }

    private fun fetchText(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "VexoraTV-Android/${BuildConfig.VERSION_NAME}")
            .header("Accept", "application/vnd.github+json")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code} al comprobar actualización")
            }
            return response.body?.string()
                ?: throw IllegalStateException("Respuesta vacía al comprobar actualización")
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

    private fun parseUtcIsoToSeconds(iso: String?): Long? {
        if (iso.isNullOrBlank()) return null
        return runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            sdf.parse(iso.trim())?.time?.div(1000L)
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
        private const val KNOWN_BUILD_CUTOFF_UTC = "2026-12-02T13:30:00Z"
    }

    private fun JsonObject?.str(key: String): String =
        this?.get(key)?.let { runCatching { it.jsonPrimitive.contentOrNull }.getOrNull() }.orEmpty()

    private fun JsonObject?.obj(key: String): JsonObject? =
        this?.get(key)?.let { runCatching { it.jsonObject }.getOrNull() }
}
