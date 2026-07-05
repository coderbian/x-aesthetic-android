package com.xaesthetic.app.presentation.design

import androidx.compose.ui.graphics.Color

/**
 * Camera Native Dark UI tokens — always dark, independent of app Light/Dark Mode.
 * See docs/DESIGN.md §5.1.
 */
data class CameraColors(
    val background: Color,
    val surface: Color,
    val surfaceTranslucent: Color,
    val surfaceSoft: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textDisabled: Color,
    val active: Color,
    val primary: Color,
    val info: Color,
    val warning: Color,
    val danger: Color,
    val success: Color,
    val divider: Color,
)

val CameraDarkPalette = CameraColors(
    background = Color(0xFF05070A),
    surface = Color(0xFF101418),
    surfaceTranslucent = Color(0xD6101418),
    surfaceSoft = Color(0x14FFFFFF),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xADFFFFFF),
    textDisabled = Color(0x61FFFFFF),
    active = Color(0xFFFFD54A),
    primary = Color(0xFF4DA3FF),
    info = Color(0xFF72C7FF),
    warning = Color(0xFFFFB74D),
    danger = Color(0xFFFF6B6B),
    success = Color(0xFF6EE7B7),
    divider = Color(0x1FFFFFFF),
)

/**
 * Ocean Minimalism extended tokens for non-camera screens.
 * See docs/DESIGN.md §5.2 (light) and §5.3 (dark).
 */
data class OceanColors(
    val background: Color,
    val surface: Color,
    val surfaceSoft: Color,
    val surfaceElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val primary: Color,
    val primarySoft: Color,
    val primaryMuted: Color,
    val secondary: Color,
    val aqua: Color,
    val warning: Color,
    val danger: Color,
    val success: Color,
    val border: Color,
    val divider: Color,
)

val OceanLightPalette = OceanColors(
    background = Color(0xFFF4F9FD),
    surface = Color(0xFFFFFFFF),
    surfaceSoft = Color(0xFFEAF4FC),
    surfaceElevated = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF102033),
    textSecondary = Color(0xFF52687D),
    textMuted = Color(0xFF8295A8),
    primary = Color(0xFF1E6FE8),
    primarySoft = Color(0xFFDDEBFF),
    primaryMuted = Color(0xFF8CBDF7),
    secondary = Color(0xFF0E9CCF),
    aqua = Color(0xFF2BBFD9),
    warning = Color(0xFFB87920),
    danger = Color(0xFFC94A4A),
    success = Color(0xFF2D9B72),
    border = Color(0xFFD8E6F2),
    divider = Color(0xFFE5EEF6),
)

val OceanDarkPalette = OceanColors(
    background = Color(0xFF08111D),
    surface = Color(0xFF101C2A),
    surfaceSoft = Color(0xFF16263A),
    surfaceElevated = Color(0xFF1B3047),
    textPrimary = Color(0xFFF2F8FF),
    textSecondary = Color(0xFFB8CBE0),
    textMuted = Color(0xFF7F95AA),
    primary = Color(0xFF72B7FF),
    primarySoft = Color(0xFF123A5F),
    primaryMuted = Color(0xFF3F7FB8),
    secondary = Color(0xFF45D0F0),
    aqua = Color(0xFF5BE0E6),
    warning = Color(0xFFE2A94F),
    danger = Color(0xFFFF7777),
    success = Color(0xFF6EE7B7),
    border = Color(0xFF24384D),
    divider = Color(0xFF1F3042),
)
