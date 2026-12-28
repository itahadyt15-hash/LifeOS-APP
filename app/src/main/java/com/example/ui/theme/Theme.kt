package com.example.ui.theme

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
data class LifeOsSemanticColors(
    val isDark: Boolean,
    val bgPrimary: Color,
    val bgElevated: Color,
    val cardBorder: Color,
    val cardBorderStrong: Color,
    val textMuted: Color,
    val verified: Color,
    val verifiedContainer: Color,
    val verifiedOnContainer: Color,
    val unverified: Color,
    val unverifiedContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val warningOnContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val dangerOnContainer: Color,
    val violetAccent: Color,
    val violetContainer: Color,
    val violetOnContainer: Color,
)

private val DarkSemanticColors = LifeOsSemanticColors(
    isDark = true,
    bgPrimary = MidnightBg,
    bgElevated = GraphiteCard,
    cardBorder = SlateBorder,
    cardBorderStrong = SlateBorderBright,
    textMuted = TextMutedDark,
    verified = TealSuccess,
    verifiedContainer = TealContainer,
    verifiedOnContainer = TealOnContainer,
    unverified = InfoSlate,
    unverifiedContainer = InfoContainer,
    warning = AmberWarning,
    warningContainer = AmberContainer,
    warningOnContainer = AmberOnContainer,
    danger = RedDanger,
    dangerContainer = RedContainer,
    dangerOnContainer = RedOnContainer,
    violetAccent = VioletSecondary,
    violetContainer = VioletContainer,
    violetOnContainer = VioletOnContainer,
)

private val LightSemanticColors = LifeOsSemanticColors(
    isDark = false,
    bgPrimary = LightBg,
    bgElevated = LightCard,
    cardBorder = LightBorder,
    cardBorderStrong = LightBorderBright,
    textMuted = TextMutedLight,
    verified = TealSuccessLight,
    verifiedContainer = TealContainerLight,
    verifiedOnContainer = TealOnContainerLight,
    unverified = CobaltPrimaryLight,
    unverifiedContainer = CobaltContainerLight,
    warning = AmberWarningLight,
    warningContainer = AmberContainerLight,
    warningOnContainer = AmberOnContainerLight,
    danger = RedDangerLight,
    dangerContainer = RedContainerLight,
    dangerOnContainer = RedOnContainerLight,
    violetAccent = VioletSecondaryLight,
    violetContainer = VioletContainerLight,
    violetOnContainer = VioletOnContainerLight,
)

val LocalLifeOsColors = staticCompositionLocalOf { DarkSemanticColors }
val LocalReducedMotion = staticCompositionLocalOf { false }

private val LifeOsDarkColorScheme = darkColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color(0xFF041026),
    primaryContainer = CobaltContainer,
    onPrimaryContainer = CobaltOnContainer,
    secondary = VioletSecondary,
    onSecondary = Color(0xFF130D36),
    secondaryContainer = VioletContainer,
    onSecondaryContainer = VioletOnContainer,
    tertiary = TealSuccess,
    onTertiary = Color(0xFF042220),
    tertiaryContainer = TealContainer,
    onTertiaryContainer = TealOnContainer,
    background = MidnightBg,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = GraphiteCardHigh,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = MidnightBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = GraphiteCard,
    surfaceContainerHigh = GraphiteCardHigh,
    surfaceContainerHighest = GraphiteCardHighest,
    outline = SlateBorderBright,
    outlineVariant = SlateBorder,
    error = RedDanger,
    onError = Color(0xFF28070B),
    errorContainer = RedContainer,
    onErrorContainer = RedOnContainer,
)

private val LifeOsLightColorScheme = lightColorScheme(
    primary = CobaltPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = CobaltContainerLight,
    onPrimaryContainer = CobaltOnContainerLight,
    secondary = VioletSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = VioletContainerLight,
    onSecondaryContainer = VioletOnContainerLight,
    tertiary = TealSuccessLight,
    onTertiary = Color.White,
    tertiaryContainer = TealContainerLight,
    onTertiaryContainer = TealOnContainerLight,
    background = LightBg,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightCardHigh,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightBg,
    surfaceContainer = LightCard,
    surfaceContainerHigh = LightCardHigh,
    surfaceContainerHighest = LightCardHighest,
    outline = LightBorderBright,
    outlineVariant = LightBorder,
    error = RedDangerLight,
    onError = Color.White,
    errorContainer = RedContainerLight,
    onErrorContainer = RedOnContainerLight,
)

val LifeOsShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LifeOsTheme(
    darkTheme: Boolean = true,
    scriptCategory: com.example.ui.l10n.ScriptCategory = com.example.ui.l10n.ScriptCategory.LATIN,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) LifeOsDarkColorScheme else LifeOsLightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors
    val typography = lifeOsTypography(scriptCategory)

    CompositionLocalProvider(
        LocalLifeOsColors provides semanticColors,
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = LifeOsShapes,
            content = content,
        )
    }
}
