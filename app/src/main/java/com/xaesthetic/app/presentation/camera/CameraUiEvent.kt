package com.xaesthetic.app.presentation.camera

import com.xaesthetic.app.domain.CameraCapabilities
import com.xaesthetic.app.domain.CaptureStyle
import com.xaesthetic.app.domain.LiveCameraReadout
import com.xaesthetic.app.domain.ProFocusMode
import com.xaesthetic.app.domain.WhiteBalanceMode

sealed interface CameraUiEvent {
    data object FlashClicked : CameraUiEvent
    data object HorizonClicked : CameraUiEvent
    data object GridToggled : CameraUiEvent
    data object GridLongPressed : CameraUiEvent
    data object StyleClicked : CameraUiEvent
    data object StyleLongPressed : CameraUiEvent
    data object AiCoachToggled : CameraUiEvent
    data object GalleryClicked : CameraUiEvent
    data object FlipCameraClicked : CameraUiEvent
    data object FunctionTrayToggled : CameraUiEvent
    data object FunctionTrayClosed : CameraUiEvent
    data object OverlayDismissed : CameraUiEvent
    data object ViewfinderTapped : CameraUiEvent
    data object CountdownCancelled : CameraUiEvent

    data class ModeSelected(val mode: CameraMode) : CameraUiEvent
    data class AspectRatioSelected(val aspectRatio: AspectRatio) : CameraUiEvent
    data class CompositionGuideSelected(val guide: CompositionGuide?) : CameraUiEvent
    data class CaptureStyleSelected(val style: CaptureStyle) : CameraUiEvent
    data class LensZoomSelected(val zoom: LensZoom) : CameraUiEvent
    data class ZoomRatioChanged(val ratio: Float) : CameraUiEvent
    data class TimerModeSelected(val timerMode: TimerMode) : CameraUiEvent
    data class HorizonToggled(val enabled: Boolean) : CameraUiEvent
    data class HorizonAngleChanged(val degrees: Float) : CameraUiEvent
    data class CameraCapabilitiesUpdated(val capabilities: CameraCapabilities) : CameraUiEvent
    data class LiveCameraReadoutUpdated(val readout: LiveCameraReadout) : CameraUiEvent
    data class ProIsoSelected(val iso: Int?) : CameraUiEvent
    data class ProExposureTimeSelected(val exposureTimeNs: Long?) : CameraUiEvent
    data class ProWhiteBalanceSelected(val mode: WhiteBalanceMode) : CameraUiEvent
    data class ProWhiteBalanceTemperatureSelected(val kelvin: Int?) : CameraUiEvent
    data class ProExposureCompensationChanged(val compensation: Float) : CameraUiEvent
    data class ProFocusModeSelected(val mode: ProFocusMode) : CameraUiEvent
    data class ProFocusDistanceChanged(val distance: Float?) : CameraUiEvent
    data class ProControlSelected(val control: ProControlType?) : CameraUiEvent
    data class FocusPointSelected(val x: Float, val y: Float) : CameraUiEvent
    data object CameraHintDismissed : CameraUiEvent
    data object PreviewHintDismissed : CameraUiEvent
    data object PreviewHintApplyAll : CameraUiEvent
    data object PreviewHintRejected : CameraUiEvent

    data object TraySettingsClicked : CameraUiEvent
    data object TrayFlashClicked : CameraUiEvent
    data object TrayTimerClicked : CameraUiEvent
    data object TrayRatioClicked : CameraUiEvent
    data object TrayGridClicked : CameraUiEvent
    data object TrayStyleClicked : CameraUiEvent
    data object TrayAiGuideClicked : CameraUiEvent
}
