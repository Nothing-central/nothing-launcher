package com.nothing.launcher.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore by preferencesDataStore(name = "nothing_launcher")

class LauncherPreferences(private val context: Context) {
    val selectedTheme: Flow<ThemeId?> = context.launcherDataStore.data.map { ThemeId.from(it[THEME]) }
    val wallpaper: Flow<String?> = context.launcherDataStore.data.map { it[WALLPAPER] }
    val recentPackages: Flow<List<String>> = context.launcherDataStore.data.map { it[RECENTS].orEmpty().split(',').filter(String::isNotBlank) }

    suspend fun selectTheme(theme: ThemeId) { context.launcherDataStore.edit { it[THEME] = theme.name } }
    suspend fun setWallpaper(uri: String?) {
        context.launcherDataStore.edit { if (uri == null) it.remove(WALLPAPER) else it[WALLPAPER] = uri }
    }
    suspend fun recordLaunch(packageName: String) {
        context.launcherDataStore.edit { prefs ->
            val recents = prefs[RECENTS].orEmpty().split(',').filter(String::isNotBlank).toMutableList()
            recents.remove(packageName)
            recents.add(0, packageName)
            prefs[RECENTS] = recents.take(16).joinToString(",")
        }
    }

    // Cached so a recomposition hands back the same Flow instance. A fresh flow per call
    // restarts every collector (and its DataStore read) on each frame.
    private val stringFlows = mutableMapOf<String, Flow<String>>()
    private val intFlows = mutableMapOf<String, Flow<Int>>()
    private val boolFlows = mutableMapOf<String, Flow<Boolean>>()

    fun stringSetting(theme: ThemeId, name: String, default: String): Flow<String> =
        stringFlows.getOrPut("${theme.key}_$name|$default") {
            context.launcherDataStore.data.map { it[stringPreferencesKey("${theme.key}_$name")] ?: default }
        }

    fun intSetting(theme: ThemeId, name: String, default: Int): Flow<Int> =
        intFlows.getOrPut("${theme.key}_$name|$default") {
            context.launcherDataStore.data.map { it[intPreferencesKey("${theme.key}_$name")] ?: default }
        }

    fun boolSetting(theme: ThemeId, name: String, default: Boolean): Flow<Boolean> =
        boolFlows.getOrPut("${theme.key}_$name|$default") {
            context.launcherDataStore.data.map { it[booleanPreferencesKey("${theme.key}_$name")] ?: default }
        }
    suspend fun setString(theme: ThemeId, name: String, value: String) { context.launcherDataStore.edit { it[stringPreferencesKey("${theme.key}_$name")] = value } }
    suspend fun setInt(theme: ThemeId, name: String, value: Int) { context.launcherDataStore.edit { it[intPreferencesKey("${theme.key}_$name")] = value } }
    suspend fun setBool(theme: ThemeId, name: String, value: Boolean) { context.launcherDataStore.edit { it[booleanPreferencesKey("${theme.key}_$name")] = value } }

    private val appListFlows = mutableMapOf<String, Flow<*>>()

    @Suppress("UNCHECKED_CAST")
    fun renamedAppLabels(): Flow<Map<String, String>> = appListFlows.getOrPut("renames") {
        context.launcherDataStore.data.map { prefs ->
            prefs[MINIMAL_RENAMES].orEmpty().split('|').mapNotNull { entry ->
                val parts = entry.split('=', limit = 2)
                if (parts.size == 2) parts[0] to parts[1] else null
            }.toMap()
        }
    } as Flow<Map<String, String>>

    @Suppress("UNCHECKED_CAST")
    fun hiddenApps(): Flow<Set<String>> = appListFlows.getOrPut("hidden") {
        context.launcherDataStore.data.map { prefs ->
            prefs[MINIMAL_HIDDEN].orEmpty().split(',').filter(String::isNotBlank).toSet()
        }
    } as Flow<Set<String>>

