package com.xaesthetic.app.presentation.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class XDesignSurface {
    Ocean,
    Camera,
}

val LocalXDesignSurface = staticCompositionLocalOf { XDesignSurface.Ocean }

/** Unified semantic colors for shared UI primitives in Ocean or Camera themes. */
data class XSurfaceColors(
    val background: Color,
    val surface: Color,
    val surfaceSoft: Color,
    val surfaceElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val primary: Color,
    val primarySoft: Color,
    val border: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val aqua: Color,
)

fun OceanColors.toSurfaceColors(): XSurfaceColors = XSurfaceColors(
    background = background,
    surface = surface,
    surfaceSoft = surfaceSoft,
    surfaceElevated = surfaceElevated,
    textPrimary = textPrimary,
    textSecondary = textSecondary,
    textMuted = textMuted,
    primary = primary,
    primarySoft = primarySoft,
    border = border,
    success = success,
    warning = warning,
    danger = danger,
    aqua = aqua,
)

fun CameraColors.toSurfaceColors(): XSurfaceColors = XSurfaceColors(
    background = background,
    surface = surface,
    surfaceSoft = surfaceSoft,
    surfaceElevated = surface,
    textPrimary = textPrimary,
    textSecondary = textSecondary,
    textMuted = textDisabled,
    primary = primary,
    primarySoft = surfaceSoft,
    border = divider,
    success = success,
    warning = warning,
    danger = danger,
    aqua = info,
)

val xSurfaceColors: XSurfaceColors
    @Composable
    get() = when (LocalXDesignSurface.current) {
        XDesignSurface.Ocean -> oceanColors.toSurfaceColors()
        XDesignSurface.Camera -> cameraColors.toSurfaceColors()
    }
