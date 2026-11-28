package com.nothing.launcher.data

import android.content.Context
import android.content.pm.LauncherApps
import android.os.Process
import android.os.UserManager

class AppLoader(context: Context) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    fun load(): List<AppInfo> {
        val currentUser = Process.myUserHandle()
        return launcherApps.profiles.flatMap { user ->
            launcherApps.getActivityList(null, user).mapNotNull { item ->
                runCatching {
                    AppInfo(
                        packageName = item.applicationInfo.packageName,
                        activityName = item.componentName.className,
                        label = item.label?.toString().orEmpty(),
                        icon = item.getBadgedIcon(0),
                        user = user,
                        isWorkProfile = user != currentUser
                    )
                }.getOrNull()
            }
        }.distinctBy { "${it.packageName}:${it.activityName}:${it.user}" }
            .sortedBy { it.label.lowercase() }
    }
}
