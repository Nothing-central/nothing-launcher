package com.nothing.launcher.data

import android.graphics.drawable.Drawable
import android.os.UserHandle

data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: Drawable,
    val user: UserHandle,
    val isWorkProfile: Boolean
)