    @Suppress("UNCHECKED_CAST")
    fun favoriteApps(): Flow<Set<String>> = appListFlows.getOrPut("favorites") {
        context.launcherDataStore.data.map { prefs ->
            prefs[MINIMAL_FAVORITES].orEmpty().split(',').filter(String::isNotBlank).toSet()
        }
    } as Flow<Set<String>>

    suspend fun renameApp(packageName: String, label: String?) {
        context.launcherDataStore.edit { prefs ->
            val renames = mutableMapOf<String, String>()
            prefs[MINIMAL_RENAMES].orEmpty().split('|').forEach { entry ->
                val parts = entry.split('=', limit = 2)
                if (parts.size == 2) renames[parts[0]] = parts[1]
            }
            if (label.isNullOrBlank()) renames.remove(packageName) else renames[packageName] = label
            prefs[MINIMAL_RENAMES] = renames.entries.joinToString("|") { "${it.key}=${it.value}" }
        }
    }

    suspend fun setAppHidden(packageName: String, hidden: Boolean) {
        context.launcherDataStore.edit { prefs ->
            val apps = prefs[MINIMAL_HIDDEN].orEmpty().split(',').filter(String::isNotBlank).toMutableSet()
            if (hidden) apps.add(packageName) else apps.remove(packageName)
            prefs[MINIMAL_HIDDEN] = apps.joinToString(",")
        }
    }

    suspend fun setAppFavorite(packageName: String, favorite: Boolean) {
        context.launcherDataStore.edit { prefs ->
            val apps = prefs[MINIMAL_FAVORITES].orEmpty().split(',').filter(String::isNotBlank).toMutableSet()
            if (favorite) apps.add(packageName) else apps.remove(packageName)
            prefs[MINIMAL_FAVORITES] = apps.joinToString(",")
        }
    }

    val activeCommunityTheme: Flow<String?> = context.launcherDataStore.data.map { it[ACTIVE_COMMUNITY_THEME] }

    suspend fun activeCommunityThemeName(): String? = context.launcherDataStore.data.first()[ACTIVE_COMMUNITY_THEME]

    suspend fun setActiveCommunityTheme(themeName: String?) {
        context.launcherDataStore.edit { prefs ->
            if (themeName.isNullOrBlank()) prefs.remove(ACTIVE_COMMUNITY_THEME)
            else prefs[ACTIVE_COMMUNITY_THEME] = themeName
        }
    }

    fun freescreenApps(): Flow<String> = context.launcherDataStore.data.map { it[FREESCREEN_APPS].orEmpty() }
    fun freescreenGuides(): Flow<String> = context.launcherDataStore.data.map { it[FREESCREEN_GUIDES].orEmpty() }

    suspend fun setFreescreenApps(value: String) { context.launcherDataStore.edit { it[FREESCREEN_APPS] = value } }
    suspend fun addFreescreenApp(packageName: String, x: Float, y: Float) {
        context.launcherDataStore.edit { prefs ->
            val entries = prefs[FREESCREEN_APPS].orEmpty().split(';').filter(String::isNotBlank).toMutableList()
            if (entries.any { it.substringBefore('|') == packageName }) return@edit
            entries += "$packageName|$x|$y"
            prefs[FREESCREEN_APPS] = entries.joinToString(";")
        }
    }
    suspend fun setFreescreenGuides(value: String) { context.launcherDataStore.edit { it[FREESCREEN_GUIDES] = value } }

    private companion object {
        val THEME = stringPreferencesKey("selected_theme")
        val WALLPAPER = stringPreferencesKey("wallpaper_uri")
        val RECENTS = stringPreferencesKey("recent_packages")
        val MINIMAL_RENAMES = stringPreferencesKey("minimal_app_renames")
        val MINIMAL_HIDDEN = stringPreferencesKey("minimal_hidden_apps")
        val MINIMAL_FAVORITES = stringPreferencesKey("minimal_favorite_apps")
        val FREESCREEN_APPS = stringPreferencesKey("freescreen_apps")
        val FREESCREEN_GUIDES = stringPreferencesKey("freescreen_guides")
        val ACTIVE_COMMUNITY_THEME = stringPreferencesKey("active_community_theme")
    }
}
