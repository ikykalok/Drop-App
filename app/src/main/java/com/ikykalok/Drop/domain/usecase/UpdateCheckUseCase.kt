package com.ikykalok.Drop.domain.usecase

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.ikykalok.Drop.BuildConfig
import com.ikykalok.Drop.domain.model.UpdateInfo
import com.ikykalok.Drop.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class UpdateCheckUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    private val githubApiUrl = "https://api.github.com/repos/ikykalok/Drop-Website-And-Apk/releases/latest"
    private val checkIntervalMillis = TimeUnit.DAYS.toMillis(1)

    suspend operator fun invoke(force: Boolean = false): Result<UpdateInfo> = withContext(Dispatchers.IO) {
        try {
            if (!force) {
                val lastCheck = settingsRepository.lastUpdateCheck.first()
                val currentTime = System.currentTimeMillis()
                if (currentTime - lastCheck < checkIntervalMillis) {
                    return@withContext Result.success(UpdateInfo("", "", "", false))
                }
            }

            val connection = (URL(githubApiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10000
                readTimeout = 10000
                setRequestProperty("Accept", "application/vnd.github.v3+json")
                setRequestProperty("User-Agent", "Drop-Android/${BuildConfig.VERSION_NAME}")
            }

            try {
                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    val responseBody = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = Gson().fromJson(responseBody, JsonObject::class.java)
                        ?: return@withContext Result.failure(Exception("Empty update response"))

                    val rawTag = json.get("tag_name")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
                    val tagName = rawTag.removePrefix("v").removePrefix("V")
                    val body = json.get("body")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
                    val assets = json.getAsJsonArray("assets")
                    var downloadUrl = ""

                    if (assets != null) {
                        for (i in 0 until assets.size()) {
                            val asset = assets[i]?.takeIf { it.isJsonObject }?.asJsonObject ?: continue
                            val name = asset.get("name")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
                            if (name.endsWith(".apk", ignoreCase = true)) {
                                downloadUrl = asset.get("browser_download_url")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
                                break
                            }
                        }
                    }

                    val currentVersion = BuildConfig.VERSION_NAME
                    val skippedVersion = settingsRepository.skippedUpdateVersion.first()
                    val isUpdateAvailable = tagName.isNotBlank() &&
                        isVersionHigher(tagName, currentVersion) &&
                        (force || tagName != skippedVersion)

                    settingsRepository.setLastUpdateCheck(System.currentTimeMillis())

                    Result.success(UpdateInfo(tagName, body, downloadUrl, isUpdateAvailable))
                } else {
                    Result.failure(Exception("Failed to check for updates: ${connection.responseCode}"))
                }
            } finally {
                connection.disconnect()
            }
        } catch (e: Exception) {
            Log.e("UpdateCheckUseCase", "Error checking for updates", e)
            Result.failure(e)
        }
    }

    private fun isVersionHigher(latest: String, current: String): Boolean {
        val latestParts = latest.split(".").mapNotNull { it.toIntOrNull() }
        val currentParts = current.split(".").mapNotNull { it.toIntOrNull() }

        val size = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until size) {
            val l = if (i < latestParts.size) latestParts[i] else 0
            val c = if (i < currentParts.size) currentParts[i] else 0
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    suspend fun getReleaseNotes(versionName: String): String = withContext(Dispatchers.IO) {
        try {
            val cleanVersion = versionName.removePrefix("v").removePrefix("V")
            val candidateUrls = listOf(
                "https://api.github.com/repos/ikykalok/Drop-Website-And-Apk/releases/tags/v$cleanVersion",
                "https://api.github.com/repos/ikykalok/Drop-Website-And-Apk/releases/tags/$cleanVersion",
                githubApiUrl
            )

            for (apiUrl in candidateUrls) {
                try {
                    val connection = URL(apiUrl).openConnection() as HttpURLConnection
                    connection.requestMethod = "GET"
                    connection.connectTimeout = 8000
                    connection.readTimeout = 8000
                    connection.setRequestProperty("Accept", "application/vnd.github.v3+json")
                    connection.setRequestProperty("User-Agent", "Drop-Android/${BuildConfig.VERSION_NAME}")

                    try {
                        if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                            val responseBody = connection.inputStream.bufferedReader().use { it.readText() }
                            val json = Gson().fromJson(responseBody, JsonObject::class.java)
                            val releaseTag = json?.get("tag_name")
                                ?.takeIf { !it.isJsonNull }
                                ?.asString
                                ?.removePrefix("v")
                                ?.removePrefix("V")
                            if (releaseTag == cleanVersion) {
                                val body = json.get("body")?.takeIf { !it.isJsonNull }?.asString
                                if (!body.isNullOrBlank()) {
                                    return@withContext body
                                }
                            }
                        }
                    } finally {
                        connection.disconnect()
                    }
                } catch (inner: Exception) {
                    Log.w("UpdateCheckUseCase", "Failed querying $apiUrl", inner)
                }
            }
        } catch (e: Exception) {
            Log.w("UpdateCheckUseCase", "Failed to fetch release notes from GitHub", e)
        }
        return@withContext ""
    }
}
