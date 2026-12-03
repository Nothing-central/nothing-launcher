@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.nothing.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.launcher.DefaultLauncherActivity
import com.nothing.launcher.data.AppInfo
import com.nothing.launcher.data.CommunityThemeManager
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.ThemeId
import com.nothing.launcher.data.UpdateCheck
import com.nothing.launcher.data.UpdateChecker
import com.nothing.launcher.data.WallpaperManager
import com.nothing.launcher.ui.themes.ThemeActions
import com.nothing.launcher.ui.themes.freescreen.FreescreenHome
import com.nothing.launcher.ui.themes.freescreen.FreescreenThemeSettings
import com.nothing.launcher.ui.themes.ghost.GhostHome
import com.nothing.launcher.ui.themes.ghost.GhostThemeSettings
import com.nothing.launcher.ui.themes.icons.IconsHome
import com.nothing.launcher.ui.themes.icons.IconsThemeSettings
import com.nothing.launcher.ui.themes.list.ListHome
import com.nothing.launcher.ui.themes.list.ListThemeSettings
import com.nothing.launcher.ui.themes.minimal.MinimalAppDrawer
import com.nothing.launcher.ui.themes.minimal.MinimalHome
import com.nothing.launcher.ui.themes.minimal.MinimalThemeSettings
import com.nothing.launcher.ui.themes.search.SearchHome
import com.nothing.launcher.ui.themes.search.SearchThemeSettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val ShellGold = Color(0xFFFFD700)
private val ShellBlack = Color(0xFF0A0A0A)
private val ShellPaper = Color(0xFFF3F1E8)

@Composable
fun LauncherRoot(
    preferences: LauncherPreferences,
    apps: List<AppInfo>,
    launch: (AppInfo) -> Unit,
    appInfo: (AppInfo) -> Unit,
    openNotifications: () -> Unit = {},
    lockScreen: () -> Unit = {},
    openCamera: () -> Unit = {},
    openPhone: () -> Unit = {}
) {
    val context = LocalContext.current
    val manager = remember { CommunityThemeManager(context) }
    CommunityThemeHost(manager) {
        LauncherShell(
            prefs = preferences,
            apps = apps,
            launch = launch,
            appInfo = appInfo,
            manager = manager,
            openNotifications = openNotifications,
            lockScreen = lockScreen,
            openCamera = openCamera,
            openPhone = openPhone
        )
    }
}

