package com.xaesthetic.app.presentation.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Corner radius tokens. See docs/DESIGN.md §7.
 */
object XAestheticShapes {
    val smallButton = RoundedCornerShape(12.dp)
    val card = RoundedCornerShape(22.dp)
    val bottomSheetTop = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val chip = RoundedCornerShape(999.dp)
    val thumbnail = RoundedCornerShape(18.dp)
    val iconButton = RoundedCornerShape(999.dp)
}

val XAestheticMaterialShapes = Shapes(
    extraSmall = XAestheticShapes.smallButton,
    small = XAestheticShapes.smallButton,
    medium = XAestheticShapes.card,
    large = XAestheticShapes.card,
    extraLarge = XAestheticShapes.bottomSheetTop,
)
