package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.domain.ProFocusMode
import com.xaesthetic.app.presentation.camera.CameraUiEvent
import com.xaesthetic.app.presentation.camera.CameraUiState
import com.xaesthetic.app.presentation.camera.ProControlType
import com.xaesthetic.app.presentation.camera.ProRulerTicks
import com.xaesthetic.app.presentation.camera.RulerTick
import com.xaesthetic.app.presentation.camera.formatShutterSpeed
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraProControlPanel(
    state: CameraUiState,
    onEvent: (CameraUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeControl = state.activeProControl

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm),
    ) {
        if (activeControl == null) {
            CompactProBar(
                state = state,
                onControlSelected = { onEvent(CameraUiEvent.ProControlSelected(it)) },
            )
        } else {
            ExpandedProBar(
                state = state,
                activeControl = activeControl,
                onControlSelected = { onEvent(CameraUiEvent.ProControlSelected(it)) },
            )
            ExpandedControlRuler(
                state = state,
                activeControl = activeControl,
                onEvent = onEvent,
            )
        }
    }
}

@Composable
private fun CompactProBar(
    state: CameraUiState,
    onControlSelected: (ProControlType) -> Unit,
) {
    val colors = cameraColors

    Row(
        modifier = Modifier
            .padding(horizontal = XAestheticSpacing.spaceMd)
            .clip(RoundedCornerShape(999.dp))
            .background(colors.surface.copy(alpha = 0.58f))
            .padding(horizontal = XAestheticSpacing.spaceMd, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceMd),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProControlType.entries.forEach { control ->
            ProControlText(
                control = control,
                state = state,
                selected = false,
                compact = true,
                onClick = { onControlSelected(control) },
            )
        }
    }
}

@Composable
private fun ExpandedProBar(
    state: CameraUiState,
    activeControl: ProControlType,
    onControlSelected: (ProControlType) -> Unit,
) {
    val colors = cameraColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface.copy(alpha = 0.45f))
            .height(72.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProControlType.entries.forEach { control ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
                    .background(
                        if (control == activeControl) {
                            colors.surfaceSoft.copy(alpha = 0.62f)
                        } else {
                            Color.Transparent
                        },
                    )
                    .clickable { onControlSelected(control) },
                contentAlignment = Alignment.Center,
            ) {
                ProControlText(
                    control = control,
                    state = state,
                    selected = control == activeControl,
                    compact = false,
                    onClick = { onControlSelected(control) },
                )
            }
        }
    }
}

@Composable
private fun ProControlText(
    control: ProControlType,
    state: CameraUiState,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
) {
    val colors = cameraColors
    val manual = state.isManual(control)
    val textColor = if (selected || manual) colors.active else colors.textPrimary
    val value = state.valueLabel(control)

    Column(
        modifier = Modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Text(
            text = if (compact) control.compactHeader() else control.expandedHeader(),
            color = textColor,
            fontSize = if (compact) 10.sp else 11.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            style = proControlLabelStyle(compact),
        )
        Text(
            text = value,
            color = textColor,
            fontSize = if (compact) 10.sp else 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            style = proControlValueStyle(compact),
        )
    }
}

private fun proControlLabelStyle(compact: Boolean): TextStyle {
    val size = if (compact) 10.sp else 11.sp
    return TextStyle(
        fontSize = size,
        lineHeight = size,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
    )
}

private fun proControlValueStyle(compact: Boolean): TextStyle {
    val size = if (compact) 10.sp else 12.sp
    return TextStyle(
        fontSize = size,
        lineHeight = size,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
    )
}

@Composable
private fun ExpandedControlRuler(
    state: CameraUiState,
    activeControl: ProControlType,
    onEvent: (CameraUiEvent) -> Unit,
) {
    when (activeControl) {
        ProControlType.Iso -> IsoRuler(state, onEvent)
        ProControlType.ShutterSpeed -> ShutterRuler(state, onEvent)
        ProControlType.ExposureValue -> EvRuler(state, onEvent)
        ProControlType.Focus -> FocusRuler(state, onEvent)
        ProControlType.WhiteBalance -> WhiteBalanceRuler(state, onEvent)
    }
}

