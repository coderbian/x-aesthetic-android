package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.domain.CameraCapabilities
import com.xaesthetic.app.domain.ProCameraSettings
import com.xaesthetic.app.domain.ProFocusMode
import com.xaesthetic.app.domain.WhiteBalanceMode
import com.xaesthetic.app.presentation.camera.CameraUiEvent
import com.xaesthetic.app.presentation.camera.CameraUiState
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraProControlPanel(
    state: CameraUiState,
    onEvent: (CameraUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors
    val capabilities = state.cameraCapabilities
    val settings = state.proCameraSettings

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = XAestheticSpacing.spaceMd)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface.copy(alpha = 0.58f))
            .padding(XAestheticSpacing.spaceSm),
        verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceXs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "PRO CONTROLS",
                color = colors.active,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = if (capabilities.anyProControlSupported) "Capability-aware" else "Limited support",
                color = colors.textSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        state.cameraHint?.let { hint ->
            Text(
                text = hint,
                color = colors.warning,
                fontSize = 11.sp,
            )
        }

        IsoControl(
            settings = settings,
            capabilities = capabilities,
            onEvent = onEvent,
        )
        ShutterControl(
            settings = settings,
            capabilities = capabilities,
            onEvent = onEvent,
        )
        WhiteBalanceControl(
            settings = settings,
            capabilities = capabilities,
            onEvent = onEvent,
        )
        ExposureCompensationControl(
            settings = settings,
            capabilities = capabilities,
            onEvent = onEvent,
        )
        FocusControl(
            settings = settings,
            capabilities = capabilities,
            onEvent = onEvent,
        )
    }
}

@Composable
private fun IsoControl(
    settings: ProCameraSettings,
    capabilities: CameraCapabilities,
    onEvent: (CameraUiEvent) -> Unit,
) {
    val range = capabilities.isoRange
    val enabled = capabilities.manualExposureSupported && range != null && range.min < range.max
    ProSliderRow(
        label = "ISO",
        valueLabel = settings.iso?.toString() ?: "Auto",
        enabled = enabled,
        value = settings.iso?.toFloat() ?: range?.min?.toFloat() ?: 0f,
        valueRange = (range?.min?.toFloat() ?: 0f)..(range?.max?.toFloat() ?: 1f),
        onValueChange = { onEvent(CameraUiEvent.ProIsoSelected(it.toInt())) },
        unsupportedText = "ISO not supported",
    )
}

@Composable
private fun ShutterControl(
    settings: ProCameraSettings,
    capabilities: CameraCapabilities,
    onEvent: (CameraUiEvent) -> Unit,
) {
    val range = capabilities.exposureTimeRangeNs
    val enabled = capabilities.manualExposureSupported && range != null && range.min < range.max
    val progress = if (range != null && settings.exposureTimeNs != null && range.max > range.min) {
        (settings.exposureTimeNs - range.min).toFloat() / (range.max - range.min).toFloat()
    } else {
        0f
    }.coerceIn(0f, 1f)
    ProSliderRow(
        label = "Shutter",
        valueLabel = settings.exposureTimeNs?.formatShutterSpeed() ?: "Auto",
        enabled = enabled,
        value = progress,
        valueRange = 0f..1f,
        onValueChange = { value ->
            range?.let {
                val exposure = it.min + ((it.max - it.min) * value).toLong()
                onEvent(CameraUiEvent.ProExposureTimeSelected(exposure))
            }
        },
        unsupportedText = "Shutter not supported",
    )
}

@Composable
private fun WhiteBalanceControl(
    settings: ProCameraSettings,
    capabilities: CameraCapabilities,
    onEvent: (CameraUiEvent) -> Unit,
) {
    val modes = WhiteBalanceMode.entries.filter { it in capabilities.whiteBalanceModes }
        .ifEmpty { listOf(WhiteBalanceMode.Auto) }
    ProChipRow(label = "WB") {
        modes.forEach { mode ->
            ProOptionChip(
                label = mode.label,
                selected = settings.whiteBalanceMode == mode,
                enabled = mode in capabilities.whiteBalanceModes,
                onClick = { onEvent(CameraUiEvent.ProWhiteBalanceSelected(mode)) },
            )
        }
    }
}

