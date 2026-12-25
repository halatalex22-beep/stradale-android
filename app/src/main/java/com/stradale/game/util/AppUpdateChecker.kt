package com.stradale.game.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

@Serializable
private data class GitHubReleaseResponse(
    val name: String = "",
    val tag_name: String = "",
    val html_url: String = "",
    val assets: List<GitHubReleaseAsset> = emptyList()
)

@Serializable
private data class GitHubReleaseAsset(
    val name: String = "",
    val browser_download_url: String = ""
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(
        val latestVersion: String,
        val downloadUrl: String
    ) : UpdateCheckResult()

    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

object AppUpdateChecker {

    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/halatalex22-beep/stradale-android/releases/latest"

    private const val FALLBACK_APK_URL =
        "https://github.com/halatalex22-beep/stradale-android/releases/download/v1.0.0/stradale-debug.apk"

    private val json = Json { ignoreUnknownKeys = true }
    private val semverRegex = Regex("""(\d+\.\d+\.\d+)""")

    suspend fun checkForUpdate(currentVersion: String): UpdateCheckResult = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "StradaleAndroid/$currentVersion")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext UpdateCheckResult.Error("Não foi possível consultar o GitHub (HTTP $code).")
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val release = json.decodeFromString<GitHubReleaseResponse>(body)

            val remoteVersion = semverRegex.find(release.name)?.groupValues?.get(1)
                ?: semverRegex.find(release.tag_name)?.groupValues?.get(1)
                ?: currentVersion

            val apkUrl = release.assets
                .firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
                ?.browser_download_url
                ?: FALLBACK_APK_URL

            if (isNewerVersion(remoteVersion, currentVersion)) {
                UpdateCheckResult.UpdateAvailable(
                    latestVersion = remoteVersion,
                    downloadUrl = apkUrl
                )
            } else {
                UpdateCheckResult.UpToDate(currentVersion)
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error("Sem conexão para verificar atualizações.")
        }
    }

    internal fun isNewerVersion(remote: String, current: String): Boolean {
        val rParts = remote.split(".").map { it.toIntOrNull() ?: 0 }
        val cParts = current.split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val rv = rParts.getOrElse(i) { 0 }
            val cv = cParts.getOrElse(i) { 0 }
            if (rv != cv) return rv > cv
        }
        return false
    }
}
