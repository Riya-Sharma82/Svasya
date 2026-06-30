package com.svasya.presentation.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ── Brand colors ──────────────────────────────────────────────────────────
object SvasyaColors {
    val Background      = Color(0xFF141412)
    val Surface         = Color(0xFF1C1C1A)
    val SurfaceVariant  = Color(0xFF222220)

    val Primary         = Color(0xFF1D9E75)   // teal
    val PrimaryDim      = Color(0xFF085041)
    val PrimaryText     = Color(0xFF9FE1CB)

    val PurpleAccent    = Color(0xFFAFA9EC)
    val PurpleDim       = Color(0xFF3C3489)

    val OrangeAccent    = Color(0xFFF5A88F)
    val AmberAccent     = Color(0xFFF0B87A)
    val AmberDim        = Color(0xFF633806)

    val TextPrimary     = Color(0xFFFAF9F5)
    val TextSecondary   = Color(0xFFC2C0B6)
    val TextMuted       = Color(0xFF6B6B63)

    val Divider         = Color(0xFF2A2A28)
}

// ── Dark color scheme ─────────────────────────────────────────────────────
private val DarkColorScheme = darkColorScheme(
    primary          = SvasyaColors.Primary,
    background       = SvasyaColors.Background,
    surface          = SvasyaColors.Surface,
    onPrimary        = SvasyaColors.TextPrimary,
    onBackground     = SvasyaColors.TextPrimary,
    onSurface        = SvasyaColors.TextPrimary,
)

@Composable
fun SvasyaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content,
    )
}
