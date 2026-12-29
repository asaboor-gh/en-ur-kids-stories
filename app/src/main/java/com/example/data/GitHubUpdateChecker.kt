package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val latestVersionCode: Int,
    val latestVersionName: String,
    val downloadUrl: String,
    val releasePageUrl: String,
    val apkSizeBytes: Long? = null,
    val publishedAt: String? = null,
    val notes: String? = null
)

sealed interface AppUpdateUiState {
    data object Idle : AppUpdateUiState
    data object Checking : AppUpdateUiState
    data class UpToDate(
        val currentVersionName: String,
        val currentVersionCode: Int
    ) : AppUpdateUiState

    data class UpdateAvailable(
        val currentVersionName: String,
        val currentVersionCode: Int,
        val info: AppUpdateInfo
    ) : AppUpdateUiState

    data class Error(val message: String) : AppUpdateUiState
}

/**
 * Checks GitHub Releases for newer APK builds of English Urdu Stories for Kids.
 *
 * Uses zero extra Android permissions: fetches only public release metadata over HTTPS
 * and hands off downloads to the user's browser via standard ACTION_VIEW intents.
 */
object GitHubUpdateChecker {
    private const val GITHUB_OWNER = "asaboor-gh"
    private const val GITHUB_REPO = "en-ur-kids-stories"
    private const val ALLOWED_URL_PREFIX = "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/"

    const val RELEASE_PAGE_URL = "${ALLOWED_URL_PREFIX}releases/tag/latest"
    const val DEFAULT_APK_DOWNLOAD_URL =
        "${ALLOWED_URL_PREFIX}releases/download/latest/English-Urdu-Stories-for-Kids.apk"

    private const val VERSION_JSON_URL =
        "${ALLOWED_URL_PREFIX}releases/download/latest/version.json"
    private const val RELEASE_API_URL =
        "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/tags/latest"

    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 12_000
    private const val MAX_REDIRECTS = 5

    private val VERSION_NAME_REGEX = Regex("""v(\d+(?:\.\d+)*)""")
    private val VERSION_CODE_REGEX = Regex("""versionCode\s+(\d+)""")

    suspend fun checkForUpdate(
        currentVersionCode: Int = BuildConfig.VERSION_CODE,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): AppUpdateUiState = withContext(Dispatchers.IO) {
        try {
            val remoteInfo = fetchFromVersionJson()
                ?: fetchFromGitHubReleasesApi()
                ?: return@withContext AppUpdateUiState.Error(
                    "No published APK release was found on GitHub yet."
                )

            val isNewer = isRemoteNewer(
                currentCode = currentVersionCode,
                currentName = currentVersionName,
                remoteCode = remoteInfo.latestVersionCode,
                remoteName = remoteInfo.latestVersionName
            )

            if (isNewer) {
                AppUpdateUiState.UpdateAvailable(
                    currentVersionName = currentVersionName,
                    currentVersionCode = currentVersionCode,
                    info = remoteInfo
                )
            } else {
                AppUpdateUiState.UpToDate(
                    currentVersionName = currentVersionName,
                    currentVersionCode = currentVersionCode
                )
            }
        } catch (_: IOException) {
            AppUpdateUiState.Error(
                "Couldn't reach GitHub right now. Check your internet connection and try again."
            )
        } catch (_: Exception) {
            AppUpdateUiState.Error(
                "Couldn't check for updates right now. Please try again in a moment."
            )
        }
    }

    private fun fetchFromVersionJson(): AppUpdateInfo? {
        val response = httpGetText(VERSION_JSON_URL) ?: return null
        val json = JSONObject(response)
        val versionCode = json.optInt("versionCode", 0)
        val versionName = json.optString("versionName", "").trim()
        if (versionCode <= 0 && versionName.isEmpty()) return null

        val apkSize = json.optLong("apkSizeBytes", -1L).takeIf { it > 0L }
        val downloadUrl = sanitizeGitHubUrl(
            candidate = json.optString("apkUrl", ""),
            fallback = DEFAULT_APK_DOWNLOAD_URL
        )
        val releaseUrl = sanitizeGitHubUrl(
            candidate = json.optString("releaseUrl", ""),
            fallback = RELEASE_PAGE_URL
        )
        val publishedAt = json.optString("publishedAt", "").trim().ifEmpty { null }
        val notes = json.optString("notes", "").trim().ifEmpty { null }

        return AppUpdateInfo(
            latestVersionCode = versionCode,
            latestVersionName = versionName.ifEmpty { versionCode.toString() },
            downloadUrl = downloadUrl,
            releasePageUrl = releaseUrl,
            apkSizeBytes = apkSize,
            publishedAt = publishedAt,
            notes = notes
        )
    }

