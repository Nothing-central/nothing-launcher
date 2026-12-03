package com.nothing.launcher.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.launcher.DefaultLauncherActivity

private val GuideGold = Color(0xFFFFD700)
private val GuideBlack = Color(0xFF0A0A0A)
private val GuidePaper = Color(0xFFF3F1E8)
private val GuideMuted = Color(0xFF9A968C)

private data class GuideStep(val title: String, val body: String)

private val GestureRows = listOf(
    "Minimal" to "Long press the clock or a date line.",
    "Search" to "Long press any empty part of the screen.",
    "Freescreen" to "Long press the wallpaper, then tap Settings in the bar at the bottom.",
    "List" to "Long press the clock at the top.",
    "Icons" to "Long press any empty part of the screen.",
    "Ghost" to "Long press the wallpaper. If the search field is open, tap once first."
)

/**
 * The manual: how to reach settings in every theme, plus a single button that asks
 * Android to make the launcher the home app.
 */
@Composable
fun SetupGuideScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    Column(
        Modifier.fillMaxSize().background(GuideBlack).statusBarsPadding()
            .navigationBarsPadding().padding(horizontal = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
            Text(
                "‹",
                color = GuideGold,
                fontSize = 34.sp,
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(end = 12.dp)
            )
            Text("How to use", color = GuidePaper, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
        }

        LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 12.dp)) {
            item {
                GuideBlock(
                    "1 · Make it your home screen",
                    "Until Android is told otherwise, Home still opens the old launcher. Press the button below, pick Nothing Launcher, then choose Always."
                ) {
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            context.startActivity(Intent(context, DefaultLauncherActivity::class.java))
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GuideGold,
                            contentColor = GuideBlack
                        )
                    ) { Text("Set as default home", fontWeight = FontWeight.SemiBold) }
                }
            }
            item {
                GuideBlock(
                    "2 · There is no settings button on purpose",
                    "Every theme is a clean home screen, so settings hide behind a long press. Long press the clock, the wallpaper or an empty area, and the settings page opens. This is the one thing everybody gets stuck on."
                )
            }
            item {
                Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                    Text(
                        "Where settings live",
                        color = GuideGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    GestureRows.forEach { (theme, how) ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
                            Text(
                                theme,
                                color = GuidePaper,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                            Text(how, color = GuideMuted, fontSize = 13.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }
            item {
                GuideBlock(
                    "3 · Pick a theme and a wallpaper",
                    "Settings → Switch theme shows all six with a preview of the home screen. Settings → Theme settings → Wallpaper swaps the bundled picture, or you can choose one from your gallery."
                )
            }
            item {
                GuideBlock(
                    "4 · Swipes on the home screen",
                    "Swipe up opens the app drawer in Minimal, swipe down shows notifications, double tap locks the phone. Every action is reassignable in Theme settings → Gestures."
                )
            }
            item {
                GuideBlock(
                    "5 · Community themes",
                    "Open a .ntheme file from a file manager and Nothing Launcher offers to import it. Settings → Community themes also imports them. Themes only carry data — colours, fonts and icons — never code."
                )
            }
            item {
                GuideBlock(
                    "6 · Updates",
                    "Settings checks the project's update.json on GitHub when it opens. A newer version shows up there, with a link to the release page. Nothing is installed without you."
                )
            }
            item {
                Text(
                    "Done reading — long press your home screen to get started.",
                    color = GuideMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp, bottom = 28.dp)
                )
            }
        }
    }
}

@Composable
private fun GuideBlock(title: String, body: String, extra: (@Composable () -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Text(title, color = GuidePaper, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(5.dp))
        Text(body, color = GuideMuted, fontSize = 13.sp, lineHeight = 19.sp)
        extra?.invoke()
    }
}

