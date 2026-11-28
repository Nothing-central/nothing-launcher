@file:OptIn(
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

package com.nothing.launcher.ui.themes.search

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.launcher.data.AppInfo
import com.nothing.launcher.ui.currentAccent
import com.nothing.launcher.ui.currentFont
import com.nothing.launcher.ui.themes.AppLabel

/**
 * Plain result list. Each row can be swiped left or right to run the
 * configured per-row action.
 */
@Composable
fun SearchResults(
    results: List<AppInfo>,
    labelOf: (AppInfo) -> String,
    showPackageHint: Boolean,
    onLaunch: (AppInfo) -> Unit,
    onLongPress: (AppInfo) -> Unit,
    onSwipeLeft: (AppInfo) -> Unit,
    onSwipeRight: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
    sectionLabel: String? = null
) {
    val accent = currentAccent()

    LazyColumn(modifier.fillMaxWidth()) {
        if (sectionLabel != null) {
            item {
                Text(
                    sectionLabel,
                    color = accent.copy(alpha = .45f),
                    fontSize = 10.sp,
                    fontFamily = currentFont(),
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                )
            }
        }
        items(results, key = { "${it.packageName}-${it.activityName}" }) { app ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .pointerInput(app.packageName, onSwipeLeft, onSwipeRight) {
                        var drag = 0f
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { _, amount -> drag += amount },
                            onDragEnd = {
                                if (drag < -120f) onSwipeLeft(app)
                                if (drag > 120f) onSwipeRight(app)
                                drag = 0f
                            }
                        )
                    }
                    .combinedClickable(
                        onClick = { onLaunch(app) },
                        onLongClick = { onLongPress(app) }
                    )
                    .padding(vertical = 9.dp)
            ) {
                AppLabel(text = labelOf(app), color = accent, fontSize = 20)
                if (showPackageHint) {
                    Row {
                        Text(
                            app.packageName,
                            color = accent.copy(alpha = .35f),
                            fontSize = 11.sp,
                            fontFamily = currentFont(),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
