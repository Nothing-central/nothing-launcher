@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.nothing.launcher.ui.themes.search

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.launcher.data.AppInfo
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.ThemeId
import com.nothing.launcher.ui.currentAccent
import com.nothing.launcher.ui.currentFont
import com.nothing.launcher.ui.themes.AppActionsSheet
import com.nothing.launcher.ui.themes.ThemeActions
import com.nothing.launcher.ui.themes.ThemeBackdrop
import com.nothing.launcher.ui.themes.ThemeStatusBar
import com.nothing.launcher.ui.themes.appLabelOf
import kotlinx.coroutines.launch

const val SearchWallpaperName = "wallpaper_search_1"

/**
 * KISS-style home: the screen is the search field. Results are plain gold text
 * ordered by how often they are launched, with favourites pinned on top.
 */
@Composable
fun SearchHome(
    prefs: LauncherPreferences,
    apps: List<AppInfo>,
    actions: ThemeActions
) {
    val theme = ThemeId.SEARCH
    ThemeStatusBar(prefs, theme)
    val accent = currentAccent()
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()

    val showFavorites by prefs.boolSetting(theme, "show_favorites", true)
        .collectAsState(initial = true)
    val showHistory by prefs.boolSetting(theme, "show_history", true)
        .collectAsState(initial = true)
    val resultCount by prefs.intSetting(theme, "result_count", 8).collectAsState(initial = 8)
    val keyboardAuto by prefs.boolSetting(theme, "keyboard_auto", true)
        .collectAsState(initial = true)
    val showPackageHint by prefs.boolSetting(theme, "package_hint", false)
        .collectAsState(initial = false)
    val swipeLeftAction by prefs.stringSetting(theme, "swipe_left", "none")
        .collectAsState(initial = "none")
    val swipeRightAction by prefs.stringSetting(theme, "swipe_right", "none")
        .collectAsState(initial = "none")

    val hidden by prefs.hiddenApps().collectAsState(initial = emptySet())
    val favorites by prefs.favoriteApps().collectAsState(initial = emptySet())
    val renames by prefs.renamedAppLabels().collectAsState(initial = emptyMap())
    val recents by prefs.recentPackages.collectAsState(initial = emptyList())

    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<AppInfo?>(null) }

    LaunchedEffect(Unit) {
        if (keyboardAuto) {
            runCatching { focusRequester.requestFocus() }
            keyboard?.show()
        }
    }

    BackHandler(enabled = query.isNotEmpty()) { query = "" }

    val visible = remember(apps, hidden) { apps.filterNot { hidden.contains(it.packageName) } }
    val byUsage = remember(visible, recents) {
        val ranking = recents.withIndex().associate { it.value to it.index }
        visible.sortedWith(
            compareBy({ ranking[it.packageName] ?: Int.MAX_VALUE }, { it.label.lowercase() })
        )
    }
    val matches = remember(query, byUsage, resultCount) {
        if (query.isBlank()) emptyList()
        else byUsage.filter { appLabelOf(it, renames).contains(query.trim(), true) }.take(resultCount)
    }
    val pinned = remember(byUsage, favorites, showFavorites, resultCount) {
        if (!showFavorites) emptyList()
        else byUsage.filter { favorites.contains(it.packageName) }.take(resultCount)
    }
    val history = remember(byUsage, recents, showHistory, favorites, resultCount) {
        if (!showHistory) emptyList()
        else byUsage.filter { recents.contains(it.packageName) && !favorites.contains(it.packageName) }
            .take(resultCount)
    }

    fun runRowAction(action: String, app: AppInfo) {
        when (action) {
            "rename", "app info" -> selected = app
            "favorite" -> scope.launch {
                prefs.setAppFavorite(app.packageName, !favorites.contains(app.packageName))
            }
            "hide" -> scope.launch { prefs.setAppHidden(app.packageName, true) }
            "none" -> Unit
            else -> actions.perform(action)
        }
    }

    ThemeBackdrop(prefs, theme, SearchWallpaperName) {
        Column(
            Modifier
                .fillMaxSize()
                .imePadding()
                .statusBarsPadding()
                // Long press the empty area to reach Settings; without it this theme
                // has no way back to the theme switcher.
                .pointerInput(Unit) { detectTapGestures(onLongPress = { actions.openSettings() }) }
                .padding(horizontal = 20.dp)
        ) {
            SearchBar(
                query = query,
                onQueryChange = { query = it },
                accent = accent,
                focusRequester = focusRequester,
                modifier = Modifier.padding(top = 26.dp)
            )

            if (query.isBlank()) {
                if (pinned.isNotEmpty()) {
                    SearchResults(
                        results = pinned,
                        labelOf = { appLabelOf(it, renames) },
                        showPackageHint = showPackageHint,
                        onLaunch = actions.launch,
                        onLongPress = { selected = it },
                        onSwipeLeft = { runRowAction(swipeLeftAction, it) },
                        onSwipeRight = { runRowAction(swipeRightAction, it) },
                        sectionLabel = "Favourites"
                    )
                }
                if (history.isNotEmpty()) {
                    SearchResults(
                        results = history,
                        labelOf = { appLabelOf(it, renames) },
                        showPackageHint = showPackageHint,
                        onLaunch = actions.launch,
                        onLongPress = { selected = it },
                        onSwipeLeft = { runRowAction(swipeLeftAction, it) },
                        onSwipeRight = { runRowAction(swipeRightAction, it) },
                        sectionLabel = "Recent"
                    )
                }
                if (pinned.isEmpty() && history.isEmpty()) {
                    Text(
                        "Type a name. A single match opens on its own.",
                        color = accent.copy(alpha = .4f),
                        fontSize = 12.sp,
                        fontFamily = currentFont(),
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }
            } else {
                SearchResults(
                    results = matches,
                    labelOf = { appLabelOf(it, renames) },
                    showPackageHint = showPackageHint,
                    onLaunch = actions.launch,
                    onLongPress = { selected = it },
                    onSwipeLeft = { runRowAction(swipeLeftAction, it) },
                    onSwipeRight = { runRowAction(swipeRightAction, it) }
                )
                if (matches.isEmpty()) {
                    Text(
                        "No app matches \"$query\"",
                        color = accent.copy(alpha = .5f),
                        fontSize = 14.sp,
                        fontFamily = currentFont(),
                        modifier = Modifier.padding(top = 18.dp)
                    )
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
                onDismiss = { selected = null }
            )
        }
    }
}
