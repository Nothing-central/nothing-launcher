@file:OptIn(
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

package com.nothing.launcher.ui.themes.icons

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.nothing.launcher.data.AppInfo
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.ThemeId
import com.nothing.launcher.ui.themes.ThemeActions
import com.nothing.launcher.ui.themes.ThemeAppIcon
import com.nothing.launcher.ui.themes.ThemeBackdrop
import com.nothing.launcher.ui.themes.ThemeStatusBar

const val IconsWallpaperName = "wallpaper_icons_1"

/**
 * Icon grid with no labels. Swipe up opens the text app drawer, long press
 * opens app info.
 */
@Composable
fun IconsHome(
    prefs: LauncherPreferences,
    apps: List<AppInfo>,
    actions: ThemeActions
) {
    val theme = ThemeId.ICONS
    ThemeStatusBar(prefs, theme)

    val columns by prefs.intSetting(theme, "columns", 4).collectAsState(initial = 4)
    val iconSizeChoice by prefs.stringSetting(theme, "icon_size", "medium")
        .collectAsState(initial = "medium")
    val hidden by prefs.hiddenApps().collectAsState(initial = emptySet())

    val iconSize = when (iconSizeChoice) {
        "small" -> 38
        "large" -> 62
        else -> 50
    }
    val visible = remember(apps, hidden) { apps.filterNot { hidden.contains(it.packageName) } }

    ThemeBackdrop(prefs, theme, IconsWallpaperName) {
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    var drag = 0f
                    detectVerticalDragGestures(
                        onVerticalDrag = { _, amount -> drag += amount },
                        onDragEnd = {
                            if (drag < -90f) actions.openDrawer()
                            drag = 0f
                        }
                    )
                }
                // Long press between icons opens Settings so the theme is not a dead end.
                .pointerInput(Unit) { detectTapGestures(onLongPress = { actions.openSettings() }) }
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns.coerceIn(3, 5)),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(visible, key = { "${it.packageName}-${it.activityName}" }) { app ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .combinedClickable(
                                onClick = { actions.launch(app) },
                                onLongClick = { actions.appInfo(app) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemeAppIcon(app, iconSize.dp, corner = 14.dp)
                    }
                }
            }
        }
    }
}
