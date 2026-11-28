@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.nothing.launcher.data

import android.content.Context
import android.content.pm.LauncherApps
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

class PackageObserver(context: Context) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)

    fun changes() = callbackFlow {
        val callback = object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String, user: android.os.UserHandle) { trySend(Unit) }
            override fun onPackageAdded(packageName: String, user: android.os.UserHandle) { trySend(Unit) }
            override fun onPackageChanged(packageName: String, user: android.os.UserHandle) { trySend(Unit) }
            override fun onPackagesAvailable(packageNames: Array<out String>, user: android.os.UserHandle, replacing: Boolean) { trySend(Unit) }
            override fun onPackagesUnavailable(packageNames: Array<out String>, user: android.os.UserHandle, replacing: Boolean) { trySend(Unit) }
        }
        launcherApps.registerCallback(callback)
        awaitClose { launcherApps.unregisterCallback(callback) }
    }
}
