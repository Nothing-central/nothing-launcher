package com.nothing.launcher.ui.themes.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.launcher.ui.currentFont

/**
 * The search field that fills the top of the Search home screen. Gold text on
 * black, no border, no decoration.
 */
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    accent: Color,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .background(Color(0xCC0A0A0A))
            .padding(horizontal = 4.dp, vertical = 10.dp),
        textStyle = TextStyle(color = accent, fontSize = 24.sp, fontFamily = currentFont()),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        decorationBox = { inner ->
            Box {
                if (query.isEmpty()) {
                    Text(
                        "Search",
                        color = accent.copy(alpha = .35f),
                        fontSize = 24.sp,
                        fontFamily = currentFont()
                    )
                }
                inner()
            }
        }
    )
}