@Composable
private fun IsoRuler(
    state: CameraUiState,
    onEvent: (CameraUiEvent) -> Unit,
) {
    val range = state.cameraCapabilities.isoRange ?: return
    val isoValues = remember(range) { ProRulerTicks.isoValues(range) }
    val ticks = remember(isoValues) { ProRulerTicks.isoTicks(isoValues) }
    val liveIso = state.liveCameraReadout.iso
    val manualIso = state.proCameraSettings.iso
    val autoSelected = manualIso == null
    val selectedIndex = remember(manualIso, liveIso, isoValues) {
        if (manualIso != null) {
            ProRulerTicks.nearestIndex(isoValues, manualIso)
        } else {
            liveIso?.let { ProRulerTicks.nearestIndex(isoValues, it) } ?: 0
        }
    }
    val followIndex = if (autoSelected) {
        liveIso?.let { ProRulerTicks.nearestIndex(isoValues, it) }
    } else {
        null
    }
    val displayIso = manualIso ?: liveIso ?: isoValues.firstOrNull() ?: range.min

    SamsungRuler(
        title = if (autoSelected) "ISO A $displayIso" else "ISO $displayIso",
        autoAvailable = true,
        autoSelected = autoSelected,
        enabled = state.cameraCapabilities.manualExposureSupported,
        ticks = ticks,
        selectedIndex = selectedIndex,
        followIndex = followIndex,
        onAutoClick = { onEvent(CameraUiEvent.ProIsoSelected(null)) },
        onSelectedIndexChange = { index ->
            onEvent(CameraUiEvent.ProIsoSelected(isoValues[index.coerceIn(0, isoValues.lastIndex)]))
        },
    )
}

@Composable
private fun ShutterRuler(
    state: CameraUiState,
    onEvent: (CameraUiEvent) -> Unit,
) {
    val range = state.cameraCapabilities.exposureTimeRangeNs ?: return
    val shutterValues = remember(range) { ProRulerTicks.shutterValuesNs(range) }
    val ticks = remember(shutterValues) { ProRulerTicks.shutterTicks(shutterValues) }
    val liveExposure = state.liveCameraReadout.exposureTimeNs
    val manualExposure = state.proCameraSettings.exposureTimeNs
    val autoSelected = manualExposure == null
    val selectedIndex = remember(manualExposure, liveExposure, shutterValues) {
        if (manualExposure != null) {
            ProRulerTicks.nearestIndex(shutterValues, manualExposure)
        } else {
            liveExposure?.let { ProRulerTicks.nearestIndex(shutterValues, it) } ?: 0
        }
    }
    val followIndex = if (autoSelected) {
        liveExposure?.let { ProRulerTicks.nearestIndex(shutterValues, it) }
    } else {
        null
    }
    val displayExposure = manualExposure ?: liveExposure ?: shutterValues.firstOrNull() ?: range.min

    SamsungRuler(
        title = if (autoSelected) {
            "SPEED A ${displayExposure.formatShutterSpeed()}"
        } else {
            displayExposure.formatShutterSpeed()
        },
        autoAvailable = true,
        autoSelected = autoSelected,
        enabled = state.cameraCapabilities.manualExposureSupported,
        ticks = ticks,
        selectedIndex = selectedIndex,
        followIndex = followIndex,
        onAutoClick = { onEvent(CameraUiEvent.ProExposureTimeSelected(null)) },
        onSelectedIndexChange = { index ->
            onEvent(
                CameraUiEvent.ProExposureTimeSelected(
                    shutterValues[index.coerceIn(0, shutterValues.lastIndex)],
                ),
            )
        },
    )
}

@Composable
private fun EvRuler(
    state: CameraUiState,
    onEvent: (CameraUiEvent) -> Unit,
) {
    val range = state.cameraCapabilities.exposureCompensationRange ?: return
    val step = state.cameraCapabilities.exposureCompensationStep ?: 0.5f
    val evValues = remember(range, step) { ProRulerTicks.evValues(range, step) }
    val ticks = remember(evValues) { ProRulerTicks.evTicks(evValues) }
    val compensation = state.proCameraSettings.exposureCompensation
    val selectedIndex = remember(compensation, evValues) {
        ProRulerTicks.nearestIndex(evValues, compensation)
    }

    SamsungRuler(
        title = "EV ${"%+.1f".format(compensation)}",
        autoAvailable = false,
        autoSelected = false,
        enabled = true,
        ticks = ticks,
        selectedIndex = selectedIndex,
        followIndex = null,
        onAutoClick = {},
        onSelectedIndexChange = { index ->
            onEvent(CameraUiEvent.ProExposureCompensationChanged(evValues[index.coerceIn(0, evValues.lastIndex)]))
        },
    )
}

