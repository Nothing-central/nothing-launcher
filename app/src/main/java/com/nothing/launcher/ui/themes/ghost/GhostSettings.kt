package com.nothing.launcher.ui.themes.ghost

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.ThemeId
import com.nothing.launcher.ui.themes.ShortActionChoices
import com.nothing.launcher.ui.themes.ThemeChoiceSetting
import com.nothing.launcher.ui.themes.ThemeSectionTitle
import com.nothing.launcher.ui.themes.ThemeToggleSetting
import com.nothing.launcher.ui.themes.ThemeWallpaperSection
import kotlinx.coroutines.launch

/** Ghost theme settings, namespaced under [ThemeId.GHOST]. */
@Composable
fun GhostThemeSettings(p: LauncherPreferences) {
    val scope = rememberCoroutineScope()
    val t = ThemeId.GHOST

    ThemeSectionTitle("Search")
    ThemeChoiceSetting(
        "Search bar position",
        listOf("bottom", "center"),
        p.stringSetting(t, "search_position", "bottom").collectAsState(initial = "bottom").value
    ) { scope.launch { p.setString(t, "search_position", it) } }

    ThemeSectionTitle("Gestures")
    ThemeChoiceSetting(
        "Swipe left",
        ShortActionChoices,
        p.stringSetting(t, "swipe_left", "none").collectAsState(initial = "none").value
    ) { scope.launch { p.setString(t, "swipe_left", it) } }

    ThemeChoiceSetting(
        "Swipe right",
        ShortActionChoices,
        p.stringSetting(t, "swipe_right", "none").collectAsState(initial = "none").value
    ) { scope.launch { p.setString(t, "swipe_right", it) } }

    ThemeSectionTitle("System")
    ThemeToggleSetting(
        "Status bar",
        p.boolSetting(t, "status_bar", true).collectAsState(initial = true).value
    ) { scope.launch { p.setBool(t, "status_bar", it) } }

    ThemeWallpaperSection(
        prefs = p,
        theme = t,
        names = listOf(
            "wallpaper_ghost_1",
            "wallpaper_ghost_2",
            "wallpaper_ghost_3",
            "wallpaper_ghost_4"
        ),
        defaultRaw = GhostWallpaperName
    )
}
