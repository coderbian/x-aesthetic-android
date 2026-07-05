package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.presentation.camera.AspectRatio
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraSegmentedControl(
    options: List<AspectRatio>,
    selected: AspectRatio,
    onSelected: (AspectRatio) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceSoft)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) colors.active else colors.surface.copy(alpha = 0f))
                    .clickable { onSelected(option) }
                    .padding(vertical = XAestheticSpacing.spaceSm),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option.label,
                    color = if (isSelected) colors.background else colors.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }
    }
}
