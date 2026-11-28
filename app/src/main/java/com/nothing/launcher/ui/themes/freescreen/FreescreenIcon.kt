package com.nothing.launcher.ui.themes.freescreen

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.launcher.data.AppInfo
import com.nothing.launcher.ui.currentFont
import com.nothing.launcher.ui.themes.ThemeAppIcon

/**
 * One icon on the Freescreen canvas. In edit mode it gains a subtle accent
 * border so it is obvious what can be dragged.
 */
@Composable
fun FreescreenIcon(
    app: AppInfo,
    label: String,
    iconSize: Int,
    labelSize: Int,
    showLabel: Boolean,
    editMode: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        ThemeAppIcon(
            app = app,
            size = iconSize.dp,
            corner = 0.dp,
            modifier = if (editMode) {
                Modifier.border(1.dp, accent.copy(alpha = .55f), RoundedCornerShape(14.dp))
                    .padding(3.dp)
            } else {
                Modifier
            }
        )
        if (showLabel) {
            Text(
                label,
                color = Color(0xFFF3F1E8),
                fontSize = labelSize.sp,
                fontFamily = currentFont(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width((iconSize + 26).dp).padding(top = 3.dp)
            )
        }
    }
}
