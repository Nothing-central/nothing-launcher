package com.nothing.launcher.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.util.zip.ZipFile

/**
 * Installs, lists, activates and deletes community themes.
 *
 * A `.ntheme` package is a zip holding `theme.json` plus optional `icons/`,
 * `wallpapers/` and `assets/` folders. Only data is ever read from it — nothing
 * in the package is executed, and only whitelisted entry types are extracted.
 */
class CommunityThemeManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = LauncherPreferences(appContext)
    private val root: File get() = File(appContext.filesDir, THEMES_DIR)

    private val _installed = MutableStateFlow(scan())
    private val installed: Flow<List<CommunityTheme>> = _installed.asStateFlow()

    fun installedThemes(): Flow<List<CommunityTheme>> = installed

    fun activeCommunityTheme(): Flow<CommunityTheme?> =
        combine(prefs.activeCommunityTheme, installed) { name, themes ->
            themes.firstOrNull { it.name == name }
        }

    suspend fun install(context: Context, uri: Uri): Result<CommunityTheme> =
        withContext(Dispatchers.IO) {
            runCatching {
                val temp = File(context.cacheDir, "import_${System.currentTimeMillis()}.ntheme")
                try {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        temp.outputStream().use { output -> input.copyTo(output) }
                    } ?: throw IllegalArgumentException("That file could not be opened")

                    val theme = ZipFile(temp).use { zip -> readAndExtract(zip) }
                    refresh()
                    theme
                } finally {
                    temp.delete()
                }
            }
        }

    suspend fun activate(theme: CommunityTheme) {
        prefs.setActiveCommunityTheme(theme.name)
        CommunityThemeRuntime.active = theme
    }

    suspend fun deactivate() {
        prefs.setActiveCommunityTheme(null)
        CommunityThemeRuntime.active = null
    }

    suspend fun delete(theme: CommunityTheme) {
        if (prefs.activeCommunityThemeName() == theme.name) deactivate()
        theme.directory.deleteRecursively()
        refresh()
    }

    fun refresh() {
        _installed.value = scan()
    }

    private fun scan(): List<CommunityTheme> {
        val dirs = root.listFiles()?.filter { it.isDirectory } ?: return emptyList()
        return dirs.mapNotNull { dir ->
            val manifest = File(dir, MANIFEST)
            if (!manifest.isFile) return@mapNotNull null
            runCatching {
                val json = JSONObject(manifest.readText())
                val base = ThemeId.from(json.optString("base").uppercase())
                    ?: return@mapNotNull null
                CommunityTheme(
                    name = json.getString("name"),
                    author = json.optString("author", "unknown"),
                    version = json.optString("version", "1.0"),
                    base = base,
                    accentHex = json.optString("accent_color", "#FFD700"),
                    backgroundHex = json.optString("background_color", "#0A0A0A"),
                    fontPath = json.optString("font").takeIf(String::isNotBlank),
                    wallpaperPath = json.optString("wallpaper_default").takeIf(String::isNotBlank),
                    iconPack = json.optBoolean("icon_pack", false),
                    directory = dir
                )
            }.getOrNull()
        }.sortedBy { it.name.lowercase() }
    }

    private fun readAndExtract(zip: ZipFile): CommunityTheme {
        val entries = zip.entries().toList()
        val manifestEntry = entries.firstOrNull {
            !it.isDirectory && (it.name == MANIFEST || it.name.endsWith("/$MANIFEST"))
        } ?: throw IllegalArgumentException("theme.json is missing from this package")

        val prefix = manifestEntry.name.removeSuffix(MANIFEST)
        val raw = zip.getInputStream(manifestEntry).bufferedReader().use { it.readText() }
        val json = runCatching { JSONObject(raw) }
            .getOrElse { throw IllegalArgumentException("theme.json is not valid JSON") }

        val name = json.optString("name").trim()
        require(name.isNotEmpty()) { "theme.json needs a name" }
        require(name.length <= 40) { "Theme names are limited to 40 characters" }

        val base = ThemeId.from(json.optString("base").uppercase())
            ?: throw IllegalArgumentException("base must be one of MINIMAL, SEARCH, FREESCREEN, LIST, ICONS, GHOST")

        val accent = json.optString("accent_color", "#FFD700")
        val background = json.optString("background_color", "#0A0A0A")
        if (json.has("accent_color")) {
            require(CommunityTheme.isValidHex(accent)) { "accent_color must look like #RRGGBB" }
        }
        if (json.has("background_color")) {
            require(CommunityTheme.isValidHex(background)) { "background_color must look like #RRGGBB" }
        }

        val font = json.optString("font").takeIf(String::isNotBlank)
        if (font != null) {
            require(font.endsWith(".ttf", true)) { "Only .ttf fonts are supported" }
            require(entries.any { !it.isDirectory && relative(it.name, prefix) == font }) {
                "The font file listed in theme.json is missing"
            }
        }

        val wallpaper = json.optString("wallpaper_default").takeIf(String::isNotBlank)
        if (wallpaper != null) {
            require(entries.any { !it.isDirectory && relative(it.name, prefix) == wallpaper }) {
                "The wallpaper listed in theme.json is missing"
            }
        }

        val iconEntries = entries.filter { !it.isDirectory && relative(it.name, prefix).startsWith("icons/") }
        val iconBytes = iconEntries.sumOf { it.size.coerceAtLeast(0L) }
        require(iconBytes <= MAX_ICON_BYTES) { "The icon pack is larger than 50 MB" }

        val dir = File(root, safeFolder(name))
        if (dir.exists()) dir.deleteRecursively()
        dir.mkdirs()

        entries.forEach { entry ->
            if (entry.isDirectory) return@forEach
            val path = relative(entry.name, prefix)
            val allowed = path == MANIFEST ||
                path.startsWith("icons/") ||
                path.startsWith("wallpapers/") ||
                (path.startsWith("assets/") && path.endsWith(".ttf", true))
            if (!allowed) return@forEach

            val target = File(dir, path)
            val canonical = target.canonicalFile
            require(canonical.path.startsWith(dir.canonicalFile.path + File.separator)) {
                "Unsafe path inside package: $path"
            }
            canonical.parentFile?.mkdirs()
            zip.getInputStream(entry).use { input ->
                canonical.outputStream().use { output -> input.copyTo(output) }
            }
        }

        return CommunityTheme(
            name = name,
            author = json.optString("author", "unknown"),
            version = json.optString("version", "1.0"),
            base = base,
            accentHex = accent,
            backgroundHex = background,
            fontPath = font,
            wallpaperPath = wallpaper,
            iconPack = iconEntries.isNotEmpty(),
            directory = dir
        )
    }

    private fun relative(entryName: String, prefix: String): String =
        if (prefix.isNotEmpty() && entryName.startsWith(prefix)) entryName.removePrefix(prefix) else entryName

    private fun safeFolder(name: String): String =
        name.lowercase().replace(Regex("[^a-z0-9._-]"), "_").take(60).ifBlank { "theme" }

    private companion object {
        const val THEMES_DIR = "community_themes"
        const val MANIFEST = "theme.json"
        const val MAX_ICON_BYTES = 50L * 1024 * 1024
    }
}

/** Holds the active theme for code that cannot read a CompositionLocal. */
object CommunityThemeRuntime {
    @Volatile
    var active: CommunityTheme? = null
}
