package com.nothing.launcher.ui.themes.icons

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.ThemeId
import com.nothing.launcher.ui.themes.ThemeChoiceSetting
import com.nothing.launcher.ui.themes.ThemeSectionTitle
import com.nothing.launcher.ui.themes.ThemeToggleSetting
import com.nothing.launcher.ui.themes.ThemeWallpaperSection
import kotlinx.coroutines.launch

/** Icons theme settings, namespaced under [ThemeId.ICONS]. */
@Composable
fun IconsThemeSettings(p: LauncherPreferences) {
    val scope = rememberCoroutineScope()
    val t = ThemeId.ICONS

    ThemeSectionTitle("Grid")
    ThemeChoiceSetting(
        "Columns",
        listOf("3", "4", "5"),
        p.intSetting(t, "columns", 4).collectAsState(initial = 4).value.toString()
    ) { scope.launch { p.setInt(t, "columns", it.toIntOrNull() ?: 4) } }

    ThemeChoiceSetting(
        "Icon size",
        listOf("small", "medium", "large"),
        p.stringSetting(t, "icon_size", "medium").collectAsState(initial = "medium").value
    ) { scope.launch { p.setString(t, "icon_size", it) } }

    ThemeSectionTitle("System")
    ThemeToggleSetting(
        "Status bar",
        p.boolSetting(t, "status_bar", true).collectAsState(initial = true).value
    ) { scope.launch { p.setBool(t, "status_bar", it) } }

    ThemeWallpaperSection(
        prefs = p,
        theme = t,
        names = listOf(
            "wallpaper_icons_1",
            "wallpaper_icons_2",
            "wallpaper_icons_3",
            "wallpaper_icons_4"
        ),
        defaultRaw = IconsWallpaperName
    )
}
