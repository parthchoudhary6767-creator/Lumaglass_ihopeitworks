package com.lumaglass.keyboard.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumaglass.keyboard.fonts.BuiltInFont

private val LumaDarkColorScheme = darkColorScheme(
    primary = Color(0xFF5B9BFF),
    onPrimary = Color(0xFF0A1426),
    primaryContainer = Color(0xFF1F2A3C),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary = Color(0xFF9AA3B2),
    onSecondary = Color(0xFF16181D),
    secondaryContainer = Color(0xFF252830),
    onSecondaryContainer = Color(0xFFE5E7EB),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF06261B),
    background = Color(0xFF111215),
    onBackground = Color(0xFFF3F4F6),
    surface = Color(0xFF191B20),
    onSurface = Color(0xFFF3F4F6),
    surfaceVariant = Color(0xFF23262D),
    onSurfaceVariant = Color(0xFF9CA3AF),
    outline = Color(0xFF323640),
    outlineVariant = Color(0xFF262932),
    error = Color(0xFFEF6B73),
    onError = Color(0xFF33090D),
)

private val LumaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun LumaGlassAppTheme(
    displayFont: FontFamily = BuiltInFont.SPACE_GROTESK.toFontFamily(),
    bodyFont: FontFamily = BuiltInFont.INTER.toFontFamily(),
    content: @Composable () -> Unit,
) {
    val typography = Typography(
        displaySmall = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 30.sp,
            lineHeight = 36.sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 30.sp,
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
        ),
        titleLarge = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 19.sp,
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        ),
    )

    MaterialTheme(
        colorScheme = LumaDarkColorScheme,
        typography = typography,
        shapes = LumaShapes,
        content = content,
    )
}
