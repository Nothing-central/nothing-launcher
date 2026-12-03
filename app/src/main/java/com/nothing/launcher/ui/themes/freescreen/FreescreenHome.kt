@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.nothing.launcher.ui.themes.freescreen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.launcher.data.AppInfo
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.ThemeId
import com.nothing.launcher.ui.currentAccent
import com.nothing.launcher.ui.themes.AppLabel
import com.nothing.launcher.ui.themes.AppActionsSheet
import com.nothing.launcher.ui.themes.ThemeActions
import com.nothing.launcher.ui.themes.ThemeBackdrop
import com.nothing.launcher.ui.themes.ThemeStatusBar
import com.nothing.launcher.ui.themes.appLabelOf
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

const val FreescreenWallpaperName = "wallpaper_freescreen_1"

/** Absolute placement of one app, stored as a fraction of the canvas. */
private data class PlacedApp(val packageName: String, val x: Float, val y: Float)

@Composable
fun FreescreenHome(
    prefs: LauncherPreferences,
    apps: List<AppInfo>,
    actions: ThemeActions
) {
    val theme = ThemeId.FREESCREEN
    ThemeStatusBar(prefs, theme)
    val accent = currentAccent()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val iconSizeChoice by prefs.stringSetting(theme, "icon_size", "medium")
        .collectAsState(initial = "medium")
    val showLabels by prefs.boolSetting(theme, "labels", true).collectAsState(initial = true)
    val labelSize by prefs.intSetting(theme, "label_size", 12).collectAsState(initial = 12)
    val hidden by prefs.hiddenApps().collectAsState(initial = emptySet())
    val renames by prefs.renamedAppLabels().collectAsState(initial = emptyMap())
    val stored by prefs.stringSetting(theme, "positions", "").collectAsState(initial = "")

    val iconSize = when (iconSizeChoice) {
        "small" -> 38
        "large" -> 68
        else -> 52
    }

    var editMode by remember { mutableStateOf(false) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var placed by remember(stored) { mutableStateOf(parsePositions(stored)) }
    var selected by remember { mutableStateOf<AppInfo?>(null) }
    var optionsFor by remember { mutableStateOf<AppInfo?>(null) }
    var addingApps by remember { mutableStateOf(false) }

    fun persist(list: List<PlacedApp>) {
        scope.launch { prefs.setString(theme, "positions", serializePositions(list)) }
    }

    val visibleApps = remember(apps, hidden) { apps.filterNot { hidden.contains(it.packageName) } }

    ThemeBackdrop(prefs, theme, FreescreenWallpaperName) {
        Box(
            Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .combinedClickable(
                    onClick = { if (editMode) editMode = false },
                    onLongClick = { editMode = true }
                )
        ) {
            placed.forEach { item ->
                val app = visibleApps.firstOrNull { it.packageName == item.packageName }
                    ?: apps.firstOrNull { it.packageName == item.packageName }
                    ?: return@forEach
                var position by remember(item.packageName, item.x, item.y) {
                    mutableStateOf(Offset(item.x, item.y))
                }
                val pxX = position.x * canvasSize.width
                val pxY = position.y * canvasSize.height

                FreescreenIcon(
                    app = app,
                    label = appLabelOf(app, renames),
                    iconSize = iconSize,
                    labelSize = labelSize,
                    showLabel = showLabels,
                    editMode = editMode,
                    accent = accent,
                    modifier = Modifier
                        .offset { IntOffset(pxX.roundToInt(), pxY.roundToInt()) }
                        .pointerInput(app.packageName, editMode, canvasSize) {
                            detectDragGestures(
                                onDrag = { change, drag ->
                                    if (!editMode || canvasSize == IntSize.Zero) return@detectDragGestures
                                    change.consume()
                                    position = Offset(
                                        (position.x + drag.x / canvasSize.width).coerceIn(0f, 1f),
                                        (position.y + drag.y / canvasSize.height).coerceIn(0f, 1f)
                                    )
                                },
                                onDragEnd = {
                                    if (editMode) {
                                        placed = placed.map {
                                            if (it.packageName == app.packageName) {
                                                it.copy(x = position.x, y = position.y)
                                            } else it
                                        }
                                        persist(placed)
                                    }
                                }
                            )
                        }
                        .combinedClickable(
                            onClick = {
                                if (editMode) {
                                    selected = app
                                } else {
                                    actions.launch(app)
                                }
                            },
                            onLongClick = {
                                if (editMode) optionsFor = app else editMode = true
                            }
                        )
                )
            }

            if (editMode) {
                Row(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 26.dp)
                        .background(androidx.compose.ui.graphics.Color(0xCC141414), RoundedCornerShape(24.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { addingApps = true }) {
                        Text("Add app", color = accent, fontSize = 13.sp)
                    }
                    TextButton(onClick = { editMode = false; actions.openSettings() }) {
                        Text("Settings", color = accent, fontSize = 13.sp)
                    }
                    TextButton(onClick = { editMode = false }) {
                        Text("Done", color = accent, fontSize = 13.sp)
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
                onDismiss = { selected = null },
                allowFavorite = false,
                extra = {
                    TextButton(onClick = {
                        placed = placed.filterNot { it.packageName == app.packageName }
                        persist(placed)
                        selected = null
                    }) {
                        Text("Remove from screen", color = accent, fontSize = 15.sp)
                    }
                }
            )
        }

        optionsFor?.let { app ->
            AlertDialog(
                onDismissRequest = { optionsFor = null },
                title = { Text(appLabelOf(app, renames)) },
                text = { Text("Manage this icon on the free canvas.") },
                confirmButton = {
                    TextButton(onClick = {
                        placed = placed.filterNot { it.packageName == app.packageName }
                        persist(placed)
                        optionsFor = null
                    }) { Text("Remove") }
                },
                dismissButton = { TextButton(onClick = { optionsFor = null }) { Text("Cancel") } }
            )
        }

        if (addingApps) {
            ModalBottomSheet(
                onDismissRequest = { addingApps = false },
                containerColor = androidx.compose.ui.graphics.Color(0xFF0A0A0A)
            ) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
                    Text(
                        "Add to screen",
                        color = accent,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                    LazyColumn(Modifier.fillMaxWidth()) {
                        items(visibleApps.filterNot { app -> placed.any { it.packageName == app.packageName } }) { app ->
                            val label = appLabelOf(app, renames)
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        placed = placed + PlacedApp(app.packageName, 0.5f, 0.5f)
                                        persist(placed)
                                        addingApps = false
                                    }
                                    .padding(horizontal = 18.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                com.nothing.launcher.ui.themes.ThemeAppIcon(app, 30.dp)
                                AppLabel(
                                    text = label,
                                    color = accent,
                                    fontSize = 16,
                                    modifier = Modifier.padding(start = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (density.density <= 0f) Unit
}

private fun parsePositions(raw: String): List<PlacedApp> {
    if (raw.isBlank()) return emptyList()
    return raw.split(';').mapNotNull { entry ->
        val parts = entry.split('|')
        if (parts.size == 3 && parts[0].isNotBlank()) {
            PlacedApp(parts[0], parts[1].toFloatOrNull() ?: .5f, parts[2].toFloatOrNull() ?: .5f)
        } else null
    }
}

private fun serializePositions(list: List<PlacedApp>): String =
    list.joinToString(";") { "${it.packageName}|${it.x}|${it.y}" }
