package com.nothing.launcher.data

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

object WallpaperManager {
    fun decode(context: Context, uri: String) = runCatching {
        val parsed = Uri.parse(uri)
        if (parsed.scheme == "drawable" || parsed.scheme == "raw") {
            val name = parsed.host ?: parsed.schemeSpecificPart.removePrefix("//")
            val type = if (parsed.scheme == "raw") "raw" else "drawable"
            val id = context.resources.getIdentifier(name, type, context.packageName)
            if (id != 0) BitmapFactory.decodeResource(context.resources, id) else null
        } else if (parsed.scheme == null) {
            BitmapFactory.decodeFile(uri)
        } else {
            context.contentResolver.openInputStream(parsed)?.use { BitmapFactory.decodeStream(it) }
        }
    }.getOrNull()

    fun textColorFrom(bitmap: android.graphics.Bitmap?): Color {
        if (bitmap == null) return Color(0xFFFFD700)
        val x = bitmap.width / 2
        val y = bitmap.height / 2
        val sample = Color(bitmap.getPixel(x, y))
        return if (sample.luminance() > .52f) Color(0xFF111111) else Color(0xFFF3F1E8)
    }

    @DrawableRes fun defaultFor(theme: ThemeId): Int = when (theme) {
        ThemeId.MINIMAL -> com.nothing.launcher.R.raw.wallpaper_minimal_1
        ThemeId.SEARCH -> com.nothing.launcher.R.raw.wallpaper_search_1
        ThemeId.FREESCREEN -> com.nothing.launcher.R.raw.wallpaper_freescreen_1
        ThemeId.LIST -> com.nothing.launcher.R.raw.wallpaper_list_1
        ThemeId.ICONS -> com.nothing.launcher.R.raw.wallpaper_icons_1
        ThemeId.GHOST -> com.nothing.launcher.R.raw.wallpaper_ghost_1
    }

    fun fetchDaily(context: Context, category: String): String? = runCatching {
        val categoryPath = category.trim().replace(' ', '-').lowercase()
        val categoryQuery = if (categoryPath.isBlank() || categoryPath == "random") "" else "/$categoryPath"
        val connection = java.net.URL("https://source.unsplash.com/featured/1080x1920$categoryQuery").openConnection() as java.net.HttpURLConnection
        connection.instanceFollowRedirects = true
        connection.connectTimeout = 12_000
        connection.readTimeout = 20_000
        connection.inputStream.use { input ->
            val file = java.io.File(context.filesDir, "minimal_daily_wallpaper.jpg")
            file.outputStream().use { output -> input.copyTo(output) }
            file.absolutePath
        }
    }.getOrNull()
}