    private fun fetchFromGitHubReleasesApi(): AppUpdateInfo? {
        val response = httpGetText(
            urlStr = RELEASE_API_URL,
            acceptHeader = "application/vnd.github+json"
        ) ?: return null

        val json = JSONObject(response)
        val releaseName = json.optString("name", "")
        val releaseBody = json.optString("body", "")
        val htmlUrl = sanitizeGitHubUrl(
            candidate = json.optString("html_url", ""),
            fallback = RELEASE_PAGE_URL
        )
        val publishedAt = json.optString("published_at", "").trim().ifEmpty { null }

        val parsedName = VERSION_NAME_REGEX.find(releaseName)?.groupValues?.getOrNull(1)
            ?: VERSION_NAME_REGEX.find(releaseBody)?.groupValues?.getOrNull(1)
            ?: ""

        var parsedCode = VERSION_CODE_REGEX.find(releaseBody)?.groupValues?.getOrNull(1)?.toIntOrNull()
            ?: 0

        if (parsedCode <= 0 && parsedName.isNotEmpty()) {
            val parts = parsedName.split(".")
            val major = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val minor = parts.getOrNull(1)?.toIntOrNull() ?: 0
            if (major > 0) {
                parsedCode = major + minor
            }
        }

        if (parsedCode <= 0 && parsedName.isEmpty()) return null

        var apkUrl = DEFAULT_APK_DOWNLOAD_URL
        var apkSize: Long? = null
        val assets = json.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val assetName = asset.optString("name", "")
                if (assetName.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = sanitizeGitHubUrl(
                        candidate = asset.optString("browser_download_url", ""),
                        fallback = DEFAULT_APK_DOWNLOAD_URL
                    )
                    apkSize = asset.optLong("size", -1L).takeIf { it > 0L }
                    break
                }
            }
        }

        return AppUpdateInfo(
            latestVersionCode = parsedCode,
            latestVersionName = parsedName.ifEmpty { parsedCode.toString() },
            downloadUrl = apkUrl,
            releasePageUrl = htmlUrl,
            apkSizeBytes = apkSize,
            publishedAt = publishedAt,
            notes = null
        )
    }

    private fun httpGetText(
        urlStr: String,
        acceptHeader: String = "application/json"
    ): String? {
        var currentUrl = urlStr
        for (hop in 0..MAX_REDIRECTS) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = false
                setRequestProperty("Accept", acceptHeader)
                setRequestProperty("User-Agent", "English-Urdu-Stories-for-Kids-Android")
            }
            try {
                val code = conn.responseCode
                if (code in 301..308) {
                    val location = conn.getHeaderField("Location") ?: return null
                    if (!location.startsWith("https://")) return null
                    currentUrl = location
                    continue
                }
                if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                    return null
                }
                if (code !in 200..299) {
                    throw IOException("HTTP $code")
                }
                return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } finally {
                conn.disconnect()
            }
        }
        return null
    }

    internal fun sanitizeGitHubUrl(candidate: String, fallback: String): String {
        val trimmed = candidate.trim()
        return if (trimmed.startsWith(ALLOWED_URL_PREFIX)) trimmed else fallback
    }

    internal fun isRemoteNewer(
        currentCode: Int,
        currentName: String,
        remoteCode: Int,
        remoteName: String
    ): Boolean {
        if (remoteCode > 0 && currentCode > 0) {
            if (remoteCode != currentCode) return remoteCode > currentCode
        }
        return compareVersionNames(remoteName, currentName) > 0
    }

    internal fun compareVersionNames(a: String, b: String): Int {
        val aParts = a.trim().removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val bParts = b.trim().removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(aParts.size, bParts.size)
        for (i in 0 until maxLen) {
            val av = aParts.getOrElse(i) { 0 }
            val bv = bParts.getOrElse(i) { 0 }
            if (av != bv) return av.compareTo(bv)
        }
        return 0
    }
}
