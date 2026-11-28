package com.nothing.launcher.ui.themes.minimal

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
import com.nothing.launcher.ui.themes.ThemeSliderSetting
import com.nothing.launcher.ui.themes.ThemeToggleSetting
import kotlinx.coroutines.launch

/**
 * Every Minimal setting, namespaced under [ThemeId.MINIMAL] by
 * LauncherPreferences. Rendered inside the theme settings page.
 */
@Composable
fun MinimalThemeSettings(p: LauncherPreferences) {
    val scope = rememberCoroutineScope()
    val t = ThemeId.MINIMAL

    ThemeSectionTitle("Typography")
    ThemeChoiceSetting(
        "Text size",
        listOf("small", "medium", "large"),
        p.stringSetting(t, "text_size", "medium").collectAsState(initial = "medium").value
    ) { scope.launch { p.setString(t, "text_size", it) } }

    ThemeChoiceSetting(
        "Text colour",
        listOf("auto", "white", "gold"),
        p.stringSetting(t, "text_color", "auto").collectAsState(initial = "auto").value
    ) { scope.launch { p.setString(t, "text_color", it) } }

    ThemeSectionTitle("Home screen")
    ThemeChoiceSetting(
        "Alignment",
        listOf("left", "center", "right"),
        p.stringSetting(t, "alignment", "center").collectAsState(initial = "center").value
    ) { scope.launch { p.setString(t, "alignment", it) } }

    ThemeSliderSetting(
        "Apps shown on home",
        p.intSetting(t, "home_count", 6).collectAsState(initial = 6).value,
        1..10
    ) { scope.launch { p.setInt(t, "home_count", it) } }

    ThemeToggleSetting(
        "Show time",
        p.boolSetting(t, "show_time", true).collectAsState(initial = true).value
    ) { scope.launch { p.setBool(t, "show_time", it) } }

    ThemeToggleSetting(
        "Show date",
        p.boolSetting(t, "show_date", true).collectAsState(initial = true).value
    ) { scope.launch { p.setBool(t, "show_date", it) } }

    ThemeChoiceSetting(
        "Clock format",
        listOf("12h", "24h"),
        if (p.boolSetting(t, "clock_24h", false).collectAsState(initial = false).value) "24h" else "12h"
    ) { scope.launch { p.setBool(t, "clock_24h", it == "24h") } }

    ThemeChoiceSetting(
        "Date format",
        listOf("day_month", "month_day", "day_month_year"),
        p.stringSetting(t, "date_format", "day_month").collectAsState(initial = "day_month").value
    ) { scope.launch { p.setString(t, "date_format", it) } }

    ThemeSectionTitle("Gestures")
    ThemeChoiceSetting(
        "Swipe up",
        FullActionChoices,
        p.stringSetting(t, "swipe_up", "app drawer").collectAsState(initial = "app drawer").value
    ) { scope.launch { p.setString(t, "swipe_up", it) } }

    ThemeChoiceSetting(
        "Swipe down",
        FullActionChoices,
        p.stringSetting(t, "swipe_down", "notifications").collectAsState(initial = "notifications").value
    ) { scope.launch { p.setString(t, "swipe_down", it) } }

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

    ThemeChoiceSetting(
        "Double tap",
        FullActionChoices,
        p.stringSetting(t, "double_tap", "lock").collectAsState(initial = "lock").value
    ) { scope.launch { p.setString(t, "double_tap", it) } }

    ThemeChoiceSetting(
        "Clock tap",
        FullActionChoices,
        p.stringSetting(t, "clock_tap", "none").collectAsState(initial = "none").value
    ) { scope.launch { p.setString(t, "clock_tap", it) } }

    CustomAppSetting(p, t)

    ThemeSectionTitle("Wallpaper")
    ThemeToggleSetting(
        "Daily wallpaper",
        p.boolSetting(t, "daily_wallpaper", false).collectAsState(initial = false).value
    ) { scope.launch { p.setBool(t, "daily_wallpaper", it) } }

    ThemeChoiceSetting(
        "Wallpaper category",
        listOf("random", "nature", "architecture", "minimal", "travel"),
        p.stringSetting(t, "wallpaper_category", "random").collectAsState(initial = "random").value
    ) { scope.launch { p.setString(t, "wallpaper_category", it) } }

    ThemeSectionTitle("Drawer")
    ThemeToggleSetting(
        "App drawer search bar",
        p.boolSetting(t, "drawer_search", true).collectAsState(initial = true).value
    ) { scope.launch { p.setBool(t, "drawer_search", it) } }

    ThemeToggleSetting(
        "Status bar",
        p.boolSetting(t, "status_bar", true).collectAsState(initial = true).value
    ) { scope.launch { p.setBool(t, "status_bar", it) } }

    MinimalHiddenApps(p)
    MinimalWallpaperSection(p)
}
