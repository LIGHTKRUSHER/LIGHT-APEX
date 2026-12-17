package com.lightapex.omni.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object ApexColors {
    val bg = Color(0xFF040312)
    val bgDeep = Color(0xFF080522)
    val card = Color(0xFF0B0824)
    val card2 = Color(0xFF120D36)
    val inputBg = Color(0xFF06041A)
    val border = Color(0xFFC026D3)
    val cyan = Color(0xFF00D2FF)
    val pink = Color(0xFFE879F9)
    val violet = Color(0xFF9333EA)
    val text = Color(0xFFF5F3FF)
    val muted = Color(0xFFC4B5FD)
    val desc = Color(0xFFDDD6FE)
    val sky = Color(0xFF38BDF8)
    val rose = Color(0xFFFDA4AF)
    val cardBorder = Color(0x61C026D3)
    val cyanBorder = Color(0x7300D2FF)
    val selectedBorder = Color(0xFFF5D0FE)
    val ink = Color(0xFF050316)
}

private val ApexDarkScheme = darkColorScheme(
    primary = ApexColors.cyan,
    onPrimary = Color.Black,
    secondary = ApexColors.pink,
    onSecondary = Color.Black,
    tertiary = ApexColors.violet,
    background = ApexColors.bg,
    onBackground = ApexColors.text,
    surface = ApexColors.card,
    onSurface = ApexColors.text,
    outline = ApexColors.border
)

@Composable
fun ApexTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ApexDarkScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}
