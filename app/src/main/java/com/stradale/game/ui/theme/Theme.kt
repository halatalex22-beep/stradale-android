package com.stradale.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object StradaleColors {
    val RacingGreen = Color(0xFF053B2E)
    val DeepEmerald = Color(0xFF0A2E26)
    val EmeraldBorder = Color(0xFF044A3B)
    val MintAccent = Color(0xFF4ADE80)
    val CyanProgress = Color(0xFF3B82F6)
    val LimeNeon = Color(0xFFD9F94E)
    val GoldBadge = Color(0xFFFACC15)
    val Background = Color(0xFFF4F6F5)
    val CardSurface = Color(0xFFEFF2F0)
    val White = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF0F172A)
    val TextSecondary = Color(0xFF64748B)
    val RejectRed = Color(0xFFDC2626)
    val AcceptGreen = Color(0xFF16A34A)
    val Divider = Color(0xFFE2E8F0)
}

private val StradaleColorScheme = lightColorScheme(
    primary = StradaleColors.RacingGreen,
    onPrimary = Color.White,
    secondary = StradaleColors.MintAccent,
    onSecondary = StradaleColors.DeepEmerald,
    tertiary = StradaleColors.LimeNeon,
    background = StradaleColors.Background,
    onBackground = StradaleColors.TextPrimary,
    surface = StradaleColors.White,
    onSurface = StradaleColors.TextPrimary,
    surfaceVariant = StradaleColors.CardSurface,
    onSurfaceVariant = StradaleColors.TextSecondary,
    error = StradaleColors.RejectRed,
    outline = StradaleColors.Divider
)

private val StradaleTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        letterSpacing = 0.6.sp
    )
)

@Composable
fun StradaleTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StradaleColorScheme,
        typography = StradaleTypography,
        content = content
    )
}
