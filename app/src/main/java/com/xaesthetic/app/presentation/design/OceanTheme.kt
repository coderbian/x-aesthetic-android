package com.xaesthetic.app.presentation.design

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalOceanColors = staticCompositionLocalOf { OceanLightPalette }

/** Access Ocean extended tokens from any composable inside [XAestheticTheme]. */
val oceanColors: OceanColors
    @Composable
    get() = LocalOceanColors.current

fun oceanLightColorScheme(colors: OceanColors = OceanLightPalette): ColorScheme =
    lightColorScheme(
        primary = colors.primary,
        onPrimary = Color.White,
        primaryContainer = colors.primarySoft,
        onPrimaryContainer = colors.textPrimary,
        secondary = colors.secondary,
        onSecondary = Color.White,
        secondaryContainer = colors.surfaceSoft,
        onSecondaryContainer = colors.textPrimary,
        tertiary = colors.aqua,
        onTertiary = Color.White,
        background = colors.background,
        onBackground = colors.textPrimary,
        surface = colors.surface,
        onSurface = colors.textPrimary,
        surfaceVariant = colors.surfaceSoft,
        onSurfaceVariant = colors.textSecondary,
        outline = colors.border,
        outlineVariant = colors.divider,
        error = colors.danger,
        onError = Color.White,
        errorContainer = colors.danger.copy(alpha = 0.12f),
        onErrorContainer = colors.danger,
    )

fun oceanDarkColorScheme(colors: OceanColors = OceanDarkPalette): ColorScheme =
    darkColorScheme(
        primary = colors.primary,
        onPrimary = Color(0xFF08111D),
        primaryContainer = colors.primarySoft,
        onPrimaryContainer = colors.textPrimary,
        secondary = colors.secondary,
        onSecondary = Color(0xFF08111D),
        secondaryContainer = colors.surfaceSoft,
        onSecondaryContainer = colors.textPrimary,
        tertiary = colors.aqua,
        onTertiary = Color(0xFF08111D),
        background = colors.background,
        onBackground = colors.textPrimary,
        surface = colors.surface,
        onSurface = colors.textPrimary,
        surfaceVariant = colors.surfaceSoft,
        onSurfaceVariant = colors.textSecondary,
        outline = colors.border,
        outlineVariant = colors.divider,
        error = colors.danger,
        onError = Color(0xFF08111D),
        errorContainer = colors.danger.copy(alpha = 0.18f),
        onErrorContainer = colors.danger,
    )

@Composable
fun ProvideOceanColors(
    colors: OceanColors,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalOceanColors provides colors, content = content)
}
