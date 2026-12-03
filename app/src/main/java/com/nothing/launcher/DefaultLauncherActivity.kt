package com.nothing.launcher

import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.launcher.ui.theme.LauncherTheme

/**
 * Asks the system to make this app the default home screen.
 *
 * Android 10 and newer own that choice through the HOME role, so the only way in
 * is the system dialog. Older releases get the "Default apps → Home" page.
 */
class DefaultLauncherActivity : ComponentActivity() {
    private var isDefault by mutableStateOf(false)

    private val roleRequest = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { isDefault = isDefaultHome() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        isDefault = isDefaultHome()
        setContent {
            LauncherTheme {
                DefaultLauncherScreen(
                    isDefault = isDefault,
                    onSetDefault = ::requestHomeRole,
                    onClose = { finish() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // The system dialog can grant the role while this screen is paused.
        isDefault = isDefaultHome()
    }

    private fun requestHomeRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roles = getSystemService(RoleManager::class.java)
            if (roles != null && roles.isRoleAvailable(RoleManager.ROLE_HOME)) {
                roleRequest.launch(roles.createRequestRoleIntent(RoleManager.ROLE_HOME))
                return
            }
        }
        runCatching { startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
    }

    private fun isDefaultHome(): Boolean {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        @Suppress("DEPRECATION")
        val resolved = packageManager.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)
        return resolved?.activityInfo?.packageName == packageName
    }
}

private val NoirBlack = Color(0xFF0A0A0A)
private val NoirGold = Color(0xFFFFD700)
private val NoirIvory = Color(0xFFF3F1E8)

@Composable
private fun DefaultLauncherScreen(
    isDefault: Boolean,
    onSetDefault: () -> Unit,
    onClose: () -> Unit
) {
    Box(Modifier.fillMaxSize().background(NoirBlack)) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 26.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("N", color = NoirGold, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))
            Text(
                if (isDefault) "Nothing Launcher is your home screen"
                else "Make Nothing Launcher your home screen",
                color = NoirIvory,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(10.dp))
            Text(
                if (isDefault) {
                    "Every press of Home lands here. Android settings can change it again."
                } else {
                    "Android will ask you to confirm. Pick Nothing Launcher, then choose \"Always\"."
                },
                color = Color(0xFFB9B5AA),
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
            Spacer(Modifier.height(28.dp))
            if (!isDefault) {
                Button(
                    onClick = onSetDefault,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NoirGold,
                        contentColor = NoirBlack
                    )
                ) {
                    Text("Set as default home", fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(10.dp))
            }
            TextButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
                Text(if (isDefault) "Close" else "Not now", color = Color(0xFF8A877F))
            }
        }
    }
}
