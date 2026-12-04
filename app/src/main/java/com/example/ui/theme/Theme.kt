package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PortfolioExtendedColors(
    val canvas: Color,
    val surfaceElevated: Color,
    val hairlineBorder: Color,
    val electricAccent: Color,
    val cyanAccent: Color,
    val inkMuted: Color,
    val inkSubtle: Color,
    val success: Color,
    val successContainer: Color,
    val terminalBg: Color,
    val warningAccent: Color
)

val LocalPortfolioColors = staticCompositionLocalOf {
    PortfolioExtendedColors(
        canvas = SlateCanvas,
        surfaceElevated = SlateSurfaceElevated,
        hairlineBorder = SlateBorder,
        electricAccent = ElectricBlue,
        cyanAccent = CyanMint,
        inkMuted = InkMuted,
        inkSubtle = InkSubtle,
        success = EmeraldSuccess,
        successContainer = EmeraldContainer,
        terminalBg = SlateSurface,
        warningAccent = AmberHighlight
    )
}

private val PortfolioDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = SlateCanvas,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = ElectricBlue,
    secondary = CyanMint,
    onSecondary = SlateCanvas,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = CyanMint,
    tertiary = CobaltPrimary,
    onTertiary = InkPrimary,
    background = SlateCanvas,
    onBackground = InkPrimary,
    surface = SlateSurface,
    onSurface = InkPrimary,
    surfaceVariant = SlateSurfaceHigher,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateSurfaceElevated,
    surfaceContainerHigh = SlateSurfaceHigher,
    outline = SlateBorderBright,
    outlineVariant = SlateBorder,
    error = CoralError,
    onError = SlateCanvas,
    errorContainer = CoralErrorContainer,
    onErrorContainer = CoralError
)

val PortfolioShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VikramPortfolioTheme(
    content: @Composable () -> Unit
) {
    val extendedColors = PortfolioExtendedColors(
        canvas = SlateCanvas,
        surfaceElevated = SlateSurfaceElevated,
        hairlineBorder = SlateBorder,
        electricAccent = ElectricBlue,
        cyanAccent = CyanMint,
        inkMuted = InkMuted,
        inkSubtle = InkSubtle,
        success = EmeraldSuccess,
        successContainer = EmeraldContainer,
        terminalBg = SlateSurface,
        warningAccent = AmberHighlight
    )

    CompositionLocalProvider(LocalPortfolioColors provides extendedColors) {
        MaterialTheme(
            colorScheme = PortfolioDarkColorScheme,
            typography = PortfolioTypography,
            shapes = PortfolioShapes,
            content = content
        )
    }
}
