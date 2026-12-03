package com.nothing.launcher.ui.themes

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import coil.compose.AsyncImage
import com.nothing.launcher.data.AppInfo
import com.nothing.launcher.data.AppLoader
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.ThemeId
import com.nothing.launcher.data.WallpaperManager
import com.nothing.launcher.ui.CommunityIconProvider
import com.nothing.launcher.ui.currentAccent
import com.nothing.launcher.ui.currentBackground
import com.nothing.launcher.ui.currentCommunityTheme
import com.nothing.launcher.ui.currentFont
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** The one palette every built-in theme draws from. */
val Gold = Color(0xFFFFD700)
val Black = Color(0xFF0A0A0A)
val Paper = Color(0xFFF3F1E8)

val FullActionChoices = listOf("none", "app drawer", "lock", "notifications", "camera", "phone", "custom app")
val ShortActionChoices = listOf("none", "app drawer", "camera", "phone")

/** Everything a home screen needs to call back into the launcher shell. */
data class ThemeActions(
    val launch: (AppInfo) -> Unit,
    val appInfo: (AppInfo) -> Unit,
    val openDrawer: () -> Unit,
    val openSettings: () -> Unit,
    val perform: (String) -> Unit
)

fun appLabelOf(app: AppInfo, renames: Map<String, String>): String = renames[app.packageName] ?: app.label

private fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** Mirrors the per-theme "status bar" toggle onto the real system status bar. */
@Composable
fun ThemeStatusBar(prefs: LauncherPreferences, theme: ThemeId) {
    val visible by prefs.boolSetting(theme, "status_bar", true).collectAsState(initial = true)
    val view = LocalView.current
    LaunchedEffect(visible) {
        val window = view.context.findActivity()?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        if (visible) controller.show(WindowInsetsCompat.Type.statusBars())
        else controller.hide(WindowInsetsCompat.Type.statusBars())
    }
}

@Composable
fun rememberThemeWallpaper(
    prefs: LauncherPreferences,
    theme: ThemeId,
    defaultRaw: String
): ImageBitmap? {
    val context = LocalContext.current
    val community = currentCommunityTheme()
    val custom by prefs.stringSetting(theme, "wallpaper_uri", "").collectAsState(initial = "")
    val bundled by prefs.stringSetting(theme, "bundled_wallpaper", defaultRaw)
        .collectAsState(initial = defaultRaw)

    return remember(custom, bundled, community?.name, community?.wallpaperPath, theme) {
        // A picked wallpaper whose file or permission has gone falls back to the bundled
        // one instead of leaving the home screen without any wallpaper at all.
        fun bundledWallpaper(): ImageBitmap? {
            val name = bundled.ifBlank { defaultRaw }
            val stored = context.resources.getIdentifier(name, "raw", context.packageName)
            val id = if (stored != 0) stored else WallpaperManager.defaultFor(theme)
            return runCatching { BitmapFactory.decodeResource(context.resources, id) }
                .getOrNull()?.asImageBitmap()
        }

        when {
            custom.isNotBlank() ->
                WallpaperManager.decode(context, custom)?.asImageBitmap() ?: bundledWallpaper()
            community != null && community.base == theme && community.wallpaperFile != null -> {
                val file = community.wallpaperFile
                BitmapFactory.decodeFile(file?.absolutePath)?.asImageBitmap() ?: bundledWallpaper()
            }
            else -> bundledWallpaper()
        }
    }
}

/** Wallpaper + background used by every theme home screen. */
@Composable
fun ThemeBackdrop(
    prefs: LauncherPreferences,
    theme: ThemeId,
    defaultRaw: String,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val wallpaper = rememberThemeWallpaper(prefs, theme, defaultRaw)
    Box(modifier.fillMaxSize().background(currentBackground())) {
        if (wallpaper != null) {
            Image(wallpaper, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        content()
    }
}

/** App icon: the active community icon pack first, the system drawable otherwise. */
@Composable
fun ThemeAppIcon(
    app: AppInfo,
    size: Dp,
    modifier: Modifier = Modifier,
    corner: Dp = 12.dp
) {
    val context = LocalContext.current
    val community = currentCommunityTheme()
    val model: Any = remember(app.packageName, community?.name) {
        community?.let { CommunityIconProvider.iconFile(context, it, app.packageName) } ?: app.icon
    }
    AsyncImage(
        model = model,
        contentDescription = app.label,
        modifier = modifier.size(size).clip(RoundedCornerShape(corner)),
        contentScale = ContentScale.Fit
    )
}

@Composable
fun AppLabel(
    text: String,
    color: Color,
    fontSize: Int = 15,
    weight: FontWeight = FontWeight.Medium,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        color = color,
        fontSize = fontSize.sp,
        fontWeight = weight,
        fontFamily = currentFont(),
        modifier = modifier
    )
}

/* ── Settings primitives shared by all six themes ───────────────────────── */

@Composable
fun ThemeToggleSetting(title: String, value: Boolean, change: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, Modifier.weight(1f), color = Paper, fontSize = 14.sp)
        Switch(value, change)
    }
}

@Composable
fun ThemeChoiceSetting(title: String, choices: List<String>, selected: String, change: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.fillMaxWidth().clickable { expanded = true }.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, Modifier.weight(1f), color = Paper, fontSize = 14.sp)
            Text(selected, color = currentAccent(), fontSize = 14.sp)
        }
        DropdownMenu(expanded, { expanded = false }) {
            choices.forEach { choice ->
                DropdownMenuItem(text = { Text(choice) }, onClick = { expanded = false; change(choice) })
            }
        }
    }
}

