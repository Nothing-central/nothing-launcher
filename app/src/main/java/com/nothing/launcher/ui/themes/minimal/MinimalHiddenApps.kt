package com.nothing.launcher.ui.themes.minimal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.launcher.data.LauncherPreferences
import com.nothing.launcher.ui.currentAccent
import com.nothing.launcher.ui.themes.Paper
import kotlinx.coroutines.launch

/** Settings section listing hidden packages with an unhide action each. */
@Composable
fun MinimalHiddenApps(prefs: LauncherPreferences) {
    val scope = rememberCoroutineScope()
    val hidden by prefs.hiddenApps().collectAsState(initial = emptySet())

    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
        Text("Hidden apps", color = Paper, fontSize = 14.sp)
        if (hidden.isEmpty()) {
            Text(
                "Nothing is hidden. Long press an app and choose Hide.",
                color = Color.Gray,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        hidden.forEach { packageName ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    packageName,
                    color = Color.Gray,
                    fontSize = 11.sp,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = {
                    scope.launch { prefs.setAppHidden(packageName, false) }
                }) { Text("Unhide", color = currentAccent(), fontSize = 12.sp) }
            }
        }
    }
}
