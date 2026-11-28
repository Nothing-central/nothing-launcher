@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.nothing.launcher.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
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
import com.nothing.launcher.data.AppInfo
import com.nothing.launcher.data.CommunityThemeManager
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.ThemeId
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
    var screen by remember { mutableStateOf("home") }
    var drawer by remember { mutableStateOf(false) }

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
        selected == null -> WelcomeScreen { theme ->
            scope.launch { prefs.selectTheme(theme) }
            screen = "home"
        }
        screen == "welcome" -> WelcomeScreen { theme ->
            scope.launch { prefs.selectTheme(theme) }
            screen = "home"
        }
        screen == "settings" -> GlobalSettings(
            prefs = prefs,
            theme = selected!!,
            manager = manager,
            onBack = { screen = "home" },
            onSwitch = { screen = "welcome" },
            onThemeSettings = { screen = "theme_settings" }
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

@Composable
private fun WelcomeScreen(onSelect: (ThemeId) -> Unit) {
    Column(
        Modifier.fillMaxSize().background(ShellBlack).statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))
        Text("Hello. Pick your home screen.", color = ShellPaper, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "You can change this any time in Settings.",
            color = Color.LightGray,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(ThemeId.entries) { theme ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF171717)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(theme.title, color = ShellPaper, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    theme.description,
                                    color = Color.LightGray,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.padding(top = 4.dp, end = 8.dp)
                                )
                            }
                            Button(
                                onClick = { onSelect(theme) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ShellGold,
                                    contentColor = ShellBlack
                                )
                            ) { Text("Select") }
                        }
                        Spacer(Modifier.height(12.dp))
                        Image(
                            painterResource(WallpaperManager.defaultFor(theme)),
                            contentDescription = null,
                            modifier = Modifier.fillMaxWidth().height(125.dp).clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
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
    onThemeSettings: () -> Unit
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
            item { CommunityThemesSection(manager) }
            item {
                Column(Modifier.padding(12.dp)) {
                    Text("About", color = ShellPaper, fontSize = 16.sp)
                    Text(
                        "Nothing Launcher · v1.0\nBuilt in Kenya by Ernest Tech House",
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
