package com.nothing.launcher.ui.themes.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.ThemeId
import com.nothing.launcher.ui.themes.ThemeChoiceSetting
import com.nothing.launcher.ui.themes.ThemeSectionTitle
import com.nothing.launcher.ui.themes.ThemeSliderSetting
import com.nothing.launcher.ui.themes.ThemeToggleSetting
import com.nothing.launcher.ui.themes.ThemeWallpaperSection
import kotlinx.coroutines.launch

/** Search theme settings, namespaced under [ThemeId.SEARCH]. */
@Composable
fun SearchThemeSettings(p: LauncherPreferences) {
    val scope = rememberCoroutineScope()
    val t = ThemeId.SEARCH

    ThemeSectionTitle("Results")
    ThemeToggleSetting(
        "Show favourites",
        p.boolSetting(t, "show_favorites", true).collectAsState(initial = true).value
    ) { scope.launch { p.setBool(t, "show_favorites", it) } }

    ThemeToggleSetting(
        "Show history",
        p.boolSetting(t, "show_history", true).collectAsState(initial = true).value
    ) { scope.launch { p.setBool(t, "show_history", it) } }

    ThemeSliderSetting(
        "Results shown",
        p.intSetting(t, "result_count", 8).collectAsState(initial = 8).value,
        5..15
    ) { scope.launch { p.setInt(t, "result_count", it) } }

    ThemeToggleSetting(
        "Package hint under results",
        p.boolSetting(t, "package_hint", false).collectAsState(initial = false).value
    ) { scope.launch { p.setBool(t, "package_hint", it) } }

    ThemeSectionTitle("Swipe on a result")
    ThemeChoiceSetting(
        "Swipe left",
        listOf("none", "rename", "favorite", "hide", "app info", "app drawer"),
        p.stringSetting(t, "swipe_left", "none").collectAsState(initial = "none").value
    ) { scope.launch { p.setString(t, "swipe_left", it) } }

    ThemeChoiceSetting(
        "Swipe right",
        listOf("none", "rename", "favorite", "hide", "app info", "app drawer"),
        p.stringSetting(t, "swipe_right", "none").collectAsState(initial = "none").value
    ) { scope.launch { p.setString(t, "swipe_right", it) } }

    ThemeSectionTitle("Keyboard and system")
    ThemeToggleSetting(
        "Keyboard opens automatically",
        p.boolSetting(t, "keyboard_auto", true).collectAsState(initial = true).value
    ) { scope.launch { p.setBool(t, "keyboard_auto", it) } }

    ThemeToggleSetting(
        "Status bar",
        p.boolSetting(t, "status_bar", true).collectAsState(initial = true).value
    ) { scope.launch { p.setBool(t, "status_bar", it) } }

    ThemeWallpaperSection(
        prefs = p,
        theme = t,
        names = listOf(
            "wallpaper_search_1",
            "wallpaper_search_2",
            "wallpaper_search_3",
            "wallpaper_search_4"
        ),
        defaultRaw = SearchWallpaperName
    )
}