@Composable
private fun WhiteBalanceRuler(
    state: CameraUiState,
    onEvent: (CameraUiEvent) -> Unit,
) {
    val range = state.cameraCapabilities.whiteBalanceTemperatureRange
    val kelvinValues = remember(range) { ProRulerTicks.kelvinValues(range) }
    val ticks = remember(kelvinValues) { ProRulerTicks.kelvinTicks(kelvinValues) }
    val liveKelvin = state.liveCameraReadout.whiteBalanceKelvin
    val manualKelvin = state.proCameraSettings.whiteBalanceTemperatureKelvin
    val autoSelected = manualKelvin == null
    val selectedIndex = remember(manualKelvin, liveKelvin, kelvinValues) {
        if (manualKelvin != null) {
            ProRulerTicks.nearestIndex(kelvinValues, manualKelvin)
        } else {
            liveKelvin?.let { ProRulerTicks.nearestIndex(kelvinValues, it) } ?: 0
        }
    }
    val followIndex = if (autoSelected) {
        liveKelvin?.let { ProRulerTicks.nearestIndex(kelvinValues, it) }
    } else {
        null
    }
    val displayKelvin = manualKelvin ?: liveKelvin ?: kelvinValues.firstOrNull() ?: range.min

    SamsungRuler(
        title = if (autoSelected) "WB A ${displayKelvin}K" else "WB ${displayKelvin}K",
        autoAvailable = true,
        autoSelected = autoSelected,
        enabled = state.cameraCapabilities.manualWhiteBalanceSupported,
        ticks = ticks,
        selectedIndex = selectedIndex,
        followIndex = followIndex,
        onAutoClick = { onEvent(CameraUiEvent.ProWhiteBalanceTemperatureSelected(null)) },
        onSelectedIndexChange = { index ->
            onEvent(
                CameraUiEvent.ProWhiteBalanceTemperatureSelected(
                    kelvinValues[index.coerceIn(0, kelvinValues.lastIndex)],
                ),
            )
        },
    )
}

@Composable
private fun FocusRuler(
    state: CameraUiState,
    onEvent: (CameraUiEvent) -> Unit,
) {
    val colors = cameraColors
    val focusRange = state.cameraCapabilities.focusDistanceRange

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.68f))
            .padding(vertical = XAestheticSpacing.spaceSm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceLg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FocusModeChip(
                label = "AF-C",
                selected = state.proCameraSettings.focusMode == ProFocusMode.Continuous,
                enabled = state.cameraCapabilities.continuousFocusSupported,
                onClick = { onEvent(CameraUiEvent.ProFocusModeSelected(ProFocusMode.Continuous)) },
            )
            FocusModeChip(
                label = "AF-M",
                selected = state.proCameraSettings.focusMode == ProFocusMode.Multi,
                enabled = state.cameraCapabilities.multiFocusSupported,
                onClick = { onEvent(CameraUiEvent.ProFocusModeSelected(ProFocusMode.Multi)) },
            )
            FocusModeChip(
                label = "M",
                selected = state.proCameraSettings.focusMode == ProFocusMode.Manual,
                enabled = state.cameraCapabilities.manualFocusSupported,
                onClick = { onEvent(CameraUiEvent.ProFocusModeSelected(ProFocusMode.Manual)) },
            )
        }

        if (state.proCameraSettings.focusMode == ProFocusMode.Manual) {
            val distanceRange = focusRange ?: return@Column
            val focusValues = remember(distanceRange) { ProRulerTicks.focusValues(distanceRange) }
            val ticks = remember(focusValues) { ProRulerTicks.focusTicks(focusValues) }
            val focusDistance = state.proCameraSettings.focusDistance ?: distanceRange.min
            val selectedIndex = remember(focusDistance, focusValues) {
                ProRulerTicks.nearestIndex(focusValues, focusDistance)
            }
            ScrollableRulerPicker(
                ticks = ticks,
                selectedIndex = selectedIndex,
                onSelectedIndexChange = { index ->
                    onEvent(
                        CameraUiEvent.ProFocusDistanceChanged(
                            focusValues[index.coerceIn(0, focusValues.lastIndex)],
                        ),
                    )
                },
                enabled = state.cameraCapabilities.manualFocusSupported,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = XAestheticSpacing.spaceMd),
            )
        } else {
            Text(
                text = "FOCUS ${state.proCameraSettings.focusMode.label}",
                color = if (state.proCameraSettings.focusMode == ProFocusMode.Continuous) {
                    colors.textPrimary
                } else {
                    colors.active
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun SamsungRuler(
    title: String,
    autoAvailable: Boolean,
    autoSelected: Boolean,
    enabled: Boolean,
    ticks: List<RulerTick>,
    selectedIndex: Int,
    followIndex: Int?,
    onAutoClick: () -> Unit,
    onSelectedIndexChange: (Int) -> Unit,
) {
    val colors = cameraColors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.68f))
            .padding(vertical = XAestheticSpacing.spaceSm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceXs),
    ) {
        Text(
            text = title,
            color = colors.active,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .padding(horizontal = XAestheticSpacing.spaceMd),
        ) {
            ScrollableRulerPicker(
                ticks = ticks,
                selectedIndex = selectedIndex,
                onSelectedIndexChange = onSelectedIndexChange,
                enabled = enabled,
                followIndex = followIndex,
                modifier = Modifier.fillMaxWidth(),
            )
            if (autoAvailable) {
                ProModeBadge(
                    autoSelected = autoSelected,
                    onAutoClick = onAutoClick,
                    modifier = Modifier.align(Alignment.CenterStart),
                )
            }
        }
    }
}

