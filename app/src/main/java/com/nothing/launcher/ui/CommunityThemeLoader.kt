package com.nothing.launcher.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import com.nothing.launcher.data.CommunityTheme
import com.nothing.launcher.data.CommunityThemeManager
import com.nothing.launcher.data.CommunityThemeRuntime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Active community theme, if any. Provided at the root of the launcher. */
val LocalCommunityTheme = staticCompositionLocalOf<CommunityTheme?> { null }

@Composable
fun currentCommunityTheme(): CommunityTheme? = LocalCommunityTheme.current

/** Gold, or the community accent colour. */
@Composable
fun currentAccent(): Color {
    val theme = LocalCommunityTheme.current
    return theme?.let { Color(it.accentColorValue) } ?: Color(0xFFFFD700)
}

/** Black, or the community background colour. */
@Composable
fun currentBackground(): Color {
    val theme = LocalCommunityTheme.current
    return theme?.let { Color(it.backgroundColorValue) } ?: Color(0xFF0A0A0A)
}

/** Bundled .ttf of the active community theme; null falls back to the default font. */
@Composable
fun currentFont(): FontFamily? {
    val theme = LocalCommunityTheme.current
    val path = theme?.fontFile?.absolutePath
    return remember(path) {
        path?.let {
            runCatching { FontFamily(Typeface.createFromFile(File(it))) }.getOrNull()
        }
    }
}

/**
 * Loads the active community theme and exposes its colours, font and wallpaper
 * to every theme composable through CompositionLocals.
 */
@Composable
fun CommunityThemeHost(manager: CommunityThemeManager, content: @Composable () -> Unit) {
    val active by manager.activeCommunityTheme().collectAsState(initial = null)
    LaunchedEffect(active?.name) {
        CommunityThemeRuntime.active = active
        manager.refresh()
    }
    CompositionLocalProvider(LocalCommunityTheme provides active) { content() }
}

/**
 * Resolves an app icon from the active community icon pack, if there is one.
 * Themes pass the returned file to Coil, falling back to the system drawable.
 */
object CommunityIconProvider {

    fun iconFile(context: Context, theme: CommunityTheme, packageName: String): File? {
        if (!theme.iconPack) return null
        val file = File(theme.iconDirectory, "$packageName.png")
        return file.takeIf { it.isFile }
    }

    suspend fun iconFor(context: Context, packageName: String): ImageBitmap? =
        withContext(Dispatchers.IO) {
            val theme = CommunityThemeRuntime.active ?: return@withContext null
            val file = iconFile(context, theme, packageName) ?: return@withContext null
            BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
        }
}
