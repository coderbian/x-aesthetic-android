package com.xaesthetic.app.presentation.camera

sealed interface CameraUiEvent {
    data object CloseClicked : CameraUiEvent
    data object FlashClicked : CameraUiEvent
    data object SettingsPanelToggled : CameraUiEvent
    data object GalleryClicked : CameraUiEvent
    data object FlipCameraClicked : CameraUiEvent
    data object AdvancedSettingsOpened : CameraUiEvent
    data object AdvancedSettingsClosed : CameraUiEvent
    data object CompositionPickerOpened : CameraUiEvent
    data object CompositionPickerClosed : CameraUiEvent

    data class AspectRatioSelected(val aspectRatio: AspectRatio) : CameraUiEvent
    data class ZoomSelected(val zoomLevel: ZoomLevel) : CameraUiEvent
    data class ModeSelected(val mode: CameraMode) : CameraUiEvent
    data class CompositionSelected(val guide: CompositionGuide) : CameraUiEvent
    data class HorizonGuideToggled(val enabled: Boolean) : CameraUiEvent
    data class CompositionGuideToggled(val enabled: Boolean) : CameraUiEvent
    data class AiCoachToggled(val enabled: Boolean) : CameraUiEvent
    data class LocationToggled(val enabled: Boolean) : CameraUiEvent
}
