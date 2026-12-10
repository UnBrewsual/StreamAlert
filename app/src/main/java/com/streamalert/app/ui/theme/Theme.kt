package com.streamalert.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val MintAccent = Color(0xFF34D399)
val MintContainer = Color(0xFF0F2E24)
val SlateSurface = Color(0xFF161A22)
val CharcoalBackground = Color(0xFF0D0F14)
val MutedText = Color(0xFF9CA3AF)
val DangerRed = Color(0xFFF87171)

private val StreamAlertColorScheme = darkColorScheme(
    primary = MintAccent,
    onPrimary = Color(0xFF062118),
    primaryContainer = MintContainer,
    onPrimaryContainer = MintAccent,
    background = CharcoalBackground,
    onBackground = Color(0xFFF3F4F6),
    surface = SlateSurface,
    onSurface = Color(0xFFF3F4F6),
    surfaceVariant = Color(0xFF202632),
    onSurfaceVariant = MutedText,
    outline = Color(0xFF2F3747),
    error = DangerRed
)

private val StreamAlertTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontSize = 17.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    labelLarge = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold
    )
)

@Composable
fun StreamAlertTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StreamAlertColorScheme,
        typography = StreamAlertTypography,
        content = content
    )
}
