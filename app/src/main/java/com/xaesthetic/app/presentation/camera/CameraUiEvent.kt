package com.xaesthetic.app.presentation.camera

sealed interface CameraUiEvent {
    data object FlashClicked : CameraUiEvent
    data object AspectRatioClicked : CameraUiEvent
    data object GridToggled : CameraUiEvent
    data object GridLongPressed : CameraUiEvent
    data object AiCoachToggled : CameraUiEvent
    data object GalleryClicked : CameraUiEvent
    data object FlipCameraClicked : CameraUiEvent
    data object FunctionTrayToggled : CameraUiEvent
    data object FunctionTrayClosed : CameraUiEvent
    data object OverlayDismissed : CameraUiEvent
    data object CountdownCancelled : CameraUiEvent

    data class ModeSelected(val mode: CameraMode) : CameraUiEvent
    data class AspectRatioSelected(val aspectRatio: AspectRatio) : CameraUiEvent
    data class CompositionGuideSelected(val guide: CompositionGuide?) : CameraUiEvent
    data class LensZoomSelected(val zoom: LensZoom) : CameraUiEvent
    data class TimerModeSelected(val timerMode: TimerMode) : CameraUiEvent
    data class AiCoachIntensitySelected(val intensity: AiCoachIntensity) : CameraUiEvent
    data class HorizonToggled(val enabled: Boolean) : CameraUiEvent

    data object TraySettingsClicked : CameraUiEvent
    data object TrayFlashClicked : CameraUiEvent
    data object TrayTimerClicked : CameraUiEvent
    data object TrayRatioClicked : CameraUiEvent
    data object TrayGridClicked : CameraUiEvent
    data object TrayAiGuideClicked : CameraUiEvent
}
