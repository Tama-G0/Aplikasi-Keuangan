package com.catatkeuangan.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Hijau = Color(0xFF12A36B)
val HijauTua = Color(0xFF0B5D4B)
val Merah = Color(0xFFE5484D)
val Emas = Color(0xFFFFC94D)

/** Gradasi utama aplikasi (kartu saldo, header). */
val GradasiUtama = Brush.linearGradient(listOf(Color(0xFF0B5D4B), Color(0xFF12A36B), Color(0xFF3CCB8F)))
val GradasiMerah = Brush.linearGradient(listOf(Color(0xFFB3261E), Color(0xFFE5484D), Color(0xFFFF7A6B)))

private val Light = lightColorScheme(
    primary = Hijau,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD4F5E5),
    onPrimaryContainer = Color(0xFF003D27),
    secondary = HijauTua,
    secondaryContainer = Color(0xFFDDEFE6),
    onSecondaryContainer = Color(0xFF0B2A1F),
    background = Color(0xFFF3F6F4),
    onBackground = Color(0xFF14201B),
    surface = Color(0xFFF3F6F4),
    onSurface = Color(0xFF14201B),
    onSurfaceVariant = Color(0xFF66756D),
    surfaceVariant = Color(0xFFE6ECE8),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color(0xFFF7FAF8),
    surfaceContainerHigh = Color(0xFFEDF2EF),
    surfaceContainerHighest = Color(0xFFE6ECE8),
    outline = Color(0xFFC3CEC8),
    outlineVariant = Color(0xFFDCE4DF),
    error = Merah,
)

private val Dark = darkColorScheme(
    primary = Color(0xFF5EDCA3),
    onPrimary = Color(0xFF00391F),
    primaryContainer = Color(0xFF00513A),
    onPrimaryContainer = Color(0xFFC9F3DE),
    secondary = Color(0xFF9FD8BF),
    secondaryContainer = Color(0xFF23423A),
    background = Color(0xFF0F1513),
    surface = Color(0xFF0F1513),
    surfaceContainerLowest = Color(0xFF18201D),
    surfaceContainerLow = Color(0xFF1A2420),
    surfaceContainer = Color(0xFF1E2925),
    surfaceContainerHigh = Color(0xFF25312C),
    surfaceContainerHighest = Color(0xFF2C3833),
    error = Color(0xFFFF8A80),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

private val base = Typography()
private val AppType = base.copy(
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Bold),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Dark else Light,
        shapes = AppShapes,
        typography = AppType,
        content = content,
    )
}

val Mono = TextStyle(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
