package com.example.go_grabapps.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.R
import com.example.go_grabapps.ui.theme.TextPrimary

val BootstrapFontFamily = FontFamily(
    Font(R.font.bootstrap_icons)
)

@Composable
fun BiIcon(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = TextPrimary
) {
    val glyph = BootstrapIconMap.get(name)
    Text(
        text = glyph.toString(),
        modifier = modifier,
        fontFamily = BootstrapFontFamily,
        fontSize = size.value.sp,
        color = tint,
        lineHeight = size.value.sp
    )
}
