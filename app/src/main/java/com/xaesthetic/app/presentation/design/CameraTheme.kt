package com.xaesthetic.app.presentation.design

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalCameraColors = staticCompositionLocalOf { CameraDarkPalette }

/** Access Camera extended tokens from any composable inside [CameraDarkTheme]. */
val cameraColors: CameraColors
    @Composable
    get() = LocalCameraColors.current

fun cameraDarkColorScheme(colors: CameraColors = CameraDarkPalette): ColorScheme =
    darkColorScheme(
        primary = colors.primary,
        onPrimary = Color.White,
        primaryContainer = colors.surface,
        onPrimaryContainer = colors.textPrimary,
        secondary = colors.info,
        onSecondary = Color.White,
        secondaryContainer = colors.surfaceSoft,
        onSecondaryContainer = colors.textPrimary,
        tertiary = colors.active,
        onTertiary = Color(0xFF05070A),
        background = colors.background,
        onBackground = colors.textPrimary,
        surface = colors.surface,
        onSurface = colors.textPrimary,
        surfaceVariant = colors.surfaceSoft,
        onSurfaceVariant = colors.textSecondary,
        outline = colors.divider,
        outlineVariant = colors.divider,
        error = colors.danger,
        onError = Color.White,
        errorContainer = colors.danger.copy(alpha = 0.18f),
        onErrorContainer = colors.danger,
    )

@Composable
fun ProvideCameraColors(
    colors: CameraColors = CameraDarkPalette,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalCameraColors provides colors, content = content)
}

@Composable
fun CameraDarkTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalXDesignSurface provides XDesignSurface.Camera) {
        ProvideCameraColors {
            androidx.compose.material3.MaterialTheme(
                colorScheme = cameraDarkColorScheme(),
                typography = XAestheticTypography,
                shapes = XAestheticMaterialShapes,
                content = content,
            )
        }
    }
}
