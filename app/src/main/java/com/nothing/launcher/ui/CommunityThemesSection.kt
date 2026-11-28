package com.nothing.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.launcher.data.CommunityTheme
import com.nothing.launcher.data.CommunityThemeManager
import com.nothing.launcher.ui.themes.Gold
import com.nothing.launcher.ui.themes.Paper
import kotlinx.coroutines.launch

/**
 * Settings section listing imported `.ntheme` packages: tap to activate,
 * long press to delete, plus an import button that opens the file picker.
 */
@Composable
fun CommunityThemesSection(manager: CommunityThemeManager) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val installed by manager.installedThemes().collectAsState(initial = emptyList())
    val active by manager.activeCommunityTheme().collectAsState(initial = null)
    var deleting by remember { mutableStateOf<CommunityTheme?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                manager.install(context, uri)
                    .onSuccess { theme ->
                        message = "Imported ${theme.name}. Tap it to activate."
                    }
                    .onFailure { message = it.message ?: "That theme could not be imported" }
            }
        }
    }

    Text(
        "Community themes",
        color = Gold,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 12.dp, top = 18.dp, bottom = 6.dp)
    )

    if (installed.isEmpty()) {
        Text(
            "No community themes yet. Import a .ntheme package to skin any layout.",
            color = Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }

    installed.forEach { theme ->
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp)
                .background(Color(0xFF141414), RoundedCornerShape(12.dp))
                .clickable {
                    scope.launch {
                        if (active?.name == theme.name) manager.deactivate() else manager.activate(theme)
                    }
                }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .padding(end = 10.dp)
                    .background(Color(theme.accentColorValue), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(theme.base.title, color = Color(theme.backgroundColorValue), fontSize = 10.sp)
            }
            Column(Modifier.weight(1f)) {
                Text(theme.name, color = Paper, fontSize = 15.sp)
                Text("by ${theme.author}", color = Color.Gray, fontSize = 11.sp)
            }
            if (active?.name == theme.name) {
                Text("✓", color = Gold, fontSize = 18.sp)
            }
            Text(
                "Delete",
                color = Color.Gray,
                fontSize = 12.sp,
                modifier = Modifier
                    .clickable { deleting = theme }
                    .padding(start = 14.dp, end = 4.dp)
            )
        }
    }

    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.Start) {
        TextButton(onClick = { picker.launch(arrayOf("application/octet-stream", "application/zip")) }) {
            Text("Import .ntheme", color = Gold, fontSize = 13.sp)
        }
        if (active != null) {
            TextButton(onClick = { scope.launch { manager.deactivate() } }) {
                Text("Use built-in colours", color = Color.Gray, fontSize = 13.sp)
            }
        }
    }

    message?.let { text ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text("Community theme") },
            text = { Text(text) },
            confirmButton = { TextButton(onClick = { message = null }) { Text("OK") } }
        )
    }

    deleting?.let { theme ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete ${theme.name}?") },
            text = { Text("The files are removed from this device. You can import the package again later.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { manager.delete(theme) }
                    deleting = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } }
        )
    }
}