@Composable
private fun ProModeBadge(
    autoSelected: Boolean,
    onAutoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors
    val label = if (autoSelected) "Auto" else "Manual"

    Text(
        text = label,
        color = colors.background,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(colors.active)
            .clickable(onClick = onAutoClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
    )
}

@Composable
private fun FocusModeChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = cameraColors
    Text(
        text = label,
        color = when {
            selected -> colors.active
            enabled -> colors.textPrimary
            else -> colors.textDisabled
        },
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) colors.surfaceSoft.copy(alpha = 0.75f) else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    )
}

private fun CameraUiState.isManual(control: ProControlType): Boolean {
    return when (control) {
        ProControlType.Iso -> proCameraSettings.iso != null
        ProControlType.ShutterSpeed -> proCameraSettings.exposureTimeNs != null
        ProControlType.ExposureValue -> proCameraSettings.exposureCompensation != 0f
        ProControlType.Focus -> proCameraSettings.focusMode != ProFocusMode.Continuous
        ProControlType.WhiteBalance -> proCameraSettings.whiteBalanceTemperatureKelvin != null
    }
}

private fun CameraUiState.valueLabel(control: ProControlType): String {
    return when (control) {
        ProControlType.Iso -> proCameraSettings.iso?.let { "$it" }
            ?: liveCameraReadout.iso?.let { "A $it" }
            ?: "A ${cameraCapabilities.isoRange?.min ?: 0}"
        ProControlType.ShutterSpeed -> proCameraSettings.exposureTimeNs?.formatShutterSpeed()
            ?: liveCameraReadout.exposureTimeNs?.formatShutterSpeed()?.let { "A $it" }
            ?: "A ${cameraCapabilities.exposureTimeRangeNs?.min?.formatShutterSpeed() ?: ""}"
        ProControlType.ExposureValue -> "%.1f".format(proCameraSettings.exposureCompensation)
        ProControlType.Focus -> proCameraSettings.focusMode.label
        ProControlType.WhiteBalance -> proCameraSettings.whiteBalanceTemperatureKelvin?.let { "${it}K" }
            ?: liveCameraReadout.whiteBalanceKelvin?.let { "A ${it}K" }
            ?: "A ${cameraCapabilities.whiteBalanceTemperatureRange.min}K"
    }
}

private fun ProControlType.compactHeader(): String {
    return when (this) {
        ProControlType.Iso -> "ISO"
        ProControlType.ShutterSpeed -> "S"
        ProControlType.ExposureValue -> "EV"
        ProControlType.Focus -> "AF"
        ProControlType.WhiteBalance -> "WB"
    }
}

private fun ProControlType.expandedHeader(): String {
    return when (this) {
        ProControlType.Iso -> "ISO"
        ProControlType.ShutterSpeed -> "SPEED"
        ProControlType.ExposureValue -> "EV"
        ProControlType.Focus -> "FOCUS"
        ProControlType.WhiteBalance -> "WB"
    }
}
