package com.nothing.launcher.ui.themes.ghost

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import com.nothing.launcher.data.AppInfo
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.ThemeId
import com.nothing.launcher.ui.themes.ThemeActions
import com.nothing.launcher.ui.themes.ThemeBackdrop
import com.nothing.launcher.ui.themes.ThemeStatusBar

const val GhostWallpaperName = "wallpaper_ghost_1"

/**
 * Nothing but wallpaper. Tap opens search, long press opens settings, and the
 * left/right swipes run their configured actions.
 */
@Composable
fun GhostHome(
    prefs: LauncherPreferences,
    apps: List<AppInfo>,
    actions: ThemeActions
) {
    val theme = ThemeId.GHOST
    ThemeStatusBar(prefs, theme)
    val swipeLeft by prefs.stringSetting(theme, "swipe_left", "none")
        .collectAsState(initial = "none")
    val swipeRight by prefs.stringSetting(theme, "swipe_right", "none")
        .collectAsState(initial = "none")

    var searching by remember { mutableStateOf(false) }

    ThemeBackdrop(prefs, theme, GhostWallpaperName) {
        androidx.compose.foundation.layout.Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { searching = true },
                        onLongPress = { actions.openSettings() }
                    )
                }
                .then(
                    Modifier.pointerInput(swipeLeft, swipeRight) {
                        var drag = 0f
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { _, amount -> drag += amount },
                            onDragEnd = {
                                if (drag < -70f) actions.perform(swipeLeft)
                                if (drag > 70f) actions.perform(swipeRight)
                                drag = 0f
                            }
                        )
                    }
                )
        )

        if (searching) {
            GhostSearch(
                prefs = prefs,
                apps = apps,
                actions = actions,
                onDismiss = { searching = false }
            )
        }
    }
}
