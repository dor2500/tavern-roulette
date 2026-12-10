package com.tavernroulette.app.updater

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.tavernroulette.app.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentLength
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.readAvailable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream

@Serializable
data class GitHubReleaseAsset(
    val name: String,
    @SerialName("browser_download_url") val browserDownloadUrl: String,
    val size: Long = 0L
)

@Serializable
data class GitHubRelease(
    @SerialName("tag_name") val tagName: String,
    val name: String = "",
    val body: String = "",
    val assets: List<GitHubReleaseAsset> = emptyList()
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(val release: GitHubRelease, val apkAsset: GitHubReleaseAsset?) : UpdateCheckResult()
    data object UpToDate : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

sealed class DownloadProgress {
    data class Progress(val fraction: Float) : DownloadProgress()
    data class Completed(val apkFile: File) : DownloadProgress()
    data class Failed(val message: String) : DownloadProgress()
}

object VersionComparator {
    fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = parseSemVer(remoteTag)
        val localParts = parseSemVer(currentVersion)
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    private fun parseSemVer(raw: String): List<Int> {
        return raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .split(".")
            .map { it.toIntOrNull() ?: 0 }
    }
}

class GitHubReleaseUpdater(private val context: Context) {

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun checkForUpdate(): UpdateCheckResult = withContext(Dispatchers.IO) {
        val url = "https://api.github.com/repos/${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO}/releases/latest"
        runCatching {
            val response = client.get(url) {
                header(HttpHeaders.Accept, "application/vnd.github+json")
                header(HttpHeaders.UserAgent, "TavernRoulette-Android/${BuildConfig.VERSION_NAME}")
            }
            when (response.status) {
                HttpStatusCode.OK -> {
                    val release = response.body<GitHubRelease>()
                    if (VersionComparator.isNewerVersion(release.tagName, BuildConfig.VERSION_NAME)) {
                        val apkAsset = release.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
                        UpdateCheckResult.UpdateAvailable(release, apkAsset)
                    } else {
                        UpdateCheckResult.UpToDate
                    }
                }
                HttpStatusCode.Forbidden, HttpStatusCode.TooManyRequests -> {
                    UpdateCheckResult.Error("GitHub API rate limit reached. Try again later.")
                }
                HttpStatusCode.NotFound -> {
                    UpdateCheckResult.UpToDate
                }
                else -> {
                    UpdateCheckResult.Error("Update check failed (HTTP ${response.status.value})")
                }
            }
        }.getOrElse { ex ->
            UpdateCheckResult.Error(ex.message ?: "Network error")
        }
    }

    fun downloadApk(downloadUrl: String): Flow<DownloadProgress> = flow {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val targetFile = File(dir, "tavern-roulette-update.apk")
        if (targetFile.exists()) targetFile.delete()

        try {
            client.prepareGet(downloadUrl).execute { response ->
                val totalBytes = response.contentLength() ?: -1L
                val channel = response.bodyAsChannel()
                val buffer = ByteArray(8192)
                var downloaded = 0L

                FileOutputStream(targetFile).use { output ->
                    while (!channel.isClosedForRead) {
                        val read = channel.readAvailable(buffer, 0, buffer.size)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0) {
                            emit(DownloadProgress.Progress((downloaded.toFloat() / totalBytes).coerceIn(0f, 1f)))
                        }
                    }
                }
            }
            emit(DownloadProgress.Completed(targetFile))
        } catch (e: Exception) {
            emit(DownloadProgress.Failed(e.message ?: "Download failed"))
        }
    }.flowOn(Dispatchers.IO)

    fun installApk(apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settingsIntent)
            return
        }

        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
    }

    fun close() {
        client.close()
    }
}
