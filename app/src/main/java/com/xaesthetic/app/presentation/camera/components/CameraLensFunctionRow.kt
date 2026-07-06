package com.xaesthetic.app.presentation.camera.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.presentation.camera.AspectRatio
import com.xaesthetic.app.presentation.camera.CameraUiEvent
import com.xaesthetic.app.presentation.camera.LensZoom
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.cameraColors

private const val TrayAnimationMs = 220

/**
 * Shared lens + function tray row (Samsung-style).
 * Collapsed: centered lens pill + 2×2 function button on the right.
 * Expanded: function tray pill overlays the row, expanding right → left; lens hidden.
 */
@Composable
fun CameraLensFunctionRow(
    selected: LensZoom,
    aspectRatio: AspectRatio,
    isFunctionTrayExpanded: Boolean,
    onEvent: (CameraUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .padding(horizontal = XAestheticSpacing.spaceMd),
    ) {
        AnimatedVisibility(
            visible = !isFunctionTrayExpanded,
            enter = fadeIn(animationSpec = tween(TrayAnimationMs)),
            exit = fadeOut(animationSpec = tween(TrayAnimationMs)),
            modifier = Modifier.align(Alignment.Center),
        ) {
            LensZoomPill(
                selected = selected,
                onZoomSelected = { onEvent(CameraUiEvent.LensZoomSelected(it)) },
            )
        }

        AnimatedVisibility(
            visible = isFunctionTrayExpanded,
            enter = expandHorizontally(
                animationSpec = tween(TrayAnimationMs),
                expandFrom = Alignment.End,
            ) + fadeIn(animationSpec = tween(TrayAnimationMs)),
            exit = shrinkHorizontally(
                animationSpec = tween(TrayAnimationMs),
                shrinkTowards = Alignment.End,
            ) + fadeOut(animationSpec = tween(TrayAnimationMs)),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxWidth(),
        ) {
            CameraExpandedFunctionTray(
                aspectRatio = aspectRatio,
                onEvent = onEvent,
            )
        }

        AnimatedVisibility(
            visible = !isFunctionTrayExpanded,
            enter = fadeIn(animationSpec = tween(TrayAnimationMs)),
            exit = fadeOut(animationSpec = tween(TrayAnimationMs)),
            modifier = Modifier.align(Alignment.CenterEnd),
        ) {
            CameraFunctionTrayToggleButton(
                onClick = { onEvent(CameraUiEvent.FunctionTrayToggled) },
            )
        }
    }
}

@Composable
private fun LensZoomPill(
    selected: LensZoom,
    onZoomSelected: (LensZoom) -> Unit,
) {
    val colors = cameraColors

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(colors.surfaceSoft)
            .padding(horizontal = 3.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LensZoom.entries.forEach { zoom ->
            val isSelected = zoom == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isSelected) colors.active else colors.surface.copy(alpha = 0f))
                    .clickable { onZoomSelected(zoom) }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = zoom.label,
                    color = if (isSelected) colors.background else colors.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun CameraExpandedFunctionTray(
    aspectRatio: AspectRatio,
    onEvent: (CameraUiEvent) -> Unit,
) {
    val colors = cameraColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(999.dp))
            .background(colors.surfaceSoft)
            .padding(start = XAestheticSpacing.spaceSm, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TrayIconButton(Icons.Default.Settings, "Settings") {
                onEvent(CameraUiEvent.TraySettingsClicked)
            }
            TrayIconButton(Icons.Default.FlashOn, "Flash") {
                onEvent(CameraUiEvent.TrayFlashClicked)
            }
            TrayIconButton(Icons.Default.Timer, "Timer") {
                onEvent(CameraUiEvent.TrayTimerClicked)
            }
            TrayRatioButton(aspectRatio.label) {
                onEvent(CameraUiEvent.TrayRatioClicked)
            }
            TrayIconButton(Icons.Default.GridOn, "Grid") {
                onEvent(CameraUiEvent.TrayGridClicked)
            }
            TrayIconButton(Icons.Default.AutoAwesome, "AI Guide") {
                onEvent(CameraUiEvent.TrayAiGuideClicked)
            }
        }

        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(colors.surface.copy(alpha = 0.55f))
                .clickable { onEvent(CameraUiEvent.FunctionTrayClosed) },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = colors.textPrimary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun TrayIconButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val colors = cameraColors

    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = colors.textPrimary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun TrayRatioButton(
    label: String,
    onClick: () -> Unit,
) {
    val colors = cameraColors

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = colors.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun CameraFunctionTrayToggleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors

    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(colors.surfaceSoft)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        FunctionGridIcon(
            tint = colors.textPrimary,
            modifier = Modifier.size(18.dp),
            contentDescription = "Functions",
        )
    }
}

@Composable
private fun FunctionGridIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    contentDescription: String,
) {
    val blockShape = RoundedCornerShape(1.5.dp)
    val blockSize = 6.dp
    val gap = 3.dp

    Column(
        modifier = modifier.semantics { this.contentDescription = contentDescription },
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            Box(Modifier.size(blockSize).background(tint, blockShape))
            Box(Modifier.size(blockSize).background(tint, blockShape))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            Box(Modifier.size(blockSize).background(tint, blockShape))
            Box(Modifier.size(blockSize).background(tint, blockShape))
        }
    }
}
