package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PlateCheckExtendedColors(
    val scoreGreen: Color,
    val scoreTrack: Color,
    val positiveBg: Color,
    val positiveText: Color,
    val negativeBg: Color,
    val negativeText: Color,
    val warnBg: Color,
    val warnText: Color,
    val barAmber: Color,
    val barRed: Color,
    val crispBorder: Color,
    val hairlineBorder: Color,
    val labelText: Color,
    val subtleSurface: Color
)

private val LightExtendedColors = PlateCheckExtendedColors(
    scoreGreen = ScoreGreen,
    scoreTrack = ScoreTrack,
    positiveBg = ForestGreenSoft,
    positiveText = ForestGreenText,
    negativeBg = GapRoseBg,
    negativeText = GapRoseText,
    warnBg = WarnAmberBg,
    warnText = WarnAmberText,
    barAmber = BarAmber,
    barRed = BarRed,
    crispBorder = CrispInkBorder,
    hairlineBorder = SoftHairline,
    labelText = InkLabel,
    subtleSurface = SubtleSurface
)

private val DarkExtendedColors = PlateCheckExtendedColors(
    scoreGreen = DarkPrimary,
    scoreTrack = Color(0xFF283730),
    positiveBg = DarkPrimaryContainer,
    positiveText = DarkOnPrimaryContainer,
    negativeBg = DarkGapBg,
    negativeText = DarkGapText,
    warnBg = DarkWarnBg,
    warnText = DarkWarnText,
    barAmber = Color(0xFFE0A43B),
    barRed = Color(0xFFE86A5F),
    crispBorder = Color(0xFFD5DFD8),
    hairlineBorder = DarkBorder,
    labelText = DarkInkSecondary,
    subtleSurface = DarkSurfaceHigh
)

val LocalPlateCheckColors = staticCompositionLocalOf { LightExtendedColors }

private val PlateCheckLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = PureWhite,
    primaryContainer = ForestGreenSoft,
    onPrimaryContainer = ForestGreenText,
    secondary = ForestGreenMuted,
    onSecondary = PureWhite,
    secondaryContainer = SubtleSurface,
    onSecondaryContainer = InkPrimary,
    tertiary = BarAmber,
    onTertiary = PureWhite,
    background = SageCanvas,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SubtleSurface,
    onSurfaceVariant = InkSecondary,
    outline = SoftHairline,
    outlineVariant = ScoreTrack,
    error = BarRed,
    onError = PureWhite,
    errorContainer = GapRoseBg,
    onErrorContainer = GapRoseText
)

private val PlateCheckDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF06251A),
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = ForestGreenMuted,
    onSecondary = DarkCanvas,
    secondaryContainer = DarkSurfaceHigh,
    onSecondaryContainer = DarkInk,
    tertiary = Color(0xFFE0A43B),
    onTertiary = DarkCanvas,
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkBorder,
    outlineVariant = Color(0xFF23302A),
    error = Color(0xFFE86A5F),
    onError = DarkCanvas,
    errorContainer = DarkGapBg,
    onErrorContainer = DarkGapText
)

val PlateCheckShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun PlateCheckTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PlateCheckDarkColorScheme else PlateCheckLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalPlateCheckColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PlateCheckTypography,
            shapes = PlateCheckShapes,
            content = content
        )
    }
}
