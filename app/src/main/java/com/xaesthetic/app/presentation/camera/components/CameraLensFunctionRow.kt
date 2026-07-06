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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.presentation.camera.AspectRatio
import com.xaesthetic.app.presentation.camera.CameraOverlay
import com.xaesthetic.app.presentation.camera.CameraUiEvent
import com.xaesthetic.app.presentation.camera.CameraUiState
import com.xaesthetic.app.presentation.camera.CompositionGuide
import com.xaesthetic.app.presentation.camera.FlashMode
import com.xaesthetic.app.presentation.camera.LensZoom
import com.xaesthetic.app.presentation.camera.TimerMode
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.cameraColors

private const val TrayAnimationMs = 220

@Composable
fun CameraLensFunctionRow(
    state: CameraUiState,
    onEvent: (CameraUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .padding(horizontal = XAestheticSpacing.spaceMd),
    ) {
        when (state.activeOverlay) {
            CameraOverlay.RatioPicker -> {
                InlineOptionBar(modifier = Modifier.align(Alignment.Center)) {
                    AspectRatio.entries.forEach { ratio ->
                        TrayTextChip(
                            label = ratio.label,
                            selected = ratio == state.aspectRatio,
                            onClick = { onEvent(CameraUiEvent.AspectRatioSelected(ratio)) },
                        )
                    }
                }
            }
            CameraOverlay.TimerPicker -> {
                InlineOptionBar(modifier = Modifier.align(Alignment.Center)) {
                    TimerMode.entries.forEach { timer ->
                        TrayTextChip(
                            label = timer.label,
                            selected = timer == state.timerMode,
                            onClick = { onEvent(CameraUiEvent.TimerModeSelected(timer)) },
                        )
                    }
                }
            }
            else -> {
                if (state.timerMode != TimerMode.Off && !state.isFunctionTrayExpanded) {
                    TimerBadge(
                        label = state.timerMode.label + "s",
                        modifier = Modifier.align(Alignment.CenterStart),
                    )
                }

                AnimatedVisibility(
                    visible = !state.isFunctionTrayExpanded,
                    enter = fadeIn(animationSpec = tween(TrayAnimationMs)),
                    exit = fadeOut(animationSpec = tween(TrayAnimationMs)),
                    modifier = Modifier.align(Alignment.Center),
                ) {
                    LensZoomPill(
                        selected = state.selectedZoom,
                        availableOptions = state.availableZoomOptions,
                        onZoomSelected = { onEvent(CameraUiEvent.LensZoomSelected(it)) },
                    )
                }

                AnimatedVisibility(
                    visible = state.isFunctionTrayExpanded,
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
                        state = state,
                        onEvent = onEvent,
                    )
                }

                AnimatedVisibility(
                    visible = !state.isFunctionTrayExpanded,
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
    }
}

@Composable
private fun InlineOptionBar(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    TrayPillRow(modifier = modifier.fillMaxWidth(), content = content)
}

@Composable
private fun LensZoomPill(
    selected: LensZoom,
    availableOptions: List<LensZoom>,
    onZoomSelected: (LensZoom) -> Unit,
) {
    TrayPillRow(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        availableOptions.forEach { zoom ->
            TrayTextChip(
                label = zoom.label,
                selected = zoom == selected,
                onClick = { onZoomSelected(zoom) },
            )
        }
    }
}

@Composable
private fun CameraExpandedFunctionTray(
    state: CameraUiState,
    onEvent: (CameraUiEvent) -> Unit,
) {
    ExpandedTrayPill {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TrayIconButton(
                icon = Icons.Default.Settings,
                label = "Settings",
                onClick = { onEvent(CameraUiEvent.TraySettingsClicked) },
            )
            TrayFlashButton(
                flashMode = state.flashMode,
                enabled = state.cameraCapabilities.flashSupported,
                onClick = { onEvent(CameraUiEvent.TrayFlashClicked) },
            )
            TrayIconButton(
                icon = Icons.Default.Timer,
                label = "Timer",
                onClick = { onEvent(CameraUiEvent.TrayTimerClicked) },
            )
            TrayRatioButton(
                label = state.aspectRatio.label,
                onClick = { onEvent(CameraUiEvent.TrayRatioClicked) },
            )
            TrayGridButton(
                guide = state.compositionGuide,
                active = state.gridActive,
                onClick = { onEvent(CameraUiEvent.TrayGridClicked) },
            )
            TrayAiButton(
                enabled = state.aiCoachEnabled,
                onClick = { onEvent(CameraUiEvent.TrayAiGuideClicked) },
            )
        }

        TrayCloseButton(onClick = { onEvent(CameraUiEvent.FunctionTrayClosed) })
    }
}

@Composable
private fun TrayFlashButton(
    flashMode: FlashMode,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = cameraColors
    val active = enabled && flashMode.showsActiveHighlight()

    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (active) colors.active.copy(alpha = 0.18f) else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        FlashModeIcon(
            flashMode = flashMode,
            iconSize = 20.dp,
            enabled = enabled,
        )
    }
}

@Composable
private fun TrayGridButton(
    guide: CompositionGuide?,
    active: Boolean,
    onClick: () -> Unit,
) {
    val colors = cameraColors
    val tint = if (active) colors.active else colors.textPrimary

    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (active) colors.active.copy(alpha = 0.18f) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        CompositionGuideIcon(
            guide = if (active) guide else null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun TrayAiButton(
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = cameraColors
    TrayIconButton(
        icon = Icons.Default.AutoAwesome,
        label = "AI Guide",
        onClick = onClick,
        active = enabled,
        activeTint = colors.primary,
    )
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
private fun TimerBadge(
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors
    Box(
        modifier = modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(colors.active),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.removeSuffix("s"),
            color = colors.background,
            fontSize = 11.sp,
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
