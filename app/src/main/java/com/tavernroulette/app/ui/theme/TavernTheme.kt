package com.tavernroulette.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object TavernColors {
    val DeepMahogany = Color(0xFF120B07)
    val TableWoodDark = Color(0xFF1E120B)
    val TableWoodMid = Color(0xFF2D1B10)
    val TableWoodLight = Color(0xFF3E2618)
    val NeonAmber = Color(0xFFFFB300)
    val NeonAmberGlow = Color(0xFFFFD54F)
    val NeonCrimson = Color(0xFFE53935)
    val NeonCrimsonBright = Color(0xFFFF5252)
    val NeonEmerald = Color(0xFF00E676)
    val NeonCyan = Color(0xFF29B6F6)
    val BrassGold = Color(0xFFD4AF37)
    val SteelDark = Color(0xFF252930)
    val SteelLight = Color(0xFF4A515E)
    val TextPrimary = Color(0xFFFDF6EC)
    val TextSecondary = Color(0xFFCBBBA8)
    val CardSurface = Color(0xFF1F1612)
}

private val TavernColorScheme = darkColorScheme(
    primary = TavernColors.NeonAmber,
    onPrimary = TavernColors.DeepMahogany,
    secondary = TavernColors.NeonEmerald,
    onSecondary = TavernColors.DeepMahogany,
    tertiary = TavernColors.NeonCrimson,
    onTertiary = Color.White,
    background = TavernColors.DeepMahogany,
    onBackground = TavernColors.TextPrimary,
    surface = TavernColors.CardSurface,
    onSurface = TavernColors.TextPrimary,
    surfaceVariant = TavernColors.TableWoodMid,
    onSurfaceVariant = TavernColors.TextSecondary,
    error = TavernColors.NeonCrimsonBright,
    onError = Color.White
)

private val TavernTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp
    )
)

@Composable
fun TavernTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TavernColorScheme,
        typography = TavernTypography,
        content = content
    )
}
