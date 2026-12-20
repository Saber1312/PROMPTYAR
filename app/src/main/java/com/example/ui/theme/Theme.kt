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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class PromptYarSemanticColors(
    val mint: Color,
    val onMint: Color,
    val mintContainer: Color,
    val aiBlue: Color,
    val onAiBlue: Color,
    val aiBlueContainer: Color,
    val amber: Color,
    val onAmber: Color,
    val amberContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val border: Color,
    val surfaceSubtle: Color,
    val textSecondary: Color
)

private val LightSemanticColors = PromptYarSemanticColors(
    mint = BrandMint,
    onMint = Color.White,
    mintContainer = BrandMintContainerLight,
    aiBlue = BrandAiBlue,
    onAiBlue = Color.White,
    aiBlueContainer = BrandAiBlueContainerLight,
    amber = BrandAmber,
    onAmber = BrandMidnight,
    amberContainer = BrandAmberContainerLight,
    danger = BrandDanger,
    dangerContainer = BrandDangerContainerLight,
    border = LightBorder,
    surfaceSubtle = LightSurfaceSubtle,
    textSecondary = LightTextSecondary
)

private val DarkSemanticColors = PromptYarSemanticColors(
    mint = BrandMintDark,
    onMint = BrandMidnightDeep,
    mintContainer = BrandMintContainerDark,
    aiBlue = BrandAiBlueDark,
    onAiBlue = BrandMidnightDeep,
    aiBlueContainer = BrandAiBlueContainerDark,
    amber = BrandAmberDark,
    onAmber = BrandMidnightDeep,
    amberContainer = BrandAmberContainerDark,
    danger = BrandDangerDark,
    dangerContainer = BrandDangerContainerDark,
    border = DarkBorder,
    surfaceSubtle = DarkSurfaceSubtle,
    textSecondary = DarkTextSecondary
)

val LocalPromptYarColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = BrandPurple,
    onPrimary = Color.White,
    primaryContainer = BrandPurpleContainerLight,
    onPrimaryContainer = BrandPurpleDark,
    secondary = BrandAiBlue,
    onSecondary = Color.White,
    secondaryContainer = BrandAiBlueContainerLight,
    onSecondaryContainer = BrandAiBlue,
    tertiary = BrandMint,
    onTertiary = Color.White,
    tertiaryContainer = BrandMintContainerLight,
    onTertiaryContainer = Color(0xFF0E6B59),
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceSubtle,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightBorder,
    error = BrandDanger,
    onError = Color.White,
    errorContainer = BrandDangerContainerLight,
    onErrorContainer = BrandDanger
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandPurpleLight,
    onPrimary = BrandMidnightDeep,
    primaryContainer = BrandPurpleContainerDark,
    onPrimaryContainer = Color(0xFFE1DAFF),
    secondary = BrandAiBlueDark,
    onSecondary = BrandMidnightDeep,
    secondaryContainer = BrandAiBlueContainerDark,
    onSecondaryContainer = Color(0xFFD5E3FF),
    tertiary = BrandMintDark,
    onTertiary = BrandMidnightDeep,
    tertiaryContainer = BrandMintContainerDark,
    onTertiaryContainer = Color(0xFFB5F4E6),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceSubtle,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = BrandDangerDark,
    onError = BrandMidnightDeep,
    errorContainer = BrandDangerContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

private val PromptYarShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

object PromptYarTheme {
    val colors: PromptYarSemanticColors
        @Composable get() = LocalPromptYarColors.current
}

@Composable
fun PromptYarTheme(
    darkTheme: Boolean = false,
    isPersian: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors
    val layoutDirection = if (isPersian) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalPromptYarColors provides semanticColors,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = promptYarTypography(isPersian),
            shapes = PromptYarShapes,
            content = content
        )
    }
}
