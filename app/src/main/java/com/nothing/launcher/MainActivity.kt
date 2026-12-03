package com.nothing.launcher

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.app.admin.DevicePolicyManager
import android.content.pm.LauncherApps
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import androidx.compose.runtime.produceState
import com.nothing.launcher.data.AppInfo
import com.nothing.launcher.data.AppLoader
import com.nothing.launcher.data.CommunityThemeManager
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.data.PackageObserver
import com.nothing.launcher.ui.LauncherRoot
import com.nothing.launcher.ui.theme.LauncherTheme
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val preferences by lazy { LauncherPreferences(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        importCommunityTheme(intent)
        setContent {
            val apps = produceState(initialValue = emptyList<AppInfo>()) {
                val loader = AppLoader(applicationContext)
                // Package enumeration touches every installed app; keep it off the main thread.
                value = runCatching { withContext(Dispatchers.IO) { loader.load() } }
                    .getOrDefault(emptyList())
                PackageObserver(applicationContext).changes().collect {
                    value = runCatching { withContext(Dispatchers.IO) { loader.load() } }
                        .getOrDefault(emptyList())
                }
            }.value
            LauncherTheme {
                LauncherRoot(
                    preferences,
                    apps,
                    ::launchApp,
                    ::showAppInfo,
                    openNotifications = ::openNotifications,
                    lockScreen = ::lockScreen,
                    openCamera = ::openCamera,
                    openPhone = ::openPhone
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        importCommunityTheme(intent)
    }

    /** A `.ntheme` package shared into the launcher is unpacked, never executed. */
    private fun importCommunityTheme(intent: Intent?) {
        if (intent?.action != Intent.ACTION_VIEW) return
        val data = intent.data ?: return
        lifecycleScope.launch {
            CommunityThemeManager(applicationContext).install(applicationContext, data)
                .onSuccess { theme ->
                    Toast.makeText(
                        this@MainActivity,
                        "Imported ${theme.name}. Activate it in Settings → Community themes.",
                        Toast.LENGTH_LONG
                    ).show()
                }
                .onFailure { error ->
                    Toast.makeText(
                        this@MainActivity,
                        error.message ?: "That theme could not be imported",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    private fun launchApp(app: AppInfo) {
        lifecycleScope.launch { preferences.recordLaunch(app.packageName) }
        runCatching {
            getSystemService(LauncherApps::class.java).startMainActivity(
                ComponentName(app.packageName, app.activityName), app.user, null, null
            )
        }.onFailure { Toast.makeText(this, "Unable to open ${app.label}", Toast.LENGTH_SHORT).show() }
    }

    private fun showAppInfo(app: AppInfo) {
        runCatching {
            getSystemService(LauncherApps::class.java).startAppDetailsActivity(
                ComponentName(app.packageName, app.activityName), app.user, null, null
            )
        }.onFailure { Toast.makeText(this, "App details are unavailable for this profile", Toast.LENGTH_SHORT).show() }
    }

    private fun openNotifications() {
        runCatching {
            val service = getSystemService("statusbar")
            service.javaClass.getMethod("expandNotificationsPanel").invoke(service)
        }
    }

    private fun lockScreen() {
        runCatching {
            getSystemService(DevicePolicyManager::class.java).lockNow()
        }.onFailure {
            startActivity(Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_HOME) })
        }
    }

    private fun openCamera() {
        runCatching { startActivity(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)) }
    }

    private fun openPhone() {
        runCatching { startActivity(Intent(Intent.ACTION_DIAL)) }
    }
}
