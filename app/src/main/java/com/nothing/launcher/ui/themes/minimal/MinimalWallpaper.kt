package com.nothing.launcher.ui.themes.minimal

import android.content.Context
import androidx.compose.runtime.Composable
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.ThemeId
import com.nothing.launcher.data.WallpaperManager
import com.nothing.launcher.ui.themes.ThemeWallpaperSection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Bundled wallpapers for Minimal. Only this prefix is ever read. */
val MinimalWallpaperNames = listOf(
    "wallpaper_minimal_1",
    "wallpaper_minimal_2",
    "wallpaper_minimal_3",
    "wallpaper_minimal_4"
)

@Composable
fun MinimalWallpaperSection(prefs: LauncherPreferences) {
    ThemeWallpaperSection(
        prefs = prefs,
        theme = ThemeId.MINIMAL,
        names = MinimalWallpaperNames,
        defaultRaw = MinimalWallpaperName
    )
}

/**
 * Fetches a fresh wallpaper once per calendar day when the Minimal daily
 * wallpaper setting is on. No-op on later calls during the same day.
 */
suspend fun fetchDailyWallpaperIfNeeded(
    context: Context,
    prefs: LauncherPreferences,
    dailyWallpaper: Boolean,
    category: String
) {
    if (!dailyWallpaper) return

    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val marker = File(context.filesDir, "minimal_daily_$today")
    if (marker.exists()) return

    val downloaded = withContext(Dispatchers.IO) {
        WallpaperManager.fetchDaily(context, category)
    }

    if (downloaded != null) {
        marker.createNewFile()
        prefs.setString(ThemeId.MINIMAL, "wallpaper_uri", downloaded)
    }
}
