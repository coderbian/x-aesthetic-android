package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Grid3x3
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.camera.CameraFunctionTrayEvent
import com.xaesthetic.app.presentation.camera.CompositionGuide
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraCompositionPicker(
    selected: CompositionGuide,
    onEvent: (CameraFunctionTrayEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors

    CameraModalScrim(onDismiss = { onEvent(CameraFunctionTrayEvent.CompositionPickerClosed) }) {
        Surface(
            modifier = modifier.fillMaxWidth(0.92f),
            shape = XAestheticShapes.card,
            color = colors.surface,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(XAestheticSpacing.spaceMd),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Composition Guide",
                        style = XAestheticTextStyle.sectionTitle,
                        color = colors.textPrimary,
                    )
                    IconButton(onClick = { onEvent(CameraFunctionTrayEvent.CompositionPickerClosed) }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close composition picker",
                            tint = colors.textSecondary,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)) {
                    CompositionGuide.entries.forEach { guide ->
                        CompositionOptionRow(
                            guide = guide,
                            isSelected = guide == selected,
                            onClick = { onEvent(CameraFunctionTrayEvent.CompositionSelected(guide)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompositionOptionRow(
    guide: CompositionGuide,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = cameraColors
    val borderColor = if (isSelected) colors.active.copy(alpha = 0.5f) else colors.divider
    val backgroundColor = if (isSelected) colors.active.copy(alpha = 0.08f) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(XAestheticSpacing.spaceMd),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(
                    1.dp,
                    if (isSelected) colors.active.copy(alpha = 0.4f) else colors.divider,
                    RoundedCornerShape(8.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Grid3x3,
                contentDescription = null,
                tint = if (isSelected) colors.active else colors.textSecondary,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = XAestheticSpacing.spaceMd),
        ) {
            Text(
                text = guide.title,
                style = XAestheticTextStyle.bodyStrong,
                color = colors.textPrimary,
            )
            Text(
                text = guide.subtitle,
                style = XAestheticTextStyle.caption,
                color = colors.textSecondary,
            )
        }
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(colors.active),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = colors.background,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}