@Composable
private fun ExposureCompensationControl(
    settings: ProCameraSettings,
    capabilities: CameraCapabilities,
    onEvent: (CameraUiEvent) -> Unit,
) {
    val range = capabilities.exposureCompensationRange
    val enabled = range != null && range.min < range.max
    ProSliderRow(
        label = "EV",
        valueLabel = "%+.1f".format(settings.exposureCompensation),
        enabled = enabled,
        value = settings.exposureCompensation,
        valueRange = (range?.min ?: -1f)..(range?.max ?: 1f),
        onValueChange = { onEvent(CameraUiEvent.ProExposureCompensationChanged(it)) },
        unsupportedText = "EV not supported",
    )
}

@Composable
private fun FocusControl(
    settings: ProCameraSettings,
    capabilities: CameraCapabilities,
    onEvent: (CameraUiEvent) -> Unit,
) {
    ProChipRow(label = "Focus") {
        ProFocusMode.entries.forEach { mode ->
            val enabled = when (mode) {
                ProFocusMode.Auto -> true
                ProFocusMode.TapToFocus -> capabilities.tapToFocusSupported
                ProFocusMode.Manual -> capabilities.manualFocusSupported
            }
            ProOptionChip(
                label = mode.label,
                selected = settings.focusMode == mode,
                enabled = enabled,
                onClick = { onEvent(CameraUiEvent.ProFocusModeSelected(mode)) },
            )
        }
    }

    val focusRange = capabilities.focusDistanceRange
    if (settings.focusMode == ProFocusMode.Manual) {
        ProSliderRow(
            label = "Distance",
            valueLabel = settings.focusDistance?.let { "%.1f".format(it) } ?: "Auto",
            enabled = capabilities.manualFocusSupported && focusRange != null,
            value = settings.focusDistance ?: focusRange?.min ?: 0f,
            valueRange = (focusRange?.min ?: 0f)..(focusRange?.max ?: 1f),
            onValueChange = { onEvent(CameraUiEvent.ProFocusDistanceChanged(it)) },
            unsupportedText = "Manual focus not supported",
        )
    }
}

@Composable
private fun ProSliderRow(
    label: String,
    valueLabel: String,
    enabled: Boolean,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    unsupportedText: String,
) {
    val colors = cameraColors
    val safeRange = if (valueRange.start < valueRange.endInclusive) {
        valueRange
    } else {
        0f..1f
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                color = if (enabled) colors.textPrimary else colors.textDisabled,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = if (enabled) valueLabel else unsupportedText,
                color = if (enabled) colors.active else colors.textDisabled,
                fontSize = 11.sp,
            )
        }
        Slider(
            value = value.coerceIn(safeRange.start, safeRange.endInclusive),
            onValueChange = onValueChange,
            enabled = enabled,
            valueRange = safeRange,
        )
    }
}

@Composable
private fun ProChipRow(
    label: String,
    content: @Composable () -> Unit,
) {
    val colors = cameraColors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm),
    ) {
        Text(
            text = label,
            color = colors.textPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.22f),
        )
        Row(
            modifier = Modifier
                .weight(0.78f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceXs),
        ) {
            content()
        }
    }
}

@Composable
private fun ProOptionChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = cameraColors
    val background = when {
        selected && enabled -> colors.active
        selected -> colors.textDisabled.copy(alpha = 0.22f)
        else -> Color.Transparent
    }
    val textColor = when {
        selected && enabled -> colors.background
        enabled -> colors.textPrimary
        else -> colors.textDisabled
    }

    Text(
        text = label,
        color = textColor,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(background)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

private fun Long.formatShutterSpeed(): String {
    val seconds = this / 1_000_000_000.0
    return if (seconds >= 1.0) {
        "%.1fs".format(seconds)
    } else {
        "1/${(1.0 / seconds).toInt()}"
    }
}
