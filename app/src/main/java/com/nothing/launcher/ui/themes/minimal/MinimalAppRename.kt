package com.nothing.launcher.ui.themes.minimal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.launcher.data.LauncherPreferences
import kotlinx.coroutines.launch

/**
 * Shared rename dialog for the Minimal module. Keep the current label visible
 * so the user knows what they are replacing.
 */
@Composable
fun MinimalRenameDialog(
    packageName: String,
    currentLabel: String,
    prefs: LauncherPreferences,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf(currentLabel) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename app", fontWeight = FontWeight.Medium) },
        text = {
            Column(Modifier.fillMaxWidth()) {
                Text(
                    "Shown as: $currentLabel",
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    label = { Text("Display name") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                scope.launch { prefs.renameApp(packageName, text.trim()) }
                onDismiss()
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
