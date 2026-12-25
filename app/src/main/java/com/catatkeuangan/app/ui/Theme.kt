package com.catatkeuangan.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Hijau = Color(0xFF12A36B)
val HijauTua = Color(0xFF0B5D4B)
val Emas = Color(0xFFFFC94D)

/** Warna yang berbeda antara mode terang dan gelap, di luar skema Material. */
data class ExtraColors(
    val income: Color,
    val expense: Color,
    val transfer: Color,
    val gradientMain: Brush,
    val gradientExpense: Brush,
    val gradientTransfer: Brush,
    val strongButton: Color,
    val paper: Color,
    val ink: Color,
    val inkSoft: Color,
    val dash: Color,
    val shadow: Color,
)

private val LightExtra = ExtraColors(
    income = Color(0xFF0E9A62),
    expense = Color(0xFFE5484D),
    transfer = Color(0xFF3B6FE0),
    gradientMain = Brush.linearGradient(listOf(Color(0xFF0B5D4B), Color(0xFF12A36B), Color(0xFF3CCB8F))),
    gradientExpense = Brush.linearGradient(listOf(Color(0xFFB3261E), Color(0xFFE5484D), Color(0xFFFF7A6B))),
    gradientTransfer = Brush.linearGradient(listOf(Color(0xFF1D3FA8), Color(0xFF3B6FE0), Color(0xFF6E9CFF))),
    strongButton = HijauTua,
    paper = Color(0xFFFFFEFA),
    ink = Color(0xFF2B2B2B),
    inkSoft = Color(0xFF777777),
    dash = Color(0xFFB7B7B7),
    shadow = Hijau,
)

private val DarkExtra = ExtraColors(
    income = Color(0xFF4FE0A0),
    expense = Color(0xFFFF7B7F),
    transfer = Color(0xFF8DB0FF),
    gradientMain = Brush.linearGradient(listOf(Color(0xFF06362C), Color(0xFF0B6B4E), Color(0xFF12936A))),
    gradientExpense = Brush.linearGradient(listOf(Color(0xFF5E1512), Color(0xFF9C2A2A), Color(0xFFC0443F))),
    gradientTransfer = Brush.linearGradient(listOf(Color(0xFF14275E), Color(0xFF24489E), Color(0xFF3863C4))),
    strongButton = Color(0xFF1FB57A),
    paper = Color(0xFF232A27),
    ink = Color(0xFFE8EEEA),
    inkSoft = Color(0xFF9AA8A1),
    dash = Color(0xFF4A5751),
    shadow = Color.Black,
)

val LocalExtra = staticCompositionLocalOf { LightExtra }

object AppColors {
    val extra: ExtraColors
        @Composable @ReadOnlyComposable get() = LocalExtra.current
}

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
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFE6ECE8),
    outline = Color(0xFFC3CEC8),
    outlineVariant = Color(0xFFDCE4DF),
    error = Color(0xFFE5484D),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF4FE0A0),
    onPrimary = Color(0xFF00391F),
    primaryContainer = Color(0xFF0F4A37),
    onPrimaryContainer = Color(0xFFC9F3DE),
    secondary = Color(0xFF9FD8BF),
    onSecondary = Color(0xFF06291D),
    secondaryContainer = Color(0xFF1F3B32),
    onSecondaryContainer = Color(0xFFCDEBDD),
    background = Color(0xFF0D1311),
    onBackground = Color(0xFFE3EAE6),
    surface = Color(0xFF0D1311),
    onSurface = Color(0xFFE3EAE6),
    surfaceVariant = Color(0xFF26302C),
    onSurfaceVariant = Color(0xFF9DABA4),
    surfaceContainerLowest = Color(0xFF161E1B),
    surfaceContainerLow = Color(0xFF18211E),
    surfaceContainer = Color(0xFF1B2421),
    surfaceContainerHigh = Color(0xFF1F2925),
    surfaceContainerHighest = Color(0xFF29342F),
    outline = Color(0xFF52615A),
    outlineVariant = Color(0xFF2E3A35),
    error = Color(0xFFFF7B7F),
    inverseSurface = Color(0xFFE3EAE6),
    inverseOnSurface = Color(0xFF1B2421),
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
fun isAppDark(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun AppTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalExtra provides if (dark) DarkExtra else LightExtra) {
        MaterialTheme(
            colorScheme = if (dark) Dark else Light,
            shapes = AppShapes,
            typography = AppType,
            content = content,
        )
    }
}

val Mono = TextStyle(fontFamily = FontFamily.Monospace)
