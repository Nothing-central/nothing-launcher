@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.nothing.launcher.ui.themes.ghost

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.launcher.data.AppInfo
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.ThemeId
import com.nothing.launcher.ui.currentAccent
import com.nothing.launcher.ui.currentBackground
import com.nothing.launcher.ui.currentFont
import com.nothing.launcher.ui.themes.AppActionsSheet
import com.nothing.launcher.ui.themes.AppLabel
import com.nothing.launcher.ui.themes.ThemeActions
import com.nothing.launcher.ui.themes.appLabelOf
import kotlinx.coroutines.launch

/**
 * The Ghost search overlay: gold text on a flat background, no borders, no
 * icons. A dot lists every installed app.
 */
@Composable
fun GhostSearch(
    prefs: LauncherPreferences,
    apps: List<AppInfo>,
    actions: ThemeActions,
    onDismiss: () -> Unit
) {
    val theme = ThemeId.GHOST
    val accent = currentAccent()
    val background = currentBackground()
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()

    val position by prefs.stringSetting(theme, "search_position", "bottom")
        .collectAsState(initial = "bottom")
    val hidden by prefs.hiddenApps().collectAsState(initial = emptySet())
    val favorites by prefs.favoriteApps().collectAsState(initial = emptySet())
    val renames by prefs.renamedAppLabels().collectAsState(initial = emptyMap())

    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<AppInfo?>(null) }

    val visible = remember(apps, hidden) {
        apps.filterNot { hidden.contains(it.packageName) }.sortedBy { it.label.lowercase() }
    }
    val results = remember(query, visible, renames, favorites) {
        when {
            query == "." -> visible
            query.isBlank() -> visible.filter { favorites.contains(it.packageName) }
            else -> visible.filter { appLabelOf(it, renames).contains(query, true) }
        }
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
        keyboard?.show()
    }

    BackHandler { onDismiss() }

    Box(
        Modifier
            .fillMaxSize()
            .background(background)
            .imePadding()
            .statusBarsPadding()
            .pointerInput(Unit) {
                var drag = 0f
                detectVerticalDragGestures(
                    onVerticalDrag = { _, amount -> drag += amount },
                    onDragEnd = {
                        if (drag > 90f) onDismiss()
                        drag = 0f
                    }
                )
            }
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            contentAlignment = if (position == "center") Alignment.Center else Alignment.BottomCenter
        ) {
            Column(Modifier.fillMaxWidth()) {
                if (query.isBlank() && results.isEmpty()) {
                    Text(
                        "Type to search  ·  . for everything",
                        color = accent.copy(alpha = .35f),
                        fontSize = 12.sp,
                        fontFamily = currentFont(),
                        modifier = Modifier.padding(bottom = 14.dp)
                    )
                }
                if (results.isNotEmpty()) {
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 330.dp)) {
                        items(results, key = { "${it.packageName}-${it.activityName}" }) { app ->
                            GhostResultRow(
                                label = appLabelOf(app, renames),
                                accent = accent,
                                onClick = {
                                    actions.launch(app)
                                    onDismiss()
                                },
                                onLongPress = { selected = app }
                            )
                        }
                    }
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(background)
                        .padding(vertical = 14.dp)
                        .focusRequester(focusRequester),
                    textStyle = TextStyle(color = accent, fontSize = 22.sp, fontFamily = currentFont()),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
                )
            }
        }

        selected?.let { app ->
            AppActionsSheet(
                app = app,
                prefs = prefs,
                actions = actions,
                label = appLabelOf(app, renames),
                isFavorite = favorites.contains(app.packageName),
                allowFavorite = false,
                onDismiss = { selected = null }
            )
        }
    }
}

@Composable
private fun GhostResultRow(
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    AppLabel(
        text = label,
        color = accent,
        fontSize = 20,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongPress)
            .padding(vertical = 10.dp)
    )
}
