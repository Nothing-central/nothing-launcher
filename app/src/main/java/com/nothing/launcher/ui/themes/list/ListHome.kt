@file:OptIn(
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

package com.nothing.launcher.ui.themes.list

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.launcher.data.AppInfo
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.ThemeId
import com.nothing.launcher.ui.currentAccent
import com.nothing.launcher.ui.currentFont
import com.nothing.launcher.ui.themes.AppActionsSheet
import com.nothing.launcher.ui.themes.AppLabel
import com.nothing.launcher.ui.themes.Paper
import com.nothing.launcher.ui.themes.ThemeActions
import com.nothing.launcher.ui.themes.ThemeBackdrop
import com.nothing.launcher.ui.themes.ThemeStatusBar
import com.nothing.launcher.ui.themes.appLabelOf
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val ListWallpaperName = "wallpaper_list_1"

private sealed interface ListEntry {
    data class Header(val letter: String) : ListEntry
    data class App(val app: AppInfo) : ListEntry
}

/**
 * Grace-style list home: one tall clock, then every app alphabetically with
 * section headers and a drag scrubber on the right edge.
 */
@Composable
fun ListHome(
    prefs: LauncherPreferences,
    apps: List<AppInfo>,
    actions: ThemeActions
) {
    val theme = ThemeId.LIST
    ThemeStatusBar(prefs, theme)
    val accent = currentAccent()
    val scope = rememberCoroutineScope()
    val state = rememberLazyListState()

    val clockSizeChoice by prefs.stringSetting(theme, "clock_size", "medium")
        .collectAsState(initial = "medium")
    val showClock by prefs.boolSetting(theme, "show_clock", true).collectAsState(initial = true)
    val textSizeChoice by prefs.stringSetting(theme, "text_size", "medium")
        .collectAsState(initial = "medium")
    val showHeaders by prefs.boolSetting(theme, "section_headers", true)
        .collectAsState(initial = true)
    val swipeLeft by prefs.stringSetting(theme, "swipe_left", "none")
        .collectAsState(initial = "none")
    val swipeRight by prefs.stringSetting(theme, "swipe_right", "none")
        .collectAsState(initial = "none")
    val is24 by prefs.boolSetting(theme, "clock_24h", false).collectAsState(initial = false)

    val hidden by prefs.hiddenApps().collectAsState(initial = emptySet())
    val renames by prefs.renamedAppLabels().collectAsState(initial = emptyMap())

    var selected by remember { mutableStateOf<AppInfo?>(null) }
    var railHeight by remember { mutableStateOf(0) }

    val clockPx = when (clockSizeChoice) {
        "small" -> 40
        "large" -> 74
        else -> 56
    }
    val rowPx = when (textSizeChoice) {
        "small" -> 15
        "large" -> 21
        else -> 17
    }

    val visible = remember(apps, hidden) {
        apps.filterNot { hidden.contains(it.packageName) }
            .sortedBy { appLabelOf(it, renames).lowercase() }
    }
    val sections = remember(visible, renames) {
        visible.groupBy { app ->
            appLabelOf(app, renames).firstOrNull()?.uppercaseChar()?.takeIf(Char::isLetter)?.toString() ?: "#"
        }.toSortedMap()
    }
    val entries = remember(sections, showHeaders) {
        buildList {
            sections.forEach { (letter, sectionApps) ->
                if (showHeaders) add(ListEntry.Header(letter))
                sectionApps.forEach { add(ListEntry.App(it)) }
            }
        }
    }
    val letters = remember(sections) { sections.keys.toList() }
    val firstIndexForLetter = remember(sections, showHeaders) {
        var index = 0
        buildMap {
            sections.forEach { (letter, sectionApps) ->
                put(letter, index)
                index += (if (showHeaders) 1 else 0) + sectionApps.size
            }
        }
    }

    fun jumpTo(fraction: Float) {
        if (letters.isEmpty()) return
        val index = (fraction * letters.size).toInt().coerceIn(0, letters.size - 1)
        val target = firstIndexForLetter[letters[index]] ?: return
        scope.launch { state.scrollToItem(target) }
    }

    ThemeBackdrop(prefs, theme, ListWallpaperName) {
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(swipeLeft, swipeRight) {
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
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                LazyColumn(state = state, modifier = Modifier.fillMaxSize()) {
                    if (showClock) {
                        item(key = "clock") {
                            // Long press the clock for Settings (the only route out of this theme).
                            ListClock(clockPx, is24, accent, actions.openSettings)
                        }
                    }
                    items(entries.size, key = { index ->
                        when (val entry = entries[index]) {
                            is ListEntry.Header -> "h-${entry.letter}"
                            is ListEntry.App -> "a-${entry.app.packageName}-${entry.app.activityName}"
                        }
                    }) { index ->
                        when (val entry = entries[index]) {
                            is ListEntry.Header -> Text(
                                entry.letter,
                                color = accent.copy(alpha = .8f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = currentFont(),
                                modifier = Modifier.padding(start = 24.dp, top = 18.dp, bottom = 4.dp)
                            )
                            is ListEntry.App -> {
                                val app = entry.app
                                AppLabel(
                                    text = appLabelOf(app, renames),
                                    color = Paper,
                                    fontSize = rowPx,
                                    weight = FontWeight.Normal,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .combinedClickable(
                                            onClick = { actions.launch(app) },
                                            onLongClick = { selected = app }
                                        )
                                        .padding(start = 24.dp, end = 40.dp, top = 11.dp, bottom = 11.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (letters.size > 1) {
                Column(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .width(22.dp)
                        .height((letters.size * 18).dp)
                        .onSizeChanged { railHeight = it.height }
                        .pointerInput(letters, railHeight) {
                            detectVerticalDragGestures(
                                onDragStart = { offset ->
                                    if (railHeight > 0) jumpTo(offset.y / railHeight)
                                },
                                onVerticalDrag = { change, _ ->
                                    if (railHeight > 0) jumpTo(change.position.y / railHeight)
                                }
                            )
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    letters.forEach { letter ->
                        Text(
                            letter,
                            color = accent.copy(alpha = .7f),
                            fontSize = 9.sp,
                            fontFamily = currentFont()
                        )
                    }
                }
            }
        }

        selected?.let { app ->
            AppActionsSheet(
                app = app,
                prefs = prefs,
                actions = actions,
                label = appLabelOf(app, renames),
                isFavorite = false,
                onDismiss = { selected = null }
            )
        }
    }
}

@Composable
private fun ListClock(size: Int, is24: Boolean, accent: Color, onLongPress: () -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            kotlinx.coroutines.delay(1000)
        }
    }
    Column(
        Modifier
            .combinedClickable(onClick = {}, onLongClick = onLongPress)
            .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 10.dp)
    ) {
        Text(
            SimpleDateFormat(if (is24) "HH:mm" else "h:mm", Locale.getDefault()).format(Date(now)),
            color = accent,
            fontSize = size.sp,
            fontWeight = FontWeight.Light,
            fontFamily = currentFont()
        )
        Text(
            SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date(now)),
            color = Paper.copy(alpha = .6f),
            fontSize = 12.sp,
            fontFamily = currentFont(),
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