@Composable
fun ThemeSliderSetting(title: String, value: Int, range: IntRange, change: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
        Row {
            Text(title, Modifier.weight(1f), color = Paper, fontSize = 14.sp)
            Text(value.toString(), color = currentAccent(), fontSize = 14.sp)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { change(it.roundToInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = (range.last - range.first - 1).coerceAtLeast(0)
        )
    }
}

/** Picks which installed app the "custom app" gesture action opens. */
@Composable
fun CustomAppSetting(prefs: LauncherPreferences, theme: ThemeId) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val installed = remember {
        runCatching { AppLoader(context).load() }.getOrDefault(emptyList())
    }
    val current by prefs.stringSetting(theme, "custom_app", "").collectAsState(initial = "")
    val labels = installed.map { "${it.label} — ${it.packageName}" }
    val selected = current.takeIf(String::isNotBlank)
        ?.let { pkg -> labels.firstOrNull { it.substringAfterLast(" — ") == pkg } ?: pkg }
        ?: "not set"

    ThemeChoiceSetting("Custom app", listOf("not set") + labels, selected) { choice ->
        if (choice != "not set") {
            scope.launch { prefs.setString(theme, "custom_app", choice.substringAfterLast(" — ")) }
        }
    }
}

@Composable
fun ThemeSectionTitle(title: String) {
    Text(
        title,
        color = currentAccent(),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 12.dp, top = 18.dp, bottom = 6.dp)
    )
}

/**
 * Bundled wallpaper chooser for one theme. Reads only the hardcoded list of raw
 * names passed in, which keeps every theme inside its own wallpaper prefix.
 */
@Composable
fun ThemeWallpaperSection(
    prefs: LauncherPreferences,
    theme: ThemeId,
    names: List<String>,
    defaultRaw: String
) {
    ThemeSectionTitle("Wallpaper")
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = currentAccent()
    val selected by prefs.stringSetting(theme, "bundled_wallpaper", defaultRaw)
        .collectAsState(initial = defaultRaw)
    val custom by prefs.stringSetting(theme, "wallpaper_uri", "").collectAsState(initial = "")
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            scope.launch { prefs.setString(theme, "wallpaper_uri", uri.toString()) }
        }
    }

    LazyRow(
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(names) { name ->
            val id = context.resources.getIdentifier(name, "raw", context.packageName)
            val active = custom.isBlank() && selected == name
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .width(74.dp)
                        .height(128.dp)
                        .border(if (active) 3.dp else 1.dp, if (active) accent else Color(0xFF333333))
                        .clickable {
                            scope.launch {
                                prefs.setString(theme, "wallpaper_uri", "")
                                prefs.setString(theme, "bundled_wallpaper", name)
                            }
                        }
                ) {
                    if (id != 0) {
                        Image(
                            painterResource(id),
                            contentDescription = name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                Text(
                    name.substringAfterLast('_').removeSuffix(".jpg"),
                    color = if (active) accent else Color.Gray,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }

    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
        TextButton(onClick = { picker.launch(arrayOf("image/*")) }) {
            Text("Choose from gallery", color = accent, fontSize = 13.sp)
        }
        if (custom.isNotBlank()) {
            TextButton(onClick = { scope.launch { prefs.setString(theme, "wallpaper_uri", "") } }) {
                Text("Use bundled", color = Color.Gray, fontSize = 13.sp)
            }
        }
    }
}

/* ── Long-press sheet shared by every list of apps ──────────────────────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppActionsSheet(
    app: AppInfo,
    prefs: LauncherPreferences,
    actions: ThemeActions,
    label: String,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    allowFavorite: Boolean = true,
    extra: (@Composable ColumnScope.() -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    var renaming by remember { mutableStateOf(false) }
    var renameText by remember(app.packageName) { mutableStateOf(label) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Black,
        contentColor = Paper
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ThemeAppIcon(app, 34.dp)
                Column(Modifier.padding(start = 12.dp)) {
                    Text(label, color = Paper, fontSize = 18.sp, fontFamily = currentFont())
                    Text(app.packageName, color = Color.Gray, fontSize = 11.sp)
                }
            }
            SheetAction("Rename") { renaming = true }
            if (allowFavorite) {
                SheetAction(if (isFavorite) "Remove from favourites" else "Add to favourites") {
                    scope.launch { prefs.setAppFavorite(app.packageName, !isFavorite) }
                    onDismiss()
                }
            }
            SheetAction("Hide") {
                scope.launch { prefs.setAppHidden(app.packageName, true) }
                onDismiss()
            }
            extra?.invoke(this)
            SheetAction("App info") {
                actions.appInfo(app)
                onDismiss()
            }
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel", color = Color.Gray)
            }
        }
    }

    if (renaming) {
        AlertDialog(
            onDismissRequest = { renaming = false },
            title = { Text("Rename app") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { prefs.renameApp(app.packageName, renameText.trim()) }
                    renaming = false
                    onDismiss()
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { renaming = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun SheetAction(text: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(text, color = currentAccent(), fontSize = 15.sp)
    }
}

/** Small helper so every theme renders a search field identically. */
@Composable
fun themeSearchTextStyle(color: Color) = androidx.compose.ui.text.TextStyle(
    color = color,
    fontSize = 18.sp,
    fontFamily = currentFont()
)

/** Unused by some themes but keeps keyboard actions tidy. */
@Composable
fun noopKeyboardActions() = KeyboardActions()

@Composable
fun themeSurfaceColor() = MaterialTheme.colorScheme.surface
