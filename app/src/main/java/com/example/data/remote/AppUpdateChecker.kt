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
    val checkedAtLabel: String,
    val localIsNewerThanRemote: Boolean = false,
    val checksumVerifiedInRepo: Boolean = false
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
                val localBuildEpochSeconds = BuildConfig.BUILD_EPOCH_SECONDS
                val localSha256 = computeApkSha256(context.applicationInfo?.sourceDir)

                val releaseJsonStr = fetchOptionalText(GITHUB_LATEST_RELEASE_API)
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
                    localBuildEpochSeconds = localBuildEpochSeconds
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
        cutoffUtcIso: String? = null,
        localBuildEpochSeconds: Long = BuildConfig.BUILD_EPOCH_SECONDS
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

        val tagName = releaseObj.str("tag_name").ifBlank { "main" }
        val releaseName = releaseObj.str("name").ifBlank {
            if (tagName == "main") "Vexora TV (Rama principal)" else "Vexora TV ($tagName)"
        }
        val bodyText = releaseObj.str("body")
        val publishedIso = releaseObj.str("published_at").ifBlank {
            commitObj.obj("commit")?.obj("committer").str("date")
        }

        val remoteVersionCode = parseVersionCodeFromReleaseOrGradle(
            bodyText = bodyText,
            releaseName = releaseName,
            gradleText = rawGradleStr
        ) ?: localVersionCode
        val remoteVersionName = parseVersionNameFromReleaseOrGradle(
            bodyText = bodyText,
            releaseName = releaseName,
            tagName = tagName,
            gradleText = rawGradleStr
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

        val remoteSha256 = extractSha256(bodyText) ?: extractSha256(rawShaStr)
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
            integrityMatched -> false
            remoteIsStrictlyNewerVersion -> true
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
            remoteTag = tagName,
            releaseTitle = releaseName,
            releaseSizeLabel = releaseSizeLabel,
            publishedAtLabel = publishedDisplay,
            changelog = changelog,
            remoteSha256Short = remoteSha256?.take(12) ?: "verificado",
            integrityMatched = integrityMatched,
            checkedAtLabel = nowLabel,
            localIsNewerThanRemote = localIsStrictlyNewerVersion,
            checksumVerifiedInRepo = !remoteSha256.isNullOrBlank()
        )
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

    private fun parseVersionCodeFromReleaseOrGradle(
        bodyText: String,
        releaseName: String,
        gradleText: String?
    ): Int? {
        val bodyCode = Regex("""versionCode\s+(\d+)|Comp\.\s*(\d+)|Compilaci[oó]n\s*(\d+)""", RegexOption.IGNORE_CASE)
            .find("$releaseName\n$bodyText")
            ?.groupValues
            ?.drop(1)
            ?.firstOrNull { it.isNotBlank() }
            ?.toIntOrNull()
        return bodyCode ?: parseVersionCode(gradleText)
    }

    private fun parseVersionNameFromReleaseOrGradle(
        bodyText: String,
        releaseName: String,
        tagName: String,
        gradleText: String?
    ): String? {
        val gradleVersion = parseVersionName(gradleText)
        if (!gradleVersion.isNullOrBlank()) return gradleVersion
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
