package com.nothing.launcher.data

import android.content.Context
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** A build published in `update.json`, the file this app pings to learn about releases. */
data class UpdateInfo(
    val versionName: String,
    val versionCode: Int,
    val url: String,
    val notes: String
)

sealed interface UpdateCheck {
    data class Available(val info: UpdateInfo) : UpdateCheck
    data class Current(val versionName: String) : UpdateCheck
    data class Failed(val reason: String) : UpdateCheck
}

/**
 * Checks the repository's `update.json` for a newer build.
 *
 * Nothing is downloaded or installed here: the launcher only compares version codes and
 * hands the user a link, so an installed copy can never be changed behind their back.
 */
object UpdateChecker {
    const val ManifestUrl =
        "https://raw.githubusercontent.com/Nothing-central/nothing-launcher/main/update.json"

    fun installedVersionName(context: Context): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull() ?: "1.0.0"

    fun installedVersionCode(context: Context): Long = runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            info.versionCode.toLong()
        }
    }.getOrDefault(0L)

    suspend fun check(context: Context): UpdateCheck = withContext(Dispatchers.IO) {
        val installed = installedVersionCode(context)
        val installedName = installedVersionName(context)
        runCatching {
            val connection = URL(ManifestUrl).openConnection() as HttpURLConnection
            connection.instanceFollowRedirects = true
            connection.connectTimeout = 8_000
            connection.readTimeout = 8_000
            connection.setRequestProperty("Accept", "application/json")
            connection.inputStream.use { stream ->
                JSONObject(stream.bufferedReader().readText())
            }
        }.fold(
            onSuccess = { json ->
                val remoteCode = json.optInt("versionCode", 0)
                val remoteName = json.optString("versionName").ifBlank { "unknown" }
                if (remoteCode > installed) {
                    UpdateCheck.Available(
                        UpdateInfo(
                            versionName = remoteName,
                            versionCode = remoteCode,
                            url = json.optString(
                                "url",
                                "https://github.com/Nothing-central/nothing-launcher/releases/latest"
                            ),
                            notes = json.optString("notes").trim()
                        )
                    )
                } else {
                    UpdateCheck.Current(installedName)
                }
            },
            onFailure = { error ->
                UpdateCheck.Failed(error.message ?: "GitHub could not be reached")
            }
        )
    }
}
