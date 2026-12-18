package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object TaMapsSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
}

object TaMapsRadii {
    val small = 10.dp
    val medium = 16.dp
    val large = 20.dp
    val pill = 28.dp
}

object TaMapsGradients {
    val navyBackdrop = Brush.verticalGradient(
        colors = listOf(Color(0xFF050F1E), DeepNavy, MidnightBlue)
    )
    val electricGlow = Brush.horizontalGradient(
        colors = listOf(ElectricBlue, NeonBlue)
    )
    val goldAccent = Brush.horizontalGradient(
        colors = listOf(GoldAccent, GoldDeep)
    )
    val emeraldAction = Brush.horizontalGradient(
        colors = listOf(Color(0xFF17C66C), Color(0xFF0B8F4C))
    )
    val amberAction = Brush.horizontalGradient(
        colors = listOf(Color(0xFFF6AA2B), Color(0xFFD6780A))
    )
    val blueAction = Brush.horizontalGradient(
        colors = listOf(Color(0xFF1A9AFF), Color(0xFF0E5FD6))
    )
    val glassCard = Brush.verticalGradient(
        colors = listOf(Color(0xEE102C49), Color(0xE607172B))
    )
    val neonFrame = Brush.linearGradient(
        colors = listOf(NeonBlue.copy(alpha = 0.72f), ElectricBlue.copy(alpha = 0.45f), NeonBlue.copy(alpha = 0.72f))
    )
    val weatherBackdrop = Brush.verticalGradient(
        colors = listOf(Color(0xFF12467F), Color(0xFF0B274C), DeepNavy)
    )
}

val TaMapsShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val TaMapsDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = TextWhite,
    primaryContainer = ElevatedNavy,
    onPrimaryContainer = NeonBlue,
    secondary = GoldAccent,
    onSecondary = DeepNavy,
    secondaryContainer = Color(0xFF33260B),
    onSecondaryContainer = GoldAccent,
    tertiary = NeonBlue,
    onTertiary = DeepNavy,
    background = DeepNavy,
    onBackground = TextWhite,
    surface = MidnightBlue,
    onSurface = TextWhite,
    surfaceVariant = ElevatedNavy,
    onSurfaceVariant = TextSecondary,
    outline = DividerNavy,
    outlineVariant = GlassBorder,
    error = ErrorRed,
    onError = TextWhite,
)

private val TaMapsLightColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = TextWhite,
    primaryContainer = LightSurfaceVariant,
    onPrimaryContainer = DeepNavy,
    secondary = GoldDeep,
    onSecondary = TextWhite,
    secondaryContainer = Color(0xFFFFF2D6),
    onSecondaryContainer = Color(0xFF4D3300),
    tertiary = NeonBlue,
    onTertiary = DeepNavy,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    outlineVariant = ElectricBlue.copy(alpha = 0.35f),
    error = ErrorRed,
    onError = TextWhite,
)

val LocalReduceMotion = staticCompositionLocalOf { false }
val LocalHighContrast = staticCompositionLocalOf { false }
val LocalIsDarkTheme = staticCompositionLocalOf { true }

@Composable
fun TaMapsTheme(
    reduceMotion: Boolean = false,
    highContrast: Boolean = false,
    themeMode: String = "dark", // "dark", "light", "auto"
    content: @Composable () -> Unit,
) {
    val useDark = when (themeMode) {
        "light" -> false
        "auto" -> isSystemInDarkTheme()
        else -> true
    }

    val baseScheme = if (useDark) TaMapsDarkColorScheme else TaMapsLightColorScheme
    val scheme = if (highContrast) {
        if (useDark) {
            baseScheme.copy(
                background = Color(0xFF02070F),
                surface = Color(0xFF071324),
                onSurfaceVariant = Color(0xFFD6E2F0),
                outline = NeonBlue,
            )
        } else {
            baseScheme.copy(
                background = Color(0xFFFFFFFF),
                surface = Color(0xFFF5F8FC),
                onBackground = Color(0xFF000000),
                onSurface = Color(0xFF000000),
                outline = ElectricBlue,
            )
        }
    } else {
        baseScheme
    }

    CompositionLocalProvider(
        LocalReduceMotion provides reduceMotion,
        LocalHighContrast provides highContrast,
        LocalIsDarkTheme provides useDark,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = TaMapsTypography,
            shapes = TaMapsShapes,
            content = content,
        )
    }
}
