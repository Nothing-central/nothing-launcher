@file:OptIn(
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

package com.nothing.launcher.ui.themes.minimal

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.launcher.data.AppInfo
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.ThemeId
import com.nothing.launcher.data.WallpaperManager
import com.nothing.launcher.ui.currentAccent
import com.nothing.launcher.ui.currentFont
import com.nothing.launcher.ui.themes.AppActionsSheet
import com.nothing.launcher.ui.themes.AppLabel
import com.nothing.launcher.ui.themes.ThemeActions
import com.nothing.launcher.ui.themes.ThemeBackdrop
import com.nothing.launcher.ui.themes.ThemeStatusBar
import com.nothing.launcher.ui.themes.Paper
import com.nothing.launcher.ui.themes.appLabelOf
import com.nothing.launcher.ui.themes.rememberThemeWallpaper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

const val MinimalWallpaperName = "wallpaper_minimal_1"

/**
 * olauncher-style home: app names only, a clock, and fully configurable
 * gestures. No icons, no grid, no chrome.
 */
@Composable
fun MinimalHome(
    prefs: LauncherPreferences,
    apps: List<AppInfo>,
    actions: ThemeActions
) {
    val theme = ThemeId.MINIMAL
    ThemeStatusBar(prefs, theme)
    val context = LocalContext.current
    val accent = currentAccent()

    val count by prefs.intSetting(theme, "home_count", 6).collectAsState(initial = 6)
    val alignment by prefs.stringSetting(theme, "alignment", "center")
        .collectAsState(initial = "center")
    val showTime by prefs.boolSetting(theme, "show_time", true).collectAsState(initial = true)
    val showDate by prefs.boolSetting(theme, "show_date", true).collectAsState(initial = true)
    val is24 by prefs.boolSetting(theme, "clock_24h", false).collectAsState(initial = false)
    val dateFormat by prefs.stringSetting(theme, "date_format", "day_month")
        .collectAsState(initial = "day_month")
    val textSize by prefs.stringSetting(theme, "text_size", "medium")
        .collectAsState(initial = "medium")
    val textColorMode by prefs.stringSetting(theme, "text_color", "auto")
        .collectAsState(initial = "auto")
    val clockTap by prefs.stringSetting(theme, "clock_tap", "none")
        .collectAsState(initial = "none")
    val swipeUp by prefs.stringSetting(theme, "swipe_up", "app drawer")
        .collectAsState(initial = "app drawer")
    val swipeDown by prefs.stringSetting(theme, "swipe_down", "notifications")
        .collectAsState(initial = "notifications")
    val swipeLeft by prefs.stringSetting(theme, "swipe_left", "none")
        .collectAsState(initial = "none")
    val swipeRight by prefs.stringSetting(theme, "swipe_right", "none")
        .collectAsState(initial = "none")
    val doubleTap by prefs.stringSetting(theme, "double_tap", "lock")
        .collectAsState(initial = "lock")
    val dailyWallpaper by prefs.boolSetting(theme, "daily_wallpaper", false)
        .collectAsState(initial = false)
    val wallpaperCategory by prefs.stringSetting(theme, "wallpaper_category", "random")
        .collectAsState(initial = "random")

    val hidden by prefs.hiddenApps().collectAsState(initial = emptySet())
    val favorites by prefs.favoriteApps().collectAsState(initial = emptySet())
    val renames by prefs.renamedAppLabels().collectAsState(initial = emptyMap())
    val recents by prefs.recentPackages.collectAsState(initial = emptyList())

    val wallpaper = rememberThemeWallpaper(prefs, theme, MinimalWallpaperName)
    val autoTint = remember(wallpaper) {
        WallpaperManager.textColorFrom(wallpaper?.asAndroidBitmap())
    }
    val textColor = when (textColorMode) {
        "white" -> Paper
        "gold" -> accent
        else -> autoTint
    }
    val fontSize = when (textSize) {
        "small" -> 19
        "large" -> 28
        else -> 23
    }
    val horizontal = when (alignment) {
        "left" -> Alignment.Start
        "right" -> Alignment.End
        else -> Alignment.CenterHorizontally
    }

    val visible = remember(apps, hidden) { apps.filterNot { hidden.contains(it.packageName) } }
    val homeApps = remember(visible, favorites, recents, count) {
        val byPackage = visible.associateBy { it.packageName }
        val pinned = favorites.mapNotNull { byPackage[it] }
        val frequent = recents.mapNotNull { byPackage[it] }
        val rest = visible.filterNot { favorites.contains(it.packageName) || recents.contains(it.packageName) }
        (pinned + frequent + rest).distinctBy { it.packageName }.take(count)
    }

    var selected by remember { mutableStateOf<AppInfo?>(null) }

    LaunchedEffect(dailyWallpaper, wallpaperCategory) {
        fetchDailyWallpaperIfNeeded(context, prefs, dailyWallpaper, wallpaperCategory)
    }

    ThemeBackdrop(prefs, theme, MinimalWallpaperName) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .pointerInput(swipeUp, swipeDown) {
                    var drag = 0f
                    detectVerticalDragGestures(
                        onVerticalDrag = { _, amount -> drag += amount },
                        onDragEnd = {
                            if (drag < -60f) actions.perform(swipeUp)
                            if (drag > 60f) actions.perform(swipeDown)
                            drag = 0f
                        }
                    )
                }
                .pointerInput(swipeLeft, swipeRight) {
                    var drag = 0f
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, amount -> drag += amount },
                        onDragEnd = {
                            if (drag < -60f) actions.perform(swipeLeft)
                            if (drag > 60f) actions.perform(swipeRight)
                            drag = 0f
                        }
                    )
                }
                .pointerInput(doubleTap) {
                    detectTapGestures(onDoubleTap = { actions.perform(doubleTap) })
                }
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(28.dp))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = horizontal) {
                if (showTime) {
                    MinimalClockText(
                        color = textColor,
                        size = 34,
                        is24Hour = is24,
                        modifier = Modifier.combinedClickable(
                            onClick = { actions.perform(clockTap) },
                            onLongClick = { actions.openSettings() }
                        )
                    )
                }
                if (showDate) {
                    Text(
                        formatMinimalDate(dateFormat),
                        color = textColor.copy(alpha = .75f),
                        fontSize = 13.sp,
                        fontFamily = currentFont(),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(40.dp))

            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = horizontal,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                homeApps.forEach { app ->
                    val label = appLabelOf(app, renames)
                    AppLabel(
                        text = label,
                        color = textColor,
                        fontSize = fontSize,
                        modifier = Modifier
                            .combinedClickable(
                                onClick = { actions.launch(app) },
                                onLongClick = { selected = app }
                            )
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }

            Spacer(Modifier.weight(1f))
            Text(
                "Swipe up for all apps",
                color = textColor.copy(alpha = .35f),
                fontSize = 11.sp,
                fontFamily = currentFont(),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .combinedClickable(
                        onClick = { actions.openDrawer() },
                        onLongClick = { actions.openSettings() }
                    )
                    .padding(vertical = 18.dp)
            )
        }

        selected?.let { app ->
            AppActionsSheet(
                app = app,
                prefs = prefs,
                actions = actions,
                label = appLabelOf(app, renames),
                isFavorite = favorites.contains(app.packageName),
                onDismiss = { selected = null }
            )
        }
    }
}

@Composable
fun MinimalClockText(
    color: androidx.compose.ui.graphics.Color,
    size: Int,
    is24Hour: Boolean,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            kotlinx.coroutines.delay(1000)
        }
    }
    Text(
        SimpleDateFormat(if (is24Hour) "HH:mm" else "h:mm", Locale.getDefault())
            .format(Date(now)),
        color = color,
        fontSize = size.sp,
        fontWeight = FontWeight.Light,
        fontFamily = currentFont(),
        modifier = modifier
    )
}

fun formatMinimalDate(style: String): String {
    val pattern = when (style) {
        "month_day" -> "MMMM d"
        "day_month_year" -> "d MMMM yyyy"
        else -> "d MMMM"
    }
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
}

@Suppress("unused")
private fun Float.sameAs(other: Float) = abs(this - other) < 0.5f
