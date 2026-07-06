package com.xaesthetic.app.presentation.camera

sealed interface CameraUiEvent {
    data object FlashClicked : CameraUiEvent
    data object AspectRatioClicked : CameraUiEvent
    data object GridToggled : CameraUiEvent
    data object AiCoachToggled : CameraUiEvent
    data object GalleryClicked : CameraUiEvent
    data object FlipCameraClicked : CameraUiEvent

    data class ModeSelected(val mode: CameraMode) : CameraUiEvent
}