@Composable
private fun LauncherShell(
    prefs: LauncherPreferences,
    apps: List<AppInfo>,
    launch: (AppInfo) -> Unit,
    appInfo: (AppInfo) -> Unit,
    manager: CommunityThemeManager,
    openNotifications: () -> Unit,
    lockScreen: () -> Unit,
    openCamera: () -> Unit,
    openPhone: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val selected by prefs.selectedTheme.collectAsState(initial = null)
    var ready by remember { mutableStateOf(false) }
    // Saved so returning from the system file picker lands back on the page that
    // launched it instead of dropping to the home screen (and losing its result).
    var screen by rememberSaveable { mutableStateOf("home") }
    var drawer by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(selected) {
        if (!ready) {
            kotlinx.coroutines.delay(if (selected == null) 650 else 0)
            ready = true
        }
    }

    fun performAction(action: String, theme: ThemeId) {
        when (action) {
            "app drawer" -> drawer = true
            "lock" -> lockScreen()
            "notifications" -> openNotifications()
            "camera" -> openCamera()
            "phone" -> openPhone()
            "custom app" -> scope.launch {
                val packageName = prefs.stringSetting(theme, "custom_app", "").first()
                apps.firstOrNull { it.packageName == packageName }?.let(launch)
            }
            else -> Unit
        }
    }

    fun actionsFor(theme: ThemeId) = ThemeActions(
        launch = launch,
        appInfo = appInfo,
        openDrawer = { drawer = true },
        openSettings = { screen = "settings" },
        perform = { performAction(it, theme) }
    )

    BackHandler(enabled = drawer || screen != "home") {
        if (drawer) drawer = false
        else if (screen == "theme_settings") screen = "settings"
        else screen = "home"
    }

    when {
        !ready -> SplashScreen()
        // Before a theme is picked the manual still has to be reachable, so it
        // is matched ahead of the first-launch welcome screen.
        screen == "guide" -> SetupGuideScreen(onBack = { screen = "settings" })
        selected == null -> WelcomeScreen(
            onSelect = { theme ->
                scope.launch { prefs.selectTheme(theme) }
                screen = "home"
            },
            onGuide = { screen = "guide" }
        )
        screen == "welcome" -> WelcomeScreen(
            onSelect = { theme ->
                scope.launch { prefs.selectTheme(theme) }
                screen = "home"
            },
            onGuide = { screen = "guide" }
        )
        screen == "settings" -> GlobalSettings(
            prefs = prefs,
            theme = selected!!,
            manager = manager,
            onBack = { screen = "home" },
            onSwitch = { screen = "welcome" },
            onThemeSettings = { screen = "theme_settings" },
            onGuide = { screen = "guide" }
        )
        screen == "theme_settings" -> ThemeSettingsPage(
            prefs = prefs,
            theme = selected!!,
            onBack = { screen = "settings" }
        )
        drawer -> MinimalAppDrawer(
            apps = apps,
            prefs = prefs,
            actions = actionsFor(selected!!),
            onBack = { drawer = false }
        )
        else -> {
            val theme = selected!!
            val actions = actionsFor(theme)
            when (theme) {
                ThemeId.MINIMAL -> MinimalHome(prefs, apps, actions)
                ThemeId.SEARCH -> SearchHome(prefs, apps, actions)
                ThemeId.FREESCREEN -> FreescreenHome(prefs, apps, actions)
                ThemeId.LIST -> ListHome(prefs, apps, actions)
                ThemeId.ICONS -> IconsHome(prefs, apps, actions)
                ThemeId.GHOST -> GhostHome(prefs, apps, actions)
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    Box(Modifier.fillMaxSize().background(ShellBlack), contentAlignment = Alignment.Center) {
        Text("Nothing Launcher", color = ShellGold, fontSize = 28.sp, fontWeight = FontWeight.Medium)
    }
}

/**
 * Screenshot of a theme as it really looks, shipped in `res/drawable-nodpi`. Until a
 * screenshot exists for a theme the bundled wallpaper stands in, so the card is never empty.
 */
@DrawableRes
private fun previewFor(context: android.content.Context, theme: ThemeId): Int {
    val id = context.resources.getIdentifier("sample_${theme.key}", "drawable", context.packageName)
    return if (id != 0) id else WallpaperManager.defaultFor(theme)
}

@Composable
private fun WelcomeScreen(onSelect: (ThemeId) -> Unit, onGuide: () -> Unit) {
    val context = LocalContext.current
    Column(
        Modifier.fillMaxSize().background(ShellBlack).statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))
        Text("Hello. Pick your home screen.", color = ShellPaper, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "Six themes, one gold thread. Settings hide behind a long press — read the manual first if this is your first launch.",
            color = Color.LightGray,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
        Row(Modifier.padding(top = 14.dp, bottom = 6.dp)) {
            Button(
                onClick = onGuide,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ShellGold,
                    contentColor = ShellBlack
                )
            ) { Text("How to use it", fontWeight = FontWeight.SemiBold) }
        }
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(Modifier.padding(top = 10.dp, bottom = 4.dp)) {
                    Text("Samples", color = ShellGold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Real screens, captured on a phone.",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(ThemeId.entries) { theme ->
                            Column {
                                Image(
                                    painterResource(previewFor(context, theme)),
                                    contentDescription = theme.title,
                                    modifier = Modifier
                                        .width(112.dp)
                                        .height(232.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Text(
                                    theme.title,
                                    color = ShellPaper,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
            items(ThemeId.entries) { theme ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF171717)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painterResource(previewFor(context, theme)),
                                contentDescription = null,
                                modifier = Modifier
                                    .width(58.dp)
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(theme.title, color = ShellPaper, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    theme.description,
                                    color = Color.LightGray,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.padding(top = 4.dp, end = 8.dp)
                                )
                                Button(
                                    onClick = { onSelect(theme) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ShellGold,
                                        contentColor = ShellBlack
                                    ),
                                    modifier = Modifier.padding(top = 10.dp)
                                ) { Text("Select") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlobalSettings(
    prefs: LauncherPreferences,
    theme: ThemeId,
    manager: CommunityThemeManager,
    onBack: () -> Unit,
    onSwitch: () -> Unit,
    onThemeSettings: () -> Unit,
    onGuide: () -> Unit
) {
    val context = LocalContext.current
    Column(
        Modifier.fillMaxSize().background(ShellBlack).statusBarsPadding()
            .navigationBarsPadding().padding(horizontal = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "‹",
                color = ShellGold,
                fontSize = 34.sp,
                modifier = Modifier.clickable { onBack() }.padding(end = 12.dp)
            )
            Text("Settings", color = ShellPaper, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
        }
        LazyColumn(contentPadding = PaddingValues(vertical = 12.dp)) {
            item {
                SettingsButton("Switch theme", "Current: ${theme.title}") { onSwitch() }
            }
            item {
                SettingsButton("Theme settings", "${theme.title} layout preferences") { onThemeSettings() }
            }
            item {
                SettingsButton("How to use", "The manual: gestures, settings, wallpapers") { onGuide() }
            }
            item { CommunityThemesSection(manager) }
            item {
                SettingsButton("Set as default home", "Make this your Home screen") {
                    context.startActivity(
                        android.content.Intent(context, DefaultLauncherActivity::class.java)
                    )
                }
            }
            item { UpdateSection() }
            item {
                Column(Modifier.padding(12.dp)) {
                    Text("About", color = ShellPaper, fontSize = 16.sp)
                    Text(
                        "Nothing Launcher · v${UpdateChecker.installedVersionName(context)}\n" +
                            "Built in Kenya by Ernest Tech House",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
            }
            item {
                Text(
                    "Nothing ecosystem  ↗",
                    color = ShellGold,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable {
                            runCatching {
                                context.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse("https://nothing.tech")
                                    )
                                )
                            }
                        }
                        .padding(12.dp)
                )
            }
        }
    }
}

/**
 * Pings `update.json` in the repository when Settings opens and reports what came back.
 * The release page is opened in the browser; the launcher never installs an update itself.
 */
@Composable
private fun UpdateSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var result by remember { mutableStateOf<UpdateCheck?>(null) }
    var checking by remember { mutableStateOf(true) }

    fun check() {
        checking = true
        scope.launch {
            result = UpdateChecker.check(context)
            checking = false
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) { check() }

    Column(Modifier.fillMaxWidth().padding(12.dp)) {
        Text("Updates", color = ShellPaper, fontSize = 16.sp)
        val state = result
        Text(
            when {
                checking -> "Checking github.com…"
                state is UpdateCheck.Available -> "Version ${state.info.versionName} is out"
                state is UpdateCheck.Current -> "v${state.versionName} · you are up to date"
                state is UpdateCheck.Failed -> "Could not reach GitHub"
                else -> "Not checked yet"
            },
            color = when (state) {
                is UpdateCheck.Available -> ShellGold
                else -> Color.Gray
            },
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 3.dp)
        )
        if (state is UpdateCheck.Available) {
            if (state.info.notes.isNotBlank()) {
                Text(
                    state.info.notes,
                    color = Color(0xFFB9B5AA),
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            Button(
                onClick = {
                    runCatching {
                        context.startActivity(
                            android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse(state.info.url)
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ShellGold,
                    contentColor = ShellBlack
                ),
                modifier = Modifier.padding(top = 10.dp)
            ) { Text("Open release page", fontWeight = FontWeight.SemiBold) }
        }
        if (!checking) {
            Text(
                "Check again",
                color = ShellGold,
                fontSize = 12.sp,
                modifier = Modifier
                    .clickable { check() }
                    .padding(top = 10.dp)
            )
        }
    }
}

@Composable
private fun SettingsButton(title: String, sub: String, action: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable { action() }.padding(12.dp)) {
        Text(title, color = ShellPaper, fontSize = 16.sp)
        Text(sub, color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp))
    }
}

@Composable
private fun ThemeSettingsPage(
    prefs: LauncherPreferences,
    theme: ThemeId,
    onBack: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(ShellBlack).statusBarsPadding()
            .navigationBarsPadding().padding(horizontal = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "‹",
                color = ShellGold,
                fontSize = 34.sp,
                modifier = Modifier.clickable { onBack() }.padding(end = 12.dp)
            )
            Text(
                "${theme.title} settings",
                color = ShellPaper,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        LazyColumn(contentPadding = PaddingValues(vertical = 12.dp, horizontal = 4.dp)) {
            item {
                Column(Modifier.fillMaxWidth()) {
                    when (theme) {
                        ThemeId.MINIMAL -> MinimalThemeSettings(prefs)
                        ThemeId.SEARCH -> SearchThemeSettings(prefs)
                        ThemeId.FREESCREEN -> FreescreenThemeSettings(prefs)
                        ThemeId.LIST -> ListThemeSettings(prefs)
                        ThemeId.ICONS -> IconsThemeSettings(prefs)
                        ThemeId.GHOST -> GhostThemeSettings(prefs)
                    }
                    Spacer(Modifier.height(30.dp))
                }
            }
        }
    }
}
