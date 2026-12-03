package com.nothing.launcher.ui.themes.freescreen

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

/** Freescreen settings, namespaced under [ThemeId.FREESCREEN]. */
@Composable
fun FreescreenThemeSettings(p: LauncherPreferences) {
    val scope = rememberCoroutineScope()
    val t = ThemeId.FREESCREEN

    ThemeSectionTitle("Icons")
    ThemeChoiceSetting(
        "Icon size",
        listOf("small", "medium", "large"),
        p.stringSetting(t, "icon_size", "medium").collectAsState(initial = "medium").value
    ) { scope.launch { p.setString(t, "icon_size", it) } }

    ThemeToggleSetting(
        "Show labels",
        p.boolSetting(t, "labels", true).collectAsState(initial = true).value
    ) { scope.launch { p.setBool(t, "labels", it) } }

    ThemeSliderSetting(
        "Label text size",
        p.intSetting(t, "label_size", 12).collectAsState(initial = 12).value,
        9..20
    ) { scope.launch { p.setInt(t, "label_size", it) } }

    ThemeSectionTitle("System")
    ThemeToggleSetting(
        "Status bar",
        p.boolSetting(t, "status_bar", true).collectAsState(initial = true).value
    ) { scope.launch { p.setBool(t, "status_bar", it) } }

    ThemeWallpaperSection(
        prefs = p,
        theme = t,
        names = listOf(
            "wallpaper_freescreen_1",
            "wallpaper_freescreen_2",
            "wallpaper_freescreen_3",
            "wallpaper_freescreen_4"
        ),
        defaultRaw = FreescreenWallpaperName
    )
}
