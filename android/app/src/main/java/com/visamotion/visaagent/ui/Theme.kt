package com.visamotion.visaagent.ui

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

/** FreeMilk palette */
object Milk {
    val Canvas = Color(0xFFFFFBF2)
    val Surface = Color(0xFFFFFFFF)
    val Surface2 = Color(0xFFF3EFE8)
    val Ink = Color(0xFF111111)
    val Dim = Color(0xFF6B6560)
    val Faint = Color(0xFF9C968F)
    val Line = Color(0xFFEAE3D8)
    val Green = Color(0xFF2FB457)
    val Sky = Color(0xFF8ECBF5)
    val Mint = Color(0xFFA8E6B0)
    val Peach = Color(0xFFFFD9B3)
    val Brown = Color(0xFF8A5A2B)
}

private val MilkScheme = lightColorScheme(
    primary = Milk.Ink,
    onPrimary = Color.White,
    secondary = Milk.Surface2,
    onSecondary = Milk.Ink,
    background = Milk.Canvas,
    onBackground = Milk.Ink,
    surface = Milk.Surface,
    onSurface = Milk.Ink,
    surfaceVariant = Milk.Surface2,
    onSurfaceVariant = Milk.Dim,
    outline = Milk.Line,
    error = Milk.Brown
)

private val MilkShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val MilkType = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Milk.Ink),
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Milk.Ink),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Milk.Ink),
    bodyMedium = TextStyle(fontSize = 14.5.sp, lineHeight = 22.sp, color = Milk.Ink),
    bodySmall = TextStyle(fontSize = 12.5.sp, lineHeight = 18.sp, color = Milk.Dim),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Milk.Dim)
)

@Composable
fun VisaAgentTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = MilkScheme, shapes = MilkShapes, typography = MilkType, content = content)
}
