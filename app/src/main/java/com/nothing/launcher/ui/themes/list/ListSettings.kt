package com.nothing.launcher.ui.themes.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.ThemeId
import com.nothing.launcher.ui.themes.CustomAppSetting
import com.nothing.launcher.ui.themes.FullActionChoices
import com.nothing.launcher.ui.themes.ThemeChoiceSetting
import com.nothing.launcher.ui.themes.ThemeSectionTitle
import com.nothing.launcher.ui.themes.ThemeToggleSetting
import com.nothing.launcher.ui.themes.ThemeWallpaperSection
import kotlinx.coroutines.launch

/** List theme settings, namespaced under [ThemeId.LIST]. */
@Composable
fun ListThemeSettings(p: LauncherPreferences) {
    val scope = rememberCoroutineScope()
    val t = ThemeId.LIST

    ThemeSectionTitle("Clock")
    ThemeToggleSetting(
        "Show clock",
        p.boolSetting(t, "show_clock", true).collectAsState(initial = true).value
    ) { scope.launch { p.setBool(t, "show_clock", it) } }

    ThemeChoiceSetting(
        "Clock size",
        listOf("small", "medium", "large"),
        p.stringSetting(t, "clock_size", "medium").collectAsState(initial = "medium").value
    ) { scope.launch { p.setString(t, "clock_size", it) } }

    ThemeChoiceSetting(
        "Clock format",
        listOf("12h", "24h"),
        if (p.boolSetting(t, "clock_24h", false).collectAsState(initial = false).value) "24h" else "12h"
    ) { scope.launch { p.setBool(t, "clock_24h", it == "24h") } }

    ThemeSectionTitle("List")
    ThemeChoiceSetting(
        "Text size",
        listOf("small", "medium", "large"),
        p.stringSetting(t, "text_size", "medium").collectAsState(initial = "medium").value
    ) { scope.launch { p.setString(t, "text_size", it) } }

    ThemeToggleSetting(
        "Show section headers",
        p.boolSetting(t, "section_headers", true).collectAsState(initial = true).value
    ) { scope.launch { p.setBool(t, "section_headers", it) } }

    ThemeSectionTitle("Gestures")
    ThemeChoiceSetting(
        "Swipe left",
        FullActionChoices,
        p.stringSetting(t, "swipe_left", "none").collectAsState(initial = "none").value
    ) { scope.launch { p.setString(t, "swipe_left", it) } }

    ThemeChoiceSetting(
        "Swipe right",
        FullActionChoices,
        p.stringSetting(t, "swipe_right", "none").collectAsState(initial = "none").value
    ) { scope.launch { p.setString(t, "swipe_right", it) } }

    CustomAppSetting(p, t)

    ThemeSectionTitle("System")
    ThemeToggleSetting(
        "Status bar",
        p.boolSetting(t, "status_bar", true).collectAsState(initial = true).value
    ) { scope.launch { p.setBool(t, "status_bar", it) } }

    ThemeWallpaperSection(
        prefs = p,
        theme = t,
        names = listOf(
            "wallpaper_list_1",
            "wallpaper_list_2",
            "wallpaper_list_3",
            "wallpaper_list_4"
        ),
        defaultRaw = ListWallpaperName
    )
}
