package com.irfan.kidsvirtualworld.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Cream = Color(0xFFFFF8E7)
val CardWhite = Color(0xFFFFFDF6)
val Ink = Color(0xFF2B1B12)
val InkSoft = Color(0xFF6B5546)
val Orange = Color(0xFFFF8A3D)
val OrangeDark = Color(0xFFE06A1E)
val Green = Color(0xFF2FA86A)
val Blue = Color(0xFF3E8ED0)
val Yellow = Color(0xFFFFD23F)
val YellowSoft = Color(0xFFFFF3C4)
val Pink = Color(0xFFE85D93)
val LineSoft = Color(0xFFEADFC8)
val PeachSoft = Color(0xFFFFE9D2)

private val LightColors = lightColorScheme(
    primary = Orange,
    onPrimary = Color.White,
    primaryContainer = PeachSoft,
    onPrimaryContainer = Ink,
    secondary = Green,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8F3E3),
    onSecondaryContainer = Ink,
    tertiary = Blue,
    onTertiary = Color.White,
    background = Cream,
    onBackground = Ink,
    surface = CardWhite,
    onSurface = Ink,
    surfaceVariant = Color(0xFFFFF1D6),
    onSurfaceVariant = InkSoft,
    outline = LineSoft,
    outlineVariant = LineSoft,
    error = Color(0xFFC0392B),
    onError = Color.White
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.ExtraBold, color = Ink),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, color = Ink),
    titleMedium = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold, color = Ink),
    bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal, color = Ink),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Normal, color = Ink),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal, color = InkSoft),
    labelLarge = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold),
    labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun KidsWorldTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
