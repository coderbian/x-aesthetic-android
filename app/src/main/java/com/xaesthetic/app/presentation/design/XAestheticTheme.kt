package com.xaesthetic.app.presentation.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * Ocean Minimalism theme for non-camera screens.
 * Follows system Light/Dark Mode. Dynamic Material You color is disabled
 * to preserve the Ocean brand palette from docs/DESIGN.md.
 */
@Composable
fun XAestheticTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val oceanPalette = if (darkTheme) OceanDarkPalette else OceanLightPalette
    val colorScheme = if (darkTheme) {
        oceanDarkColorScheme(oceanPalette)
    } else {
        oceanLightColorScheme(oceanPalette)
    }

    CompositionLocalProvider(LocalXDesignSurface provides XDesignSurface.Ocean) {
        ProvideOceanColors(colors = oceanPalette) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = XAestheticTypography,
                shapes = XAestheticMaterialShapes,
                content = content,
            )
        }
    }
}
