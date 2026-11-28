@file:OptIn(
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

package com.nothing.launcher.ui.themes.minimal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
import com.nothing.launcher.ui.themes.ThemeActions
import com.nothing.launcher.ui.themes.ThemeBackdrop
import com.nothing.launcher.ui.themes.ThemeStatusBar
import com.nothing.launcher.ui.themes.appLabelOf

/**
 * Plain-text app drawer: search on top, favourites pinned first, hidden apps
 * excluded, long press for the full app sheet.
 */
@Composable
fun MinimalAppDrawer(
    apps: List<AppInfo>,
    prefs: LauncherPreferences,
    actions: ThemeActions,
    onBack: () -> Unit
) {
    val theme = ThemeId.MINIMAL
    ThemeStatusBar(prefs, theme)
    val accent = currentAccent()
    val keyboard = LocalSoftwareKeyboardController.current

    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<AppInfo?>(null) }
    val hidden by prefs.hiddenApps().collectAsState(initial = emptySet())
    val favorites by prefs.favoriteApps().collectAsState(initial = emptySet())
    val renames by prefs.renamedAppLabels().collectAsState(initial = emptyMap())
    val textSize by prefs.stringSetting(theme, "text_size", "medium")
        .collectAsState(initial = "medium")
    val showSearch by prefs.boolSetting(theme, "drawer_search", true)
        .collectAsState(initial = true)

    val fontSize = when (textSize) {
        "small" -> 15
        "large" -> 21
        else -> 17
    }

    BackHandler { onBack() }

    ThemeBackdrop(prefs, theme, MinimalWallpaperName) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                Text(
                    "‹",
                    color = accent,
                    fontSize = 34.sp,
                    modifier = Modifier
                        .combinedClickable(onClick = onBack, onLongClick = onBack)
                        .padding(end = 12.dp)
                )
                Text("All apps", color = accent, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }

            if (showSearch) {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = accent,
                        fontSize = 17.sp,
                        fontFamily = currentFont()
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x990F0F0F), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            Text(
                                "Search apps",
                                color = Color.Gray,
                                fontSize = 16.sp,
                                fontFamily = currentFont()
                            )
                        }
                        inner()
                    }
                )
                androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 10.dp))
            }

            val visible = remember(apps, hidden) {
                apps.filterNot { hidden.contains(it.packageName) }
            }
            val filtered = remember(visible, query) {
                if (query.isBlank()) visible
                else visible.filter { appLabelOf(it, renames).contains(query.trim(), true) }
            }

            LazyColumn(Modifier.fillMaxSize()) {
                if (query.isBlank() && favorites.isNotEmpty()) {
                    val pinned = filtered.filter { favorites.contains(it.packageName) }
                    item {
                        Text(
                            "Favourites",
                            color = accent.copy(alpha = .55f),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 14.dp, bottom = 4.dp)
                        )
                    }
                    items(pinned, key = { "fav-${it.packageName}-${it.activityName}" }) { app ->
                        DrawerRow(
                            label = renames[app.packageName] ?: app.label,
                            fontSize = fontSize,
                            accent = accent,
                            onClick = { actions.launch(app) },
                            onLongPress = { selected = app }
                        )
                    }
                    item {
                        Text(
                            "All apps",
                            color = accent.copy(alpha = .55f),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                        )
                    }
                    val rest = filtered.filterNot { favorites.contains(it.packageName) }
                    items(rest, key = { "${it.packageName}-${it.activityName}" }) { app ->
                        DrawerRow(
                            label = renames[app.packageName] ?: app.label,
                            fontSize = fontSize,
                            accent = accent,
                            onClick = { actions.launch(app) },
                            onLongPress = { selected = app }
                        )
                    }
                } else {
                    items(filtered, key = { "${it.packageName}-${it.activityName}" }) { app ->
                        DrawerRow(
                            label = renames[app.packageName] ?: app.label,
                            fontSize = fontSize,
                            accent = accent,
                            onClick = { actions.launch(app) },
                            onLongPress = { selected = app }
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
                isFavorite = favorites.contains(app.packageName),
                onDismiss = { selected = null },
                extra = {
                    androidx.compose.material3.TextButton(onClick = {
                        keyboard?.hide()
                        selected = null
                        onBack()
                    }) {
                        Text("Close drawer", color = accent, fontSize = 15.sp)
                    }
                }
            )
        }
    }
}

@Composable
private fun DrawerRow(
    label: String,
    fontSize: Int,
    accent: Color,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    AppLabel(
        text = label,
        color = accent,
        fontSize = fontSize,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongPress)
            .padding(vertical = 11.dp)
    )
}
