package com.example.data.remote

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.pm.PackageInfoCompat
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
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
    val remoteFullSha256: String? = null,
    val expectedShaAppliesToReleaseAsset: Boolean = true,
    val rawRepoApkDownloadUrl: String = "",
    val repoApkSha256: String? = null,
    val latestCommitSha: String = "",
    val targetBranch: String = "main",
    val isDirectStudioRelease: Boolean = false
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
        .dns(com.example.data.VexoraNetworkTuning.ipv4FirstDns)
        .connectionPool(com.example.data.VexoraNetworkTuning.createWifiConnectionPool(4))
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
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
                val cacheBuster = System.currentTimeMillis()
                var lastErrorMessage: String? = null

                // 1. Fetch all recent releases (includes pre-releases & non-"latest" tags), with Atom fallback
                val releasesListJson = runCatching {
                    fetchOptionalText(GITHUB_RELEASES_LIST_API, noCache = true)
                }.onFailure { lastErrorMessage = it.message }.getOrNull()

                val latestReleaseJson = if (releasesListJson.isNullOrBlank()) {
                    runCatching {
                        fetchOptionalText(GITHUB_LATEST_RELEASE_API, noCache = true)
                    }.onFailure { lastErrorMessage = it.message }.getOrNull()
                } else {
                    null
                }

                val selectedReleaseJson = pickBestReleaseJson(releasesListJson)
                    ?: latestReleaseJson
                    ?: runCatching {
                        fetchOptionalText("$GITHUB_RELEASES_ATOM?cb=$cacheBuster", accept = "application/atom+xml, application/xml, text/xml", noCache = true)
                    }.onFailure { lastErrorMessage = it.message }.getOrNull()
                        ?.let { parseBestAtomReleaseAsJson(it) }

                val selectedReleaseObj = selectedReleaseJson?.let {
                    runCatching { jsonParser.parseToJsonElement(it).jsonObject }.getOrNull()
                }

                // 2. Also inspect recent tags (covers cases where user pushed a tag without a full Release)
                val tagsJsonStr = runCatching {
                    fetchOptionalText(GITHUB_TAGS_API, noCache = true)
                }.getOrNull() ?: runCatching {
                    fetchOptionalText("$GITHUB_TAGS_ATOM?cb=$cacheBuster", accept = "application/atom+xml, application/xml, text/xml", noCache = true)
                }.getOrNull()?.let { parseBestAtomTagAsJsonArray(it) }

                val candidateBranches = buildList {
                    val releaseBranch = selectedReleaseObj
                        .str("target_commitish")
                        .takeIf { it.isNotBlank() && !it.matches(Regex("[0-9a-fA-F]{40}")) }
                    if (!releaseBranch.isNullOrBlank()) add(releaseBranch)
                    add("main")
                    add("master")
                }.distinct()

                // 3. Probe app/build.gradle.kts across candidate branches, using api.github.com raw fallback if raw CDN lags
                var resolvedBranch = candidateBranches.firstOrNull() ?: "main"
                var rawGradleStr: String? = null
                var rawShaStr: String? = null

                for (branch in candidateBranches) {
                    val rawCandidate = runCatching {
                        fetchOptionalText(
                            url = "${rawUrlFor(branch, "app/build.gradle.kts")}?cb=$cacheBuster",
                            noCache = true
                        )
                    }.onFailure { if (lastErrorMessage == null) lastErrorMessage = it.message }.getOrNull()

                    val parsedRawCode = parseVersionCode(rawCandidate)
                    val gradleCandidate = if (rawCandidate.isNullOrBlank() || (parsedRawCode != null && parsedRawCode <= localVersionCode)) {
                        runCatching {
                            fetchOptionalText(
                                url = contentsRawUrlFor(branch, "app/build.gradle.kts"),
                                accept = "application/vnd.github.raw+json",
                                noCache = true
                            )
                        }.getOrNull() ?: rawCandidate
                    } else {
                        rawCandidate
                    }

                    if (!gradleCandidate.isNullOrBlank()) {
                        resolvedBranch = branch
                        rawGradleStr = gradleCandidate
                        rawShaStr = runCatching {
                            fetchOptionalText(
                                url = "${rawUrlFor(branch, "apk-distribution/app-debug.apk.sha256")}?cb=$cacheBuster",
                                noCache = true
                            )
                        }.getOrNull() ?: runCatching {
                            fetchOptionalText(
                                url = contentsRawUrlFor(branch, "apk-distribution/app-debug.apk.sha256"),
                                accept = "application/vnd.github.raw+json",
                                noCache = true
                            )
                        }.getOrNull()
                        break
                    }
                }

                val commitsJsonStr = runCatching {
                    fetchOptionalText("$GITHUB_LATEST_COMMIT_API&sha=$resolvedBranch", noCache = true)
                }.getOrNull() ?: runCatching {
                    fetchOptionalText("$GITHUB_COMMITS_ATOM_PREFIX/$resolvedBranch.atom?cb=$cacheBuster", accept = "application/atom+xml, application/xml", noCache = true)
                }.getOrNull()?.let { parseLatestAtomCommitAsJsonArray(it) }

                if (selectedReleaseJson == null && rawGradleStr == null && commitsJsonStr == null && tagsJsonStr == null) {
                    throw IllegalStateException(
                        lastErrorMessage ?: "No se pudo conectar con GitHub. Verifica tu internet e intenta nuevamente."
                    )
                }

                evaluateUpdateResponse(
                    releaseJsonStr = selectedReleaseJson,
                    commitsJsonStr = commitsJsonStr,
                    rawGradleStr = rawGradleStr,
                    rawShaStr = rawShaStr,
                    localVersionName = localVersionName,
                    localVersionCode = localVersionCode,
                    localSha256 = localSha256,
                    localBuildEpochSeconds = localBuildEpochSeconds,
                    targetBranch = resolvedBranch,
                    tagsJsonStr = tagsJsonStr
                )
            }
        }

    internal fun buildDownloadCandidateUrls(
        updateInfo: AppUpdateCheckResult,
        cacheBuster: Long = System.currentTimeMillis()
    ): List<String> {
        if (updateInfo.isDirectStudioRelease) {
            return listOf(updateInfo.apkDownloadUrl.trim())
                .filter { it.startsWith("https://", ignoreCase = true) && !it.contains(" ") }
                .distinct()
        }
        val branch = updateInfo.targetBranch.ifBlank { "main" }
        val commitSha = updateInfo.latestCommitSha.trim()
        val rawRepoUrl = updateInfo.rawRepoApkDownloadUrl.ifBlank {
            rawUrlFor(branch, "apk-distribution/app-debug.apk")
        }
        val commitRawUrl = commitSha.takeIf { it.length >= 7 }?.let {
            rawUrlFor(it, "apk-distribution/app-debug.apk")
        }
        val commitWebRawUrl = commitSha.takeIf { it.length >= 7 }?.let {
            "https://github.com/$REPO_OWNER/$REPO_NAME/raw/$it/apk-distribution/app-debug.apk"
        }
        val primaryIsBranchRaw = updateInfo.apkDownloadUrl.contains("raw.githubusercontent.com")

        return buildList {
            if (!primaryIsBranchRaw && updateInfo.apkDownloadUrl.isNotBlank()) {
                add(updateInfo.apkDownloadUrl)
            }
            if (commitRawUrl != null) add(commitRawUrl)
            if (commitWebRawUrl != null) add(commitWebRawUrl)
            if (primaryIsBranchRaw) {
                add(withCacheBuster(rawRepoUrl, cacheBuster))
            }
            add("https://github.com/$REPO_OWNER/$REPO_NAME/releases/latest/download/app-debug.apk")
            if (updateInfo.fallbackApkDownloadUrl.isNotBlank()) {
                add(
                    if (updateInfo.fallbackApkDownloadUrl.contains("raw.githubusercontent.com")) {
                        withCacheBuster(updateInfo.fallbackApkDownloadUrl, cacheBuster)
                    } else {
                        updateInfo.fallbackApkDownloadUrl
                    }
                )
            }
            if (updateInfo.remoteTag.isNotBlank() &&
                updateInfo.remoteTag != "main" &&
                updateInfo.remoteTag != "master"
            ) {
                add("https://github.com/$REPO_OWNER/$REPO_NAME/releases/download/${updateInfo.remoteTag}/app-debug.apk")
            }
            add(withCacheBuster(rawRepoUrl, cacheBuster))
            add(withCacheBuster(rawUrlFor("master", "apk-distribution/app-debug.apk"), cacheBuster))
        }
            .map { it.trim() }
            .filter { it.startsWith("https://") }
            .distinct()
    }

    private fun withCacheBuster(url: String, cacheBuster: Long): String {
        if ("?" in url) return url
        return "$url?cb=$cacheBuster"
    }

    suspend fun downloadUpdateApk(
        context: Context,
        updateInfo: AppUpdateCheckResult,
        onProgress: (downloadedBytes: Long, totalBytes: Long, fraction: Float?) -> Unit
    ): Result<AppUpdateDownloadState.Downloaded> = withContext(Dispatchers.IO) {
        runCatching {
            val candidateUrls = buildDownloadCandidateUrls(updateInfo)
            require(candidateUrls.isNotEmpty()) { "No hay URL directa de descarga disponible." }

            val cacheFile = File(context.cacheDir, "vexora_update_download.apk")
            if (cacheFile.exists()) cacheFile.delete()

            var lastError: Throwable? = null
            var staleApkDetected = false
            var verifiedDownloadSha: String? = null
            var verifiedAgainstOfficialSha = false
            var downloadedSuccessfully = false

            for (url in candidateUrls) {
                val attempt = runCatching {
                    streamUrlToFile(url = url, targetFile = cacheFile, onProgress = onProgress)
                }
                if (attempt.isFailure || !cacheFile.exists() || cacheFile.length() <= 1024L || !isValidApkArchive(cacheFile)) {
                    lastError = attempt.exceptionOrNull()
                        ?: IllegalStateException("El enlace no devolvió un archivo APK válido.")
                    if (cacheFile.exists()) cacheFile.delete()
                    continue
                }

                val archiveIssue = inspectArchiveMismatch(
                    context = context,
                    apkFile = cacheFile,
                    expectedVersionCode = updateInfo.remoteVersionCode
                )
                if (archiveIssue != null) {
                    staleApkDetected = true
                    lastError = IllegalStateException(archiveIssue)
                    cacheFile.delete()
                    continue
                }

                val actualSha = computeApkSha256(cacheFile.absolutePath)
                if (actualSha.isNullOrBlank()) {
                    lastError = IllegalStateException("No se pudo verificar la huella SHA-256 del paquete.")
                    cacheFile.delete()
                    continue
                }

                val isRawRepoFile = url.contains("raw.githubusercontent.com") || url.contains("/raw/")
                val isLatestReleaseAlias = url.contains("/releases/latest/download/")
                val expectedShaForThisUrl = when {
                    updateInfo.isDirectStudioRelease -> updateInfo.remoteFullSha256?.takeIf { it.isNotBlank() }
                    isRawRepoFile -> updateInfo.repoApkSha256?.takeIf { it.isNotBlank() }
                    isLatestReleaseAlias -> null
                    updateInfo.expectedShaAppliesToReleaseAsset -> updateInfo.remoteFullSha256?.takeIf { it.isNotBlank() }
                    else -> null
                }

                if (!expectedShaForThisUrl.isNullOrBlank() &&
                    !actualSha.equals(expectedShaForThisUrl, ignoreCase = true)
                ) {
                    lastError = IllegalStateException(
                        "La firma SHA-256 del paquete descargado no coincide con la esperada."
                    )
                    cacheFile.delete()
                    continue
                }

                verifiedDownloadSha = actualSha
                verifiedAgainstOfficialSha = !expectedShaForThisUrl.isNullOrBlank()
                downloadedSuccessfully = true
                break
            }

            if (!downloadedSuccessfully || verifiedDownloadSha.isNullOrBlank()) {
                val friendlyError = if (staleApkDetected) {
                    "GitHub aún está compilando la versión v${updateInfo.remoteVersionName}. Espera 1 o 2 minutos e intenta de nuevo."
                } else {
                    lastError?.localizedMessage ?: "No se pudo descargar el paquete APK en la app."
                }
                throw IllegalStateException(friendlyError)
            }

            val safeVersion = updateInfo.remoteVersionName
                .replace(Regex("[^0-9A-Za-z._-]"), "_")
                .ifBlank { "${updateInfo.remoteVersionCode}" }
            val fileName = "VexoraTV-v$safeVersion.apk"
            val totalBytes = cacheFile.length()
            val sizeLabel = String.format(Locale.US, "%.1f MB", totalBytes / (1024.0 * 1024.0))

            val updatesDir = File(context.filesDir, "updates").apply { mkdirs() }
            updatesDir.listFiles()?.forEach { oldFile ->
                if (oldFile.isFile && oldFile.name.endsWith(".apk", ignoreCase = true)) {
                    runCatching { oldFile.delete() }
                }
            }
            val destFile = File(updatesDir, fileName)
            if (destFile.exists()) destFile.delete()
            if (!cacheFile.renameTo(destFile)) {
                cacheFile.copyTo(destFile, overwrite = true)
                cacheFile.delete()
            }
            AppUpdateDownloadState.Downloaded(
                fileName = fileName,
                savedLocationLabel = "Instalador interno Vexora TV",
                versionName = updateInfo.remoteVersionName,
                fileSizeLabel = sizeLabel,
                sha256Short = verifiedDownloadSha.take(12),
                sha256Verified = verifiedAgainstOfficialSha,
                localFilePath = destFile.absolutePath,
                savedViaMediaStore = false
            )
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

    internal fun pickBestReleaseJson(releasesListJsonStr: String?): String? {
        if (releasesListJsonStr.isNullOrBlank()) return null
        val arr = runCatching { jsonParser.parseToJsonElement(releasesListJsonStr).jsonArray }.getOrNull()
            ?: return null
        val nonDrafts = arr.mapNotNull { runCatching { it.jsonObject }.getOrNull() }
            .filter { obj ->
                obj["draft"]?.let { runCatching { it.jsonPrimitive.booleanOrNull }.getOrNull() } != true
            }
        if (nonDrafts.isEmpty()) return null

        val best = nonDrafts.maxWithOrNull { a, b ->
            compareReleaseObjects(a, b)
        } ?: nonDrafts.first()

        return best.toString()
    }

    private fun compareReleaseObjects(a: JsonObject, b: JsonObject): Int {
        val verA = parseReleaseVersionName(a.str("body"), a.str("name"), a.str("tag_name"))
        val verB = parseReleaseVersionName(b.str("body"), b.str("name"), b.str("tag_name"))
        if (!verA.isNullOrBlank() && !verB.isNullOrBlank() && verA != verB) {
            return when {
                isVersionNewer(verA, verB) -> 1
                isVersionNewer(verB, verA) -> -1
                else -> 0
            }
        }
        if (!verA.isNullOrBlank() && verB.isNullOrBlank()) return 1
        if (verA.isNullOrBlank() && !verB.isNullOrBlank()) return -1

        val codeA = parseBodyVersionCode(a.str("body"), a.str("name")) ?: 0
        val codeB = parseBodyVersionCode(b.str("body"), b.str("name")) ?: 0
        if (codeA != codeB) return codeA.compareTo(codeB)

        val dateA = parseUtcIsoToSeconds(a.str("published_at").ifBlank { a.str("created_at") }) ?: 0L
        val dateB = parseUtcIsoToSeconds(b.str("published_at").ifBlank { b.str("created_at") }) ?: 0L
        if (dateA != dateB) return dateA.compareTo(dateB)

        val buildA = parseTagBuildNumber(a.str("tag_name")) ?: 0
        val buildB = parseTagBuildNumber(b.str("tag_name")) ?: 0
        return buildA.compareTo(buildB)
    }

    private fun parseTagBuildNumber(tagName: String): Int? =
        Regex("""-b(\d+)""", RegexOption.IGNORE_CASE).find(tagName)?.groupValues?.getOrNull(1)?.toIntOrNull()

    internal fun parseBestAtomReleaseAsJson(atomXml: String?): String? {
        if (atomXml.isNullOrBlank()) return null
        val entries = Regex("""<entry>(.*?)</entry>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
            .findAll(atomXml)
            .mapNotNull { match ->
                val entryXml = match.groupValues[1]
                val title = extractXmlTag(entryXml, "title").decodeHtmlEntities()
                val updated = extractXmlTag(entryXml, "updated").trim()
                val linkHref = Regex("""<link[^>]*href="([^"]+)"""", RegexOption.IGNORE_CASE)
                    .find(entryXml)?.groupValues?.getOrNull(1).orEmpty()
                val tagFromLink = linkHref.substringAfterLast("/tag/", "")
                    .substringBefore('?')
                    .trim()
                val content = extractXmlTag(entryXml, "content")
                    .decodeHtmlEntities()
                    .replace(Regex("""<[^>]+>"""), " ")
                    .replace(Regex("""\s+"""), " ")
                    .trim()
                if (tagFromLink.isBlank() && title.isBlank()) {
                    null
                } else {
                    val effectiveTag = tagFromLink.ifBlank { title }
                    buildJsonObject {
                        put("tag_name", JsonPrimitive(effectiveTag))
                        put("name", JsonPrimitive(title.ifBlank { "Vexora TV ($effectiveTag)" }))
                        put("published_at", JsonPrimitive(updated))
                        put("body", JsonPrimitive(content))
                        put(
                            "assets",
                            buildJsonArray {
                                add(
                                    buildJsonObject {
                                        put("name", JsonPrimitive("app-debug.apk"))
                                        put(
                                            "browser_download_url",
                                            JsonPrimitive("https://github.com/$REPO_OWNER/$REPO_NAME/releases/download/$effectiveTag/app-debug.apk")
                                        )
                                    }
                                )
                            }
                        )
                    }
                }
            }
            .toList()

        if (entries.isEmpty()) return null
        return entries.maxWithOrNull { a, b -> compareReleaseObjects(a, b) }?.toString()
    }

    internal fun parseBestAtomTagAsJsonArray(atomXml: String?): String? {
        if (atomXml.isNullOrBlank()) return null
        val tags = Regex("""<entry>(.*?)</entry>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
            .findAll(atomXml)
            .mapNotNull { match ->
                val entryXml = match.groupValues[1]
                val title = extractXmlTag(entryXml, "title").decodeHtmlEntities().trim()
                val linkHref = Regex("""<link[^>]*href="([^"]+)"""", RegexOption.IGNORE_CASE)
                    .find(entryXml)?.groupValues?.getOrNull(1).orEmpty()
                val tagName = title.ifBlank { linkHref.substringAfterLast("/tag/", "").trim() }
                if (tagName.isBlank()) null else buildJsonObject { put("name", JsonPrimitive(tagName)) }
            }
            .toList()
        if (tags.isEmpty()) return null
        return JsonArray(tags).toString()
    }

    internal fun parseLatestAtomCommitAsJsonArray(atomXml: String?): String? {
        if (atomXml.isNullOrBlank()) return null
        val entryXml = Regex("""<entry>(.*?)</entry>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
            .find(atomXml)?.groupValues?.getOrNull(1) ?: return null
        val title = extractXmlTag(entryXml, "title").decodeHtmlEntities().trim()
        val updated = extractXmlTag(entryXml, "updated").trim()
        val idText = extractXmlTag(entryXml, "id").trim()
        val sha = idText.substringAfterLast('/', "").take(40)
        return buildJsonArray {
            add(
                buildJsonObject {
                    put("sha", JsonPrimitive(sha))
                    put(
                        "commit",
                        buildJsonObject {
                            put("message", JsonPrimitive(title))
                            put("committer", buildJsonObject { put("date", JsonPrimitive(updated)) })
                        }
                    )
                }
            )
        }.toString()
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
        targetBranch: String = "main",
        tagsJsonStr: String? = null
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
        val tagCandidate = pickNewestTagCandidate(tagsJsonStr)

        if (releaseObj == null && rawGradleStr == null && commitObj == null && tagCandidate == null) {
            throw IllegalStateException("No se pudo conectar con el repositorio de actualizaciones")
        }

        val releaseTagName = releaseObj.str("tag_name")
        val releaseName = releaseObj.str("name")
        val bodyText = releaseObj.str("body")
        val publishedIso = releaseObj.str("published_at").ifBlank {
            commitObj.obj("commit")?.obj("committer").str("date")
        }

        val gradleCode = parseVersionCode(rawGradleStr)
        val bodyCode = parseBodyVersionCode(bodyText, releaseName)

        val gradleVersionName = parseVersionName(rawGradleStr)
        val releaseVersionName = parseReleaseVersionName(bodyText, releaseName, releaseTagName)
        val tagVersionName = tagCandidate?.second
        val tagIsAheadOfReleaseAndGradle = !tagVersionName.isNullOrBlank() &&
            (releaseVersionName.isNullOrBlank() || isVersionNewer(tagVersionName, releaseVersionName)) &&
            (gradleVersionName.isNullOrBlank() || isVersionNewer(tagVersionName, gradleVersionName))

        val effectiveTagName = when {
            tagIsAheadOfReleaseAndGradle -> tagCandidate.first
            releaseTagName.isNotBlank() -> releaseTagName
            else -> targetBranch
        }
        val effectiveReleaseName = when {
            tagIsAheadOfReleaseAndGradle -> "Vexora TV v$tagVersionName"
            releaseName.isNotBlank() -> releaseName
            effectiveTagName == "main" || effectiveTagName == "master" -> "Vexora TV (Rama principal)"
            else -> "Vexora TV ($effectiveTagName)"
        }

        val bestReleaseOrTagVersion = pickBestVersionName(releaseVersionName, tagVersionName)
        val remoteVersionName = pickBestVersionName(
            gradleVersionName = gradleVersionName,
            releaseVersionName = bestReleaseOrTagVersion
        ) ?: localVersionName

        val baseVersionCode = listOfNotNull(gradleCode, bodyCode).maxOrNull() ?: localVersionCode
        val remoteVersionCode = if (isVersionNewer(remoteVersionName, localVersionName) && baseVersionCode <= localVersionCode) {
            localVersionCode + 1
        } else {
            baseVersionCode
        }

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

        val synthesizedTagAssetUrl = effectiveTagName
            .takeIf { it.isNotBlank() && it != "main" && it != "master" }
            ?.let { "https://github.com/$REPO_OWNER/$REPO_NAME/releases/download/$it/app-debug.apk" }
        val assetDownloadUrl = apkAsset.str("browser_download_url")
            .takeIf { it.startsWith("https://") }
            ?: if (tagIsAheadOfReleaseAndGradle) synthesizedTagAssetUrl else null
        val rawRepoApkUrl = rawUrlFor(targetBranch, "apk-distribution/app-debug.apk")

        val releaseSha = extractSha256(bodyText)
        val repoSha = extractSha256(rawShaStr)
        val gradleAheadOfLocal =
            (gradleCode != null && gradleCode > localVersionCode) ||
                (!gradleVersionName.isNullOrBlank() && isVersionNewer(gradleVersionName, localVersionName))
        val gradleIsAheadOfRelease = when {
            tagIsAheadOfReleaseAndGradle -> false
            !releaseVersionName.isNullOrBlank() || bodyCode != null -> {
                val newerName = !gradleVersionName.isNullOrBlank() &&
                    (releaseVersionName.isNullOrBlank() || isVersionNewer(gradleVersionName, releaseVersionName))
                val newerCode = gradleCode != null && bodyCode != null && gradleCode > bodyCode
                newerName || newerCode
            }
            else -> gradleAheadOfLocal
        }

        val repoVersionMatchesRemote = gradleIsAheadOfRelease ||
            (!gradleVersionName.isNullOrBlank() && gradleVersionName == remoteVersionName)
        val authoritativeRepoSha = if (repoVersionMatchesRemote) repoSha else null
        val remoteSha256 = when {
            tagIsAheadOfReleaseAndGradle -> null
            gradleIsAheadOfRelease && !repoSha.isNullOrBlank() -> repoSha
            else -> releaseSha ?: authoritativeRepoSha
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
        val expectedShaAppliesToReleaseAsset = when {
            primaryDownloadUrl == rawRepoApkUrl -> !authoritativeRepoSha.isNullOrBlank()
            !releaseSha.isNullOrBlank() -> true
            repoVersionMatchesRemote && !repoSha.isNullOrBlank() -> true
            else -> false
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
            remoteEpoch > effectiveCutoffEpoch && effectiveTagName != "main" && effectiveTagName != "master" -> true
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
            remoteTag = if (gradleIsAheadOfRelease) "v$remoteVersionName" else effectiveTagName,
            releaseTitle = if (gradleIsAheadOfRelease) "Vexora TV v$remoteVersionName" else effectiveReleaseName,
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
            remoteFullSha256 = remoteSha256,
            expectedShaAppliesToReleaseAsset = expectedShaAppliesToReleaseAsset,
            rawRepoApkDownloadUrl = rawRepoApkUrl,
            repoApkSha256 = authoritativeRepoSha,
            latestCommitSha = commitObj.str("sha").trim(),
            targetBranch = targetBranch
        )
    }

    @Suppress("DEPRECATION")
    private fun inspectArchiveMismatch(
        context: Context,
        apkFile: File,
        expectedVersionCode: Int
    ): String? {
        val archiveInfo = runCatching {
            context.packageManager.getPackageArchiveInfo(apkFile.absolutePath, 0)
        }.getOrNull() ?: return null

        if (archiveInfo.packageName != context.packageName) {
            return "El archivo descargado no corresponde al paquete oficial de Vexora TV."
        }
        val archiveVersionCode = PackageInfoCompat.getLongVersionCode(archiveInfo)
        if (expectedVersionCode > 0 && archiveVersionCode > 0L && archiveVersionCode < expectedVersionCode.toLong()) {
            return "El servidor devolvió una versión anterior (Comp. $archiveVersionCode)."
        }
        return null
    }

    private fun pickNewestTagCandidate(tagsJsonStr: String?): Pair<String, String>? {
        if (tagsJsonStr.isNullOrBlank()) return null
        val arr = runCatching { jsonParser.parseToJsonElement(tagsJsonStr).jsonArray }.getOrNull()
            ?: return null
        return arr.mapNotNull { el ->
            val obj = runCatching { el.jsonObject }.getOrNull() ?: return@mapNotNull null
            val tagName = obj.str("name").ifBlank { return@mapNotNull null }
            val ver = parseReleaseVersionName("", "", tagName) ?: return@mapNotNull null
            tagName to ver
        }.maxWithOrNull { a, b ->
            when {
                isVersionNewer(a.second, b.second) -> 1
                isVersionNewer(b.second, a.second) -> -1
                else -> 0
            }
        }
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

    private fun fetchOptionalText(
        url: String,
        accept: String = "application/vnd.github+json",
        noCache: Boolean = false
    ): String? {
        val builder = Request.Builder()
            .url(url)
            .header("User-Agent", "VexoraTV-Android/${BuildConfig.VERSION_NAME}")
            .header("Accept", accept)
        if (noCache) {
            builder.header("Cache-Control", "no-cache, no-store")
        }
        client.newCall(builder.build()).execute().use { response ->
            if (response.code == 404) return null
            if (response.code == 403 || response.code == 429) {
                throw IllegalStateException("Límite temporal de GitHub alcanzado (HTTP ${response.code}).")
            }
            if (!response.isSuccessful) {
                throw IllegalStateException("Error de conexión HTTP ${response.code} al comprobar actualización")
            }
            return response.body?.string()?.takeIf { it.isNotBlank() }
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
            .header("Cache-Control", "no-cache")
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

    private fun isValidApkArchive(file: File): Boolean {
        return runCatching {
            FileInputStream(file).use { input ->
                val header = ByteArray(4)
                val read = input.read(header)
                read >= 2 && header[0] == 0x50.toByte() && header[1] == 0x4B.toByte()
            }
        }.getOrDefault(false)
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
        return Regex("""versionCode\s*[=:]?\s*(\d+)|Comp\.\s*(\d+)|Compilaci[oó]n\s*(\d+)""", RegexOption.IGNORE_CASE)
            .find("$releaseName\n$bodyText")
            ?.groupValues
            ?.drop(1)
            ?.firstOrNull { it.isNotBlank() }
            ?.toIntOrNull()
    }

    internal fun parseReleaseVersionName(
        bodyText: String,
        releaseName: String,
        tagName: String
    ): String? {
        val combined = "$tagName $releaseName $bodyText"
        val explicitV = Regex("""\bv(\d+(?:\.\d+){1,3})\b""", RegexOption.IGNORE_CASE)
            .find(combined)
            ?.groupValues
            ?.getOrNull(1)
            ?.trim()
            ?.takeIf { it.isNotBlank() }
        if (explicitV != null) return explicitV

        // Fallback: match standalone semantic versions without 'v' (e.g., "1.2.0", "Vexora TV 1.2.0", "release-1.2")
        val bareMatches = Regex(
            """(?<![.\d/])(\d{1,3}\.\d{1,3}(?:\.\d{1,3})?)(?![.\d/])(?:\s*(?:MB|KB|GB|B)\b)?""",
            RegexOption.IGNORE_CASE
        ).findAll(combined)

        for (match in bareMatches) {
            val whole = match.value.trim()
            if (whole.endsWith("MB", ignoreCase = true) ||
                whole.endsWith("KB", ignoreCase = true) ||
                whole.endsWith("GB", ignoreCase = true) ||
                whole.endsWith("B", ignoreCase = true)
            ) {
                continue
            }
            val candidate = match.groupValues[1].trim()
            val major = candidate.substringBefore('.').toIntOrNull() ?: continue
            if (major in 0..99) {
                return candidate
            }
        }
        return null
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

    private fun extractXmlTag(xml: String, tagName: String): String {
        return Regex("""<$tagName(?:\s[^>]*)?>(.*?)</$tagName>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
            .find(xml)?.groupValues?.getOrNull(1).orEmpty()
    }

    private fun String.decodeHtmlEntities(): String {
        return this
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
    }

    companion object {
        private const val REPO_OWNER = "luisalbertoarenalesmuj5-ctrl"
        private const val REPO_NAME = "Vexora-TV"
        private const val GITHUB_RELEASES_LIST_API =
            "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases?per_page=20"
        private const val GITHUB_LATEST_RELEASE_API =
            "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"
        private const val GITHUB_TAGS_API =
            "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/tags?per_page=10"
        private const val GITHUB_LATEST_COMMIT_API =
            "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/commits?per_page=1"
        private const val GITHUB_RELEASES_ATOM =
            "https://github.com/$REPO_OWNER/$REPO_NAME/releases.atom"
        private const val GITHUB_TAGS_ATOM =
            "https://github.com/$REPO_OWNER/$REPO_NAME/tags.atom"
        private const val GITHUB_COMMITS_ATOM_PREFIX =
            "https://github.com/$REPO_OWNER/$REPO_NAME/commits"

        private fun rawUrlFor(branch: String, path: String): String =
            "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/$branch/$path"

        private fun contentsRawUrlFor(branch: String, path: String): String =
            "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/contents/$path?ref=$branch"

        fun fromCloudRelease(
            context: Context,
            release: com.example.studio.CloudAppRelease
        ): AppUpdateCheckResult {
            val localVersionName = BuildConfig.VERSION_NAME
            val localVersionCode = BuildConfig.VERSION_CODE
            val localSha256 = runCatching {
                val src = context.applicationInfo?.sourceDir ?: return@runCatching null
                val file = File(src)
                if (!file.exists()) return@runCatching null
                val digest = MessageDigest.getInstance("SHA-256")
                FileInputStream(file).use { input ->
                    val buf = ByteArray(16 * 1024)
                    var read = input.read(buf)
                    while (read != -1) {
                        digest.update(buf, 0, read)
                        read = input.read(buf)
                    }
                }
                digest.digest().joinToString("") { "%02x".format(it) }
            }.getOrNull()

            val remoteCode = release.versionCode.toInt().coerceAtLeast(1)
            val remoteVersion = release.versionName.trim().removePrefix("v").removePrefix("V")
            val newerByCode = remoteCode > localVersionCode
            val newerByName = com.example.studio.StudioValidators.isSemanticVersionNewer(remoteVersion, localVersionName)
            val localNewer = localVersionCode > remoteCode &&
                !com.example.studio.StudioValidators.isSemanticVersionNewer(remoteVersion, localVersionName)
            val cleanRemoteSha = release.sha256Hash.trim().lowercase().takeIf { it.length == 64 }
            val integrityMatched = !cleanRemoteSha.isNullOrBlank() &&
                !localSha256.isNullOrBlank() &&
                cleanRemoteSha.equals(localSha256, ignoreCase = true)
            val dateLabel = release.createdAt?.toDate()?.let {
                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(it)
            } ?: "Publicada en Studio"
            val nowLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

            return AppUpdateCheckResult(
                isUpdateAvailable = newerByCode || newerByName,
                localVersionName = localVersionName,
                localVersionCode = localVersionCode,
                localSha256Short = localSha256?.take(12) ?: "local",
                remoteVersionName = remoteVersion,
                remoteVersionCode = remoteCode,
                remoteTag = "studio-v$remoteVersion",
                releaseTitle = release.releaseName.ifBlank { "Vexora TV v$remoteVersion" },
                releaseSizeLabel = release.fileSizeLabel.ifBlank { "APK oficial" },
                publishedAtLabel = dateLabel,
                changelog = release.changelog.ifBlank { "Actualización oficial de Vexora TV Studio" },
                remoteSha256Short = cleanRemoteSha?.take(12) ?: "oficial",
                integrityMatched = integrityMatched,
                checkedAtLabel = nowLabel,
                localIsNewerThanRemote = localNewer,
                checksumVerifiedInRepo = !cleanRemoteSha.isNullOrBlank(),
                apkDownloadUrl = release.apkUrl.trim(),
                fallbackApkDownloadUrl = "",
                remoteFullSha256 = cleanRemoteSha,
                expectedShaAppliesToReleaseAsset = !cleanRemoteSha.isNullOrBlank(),
                rawRepoApkDownloadUrl = "",
                repoApkSha256 = null,
                latestCommitSha = "",
                targetBranch = "studio",
                isDirectStudioRelease = true
            )
        }
    }

    private fun JsonObject?.str(key: String): String =
        this?.get(key)?.let { runCatching { it.jsonPrimitive.contentOrNull }.getOrNull() }.orEmpty()

    private fun JsonObject?.obj(key: String): JsonObject? =
        this?.get(key)?.let { runCatching { it.jsonObject }.getOrNull() }
}
