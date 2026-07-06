package com.xaesthetic.app.presentation.camera

data class CameraUiState(
    val hasPermission: Boolean = false,
    val isCapturing: Boolean = false,
    val isCameraReady: Boolean = false,
    val error: CameraError? = null,
    val aspectRatio: AspectRatio = AspectRatio.ThreeFour,
    val cameraMode: CameraMode = CameraMode.Auto,
    val flashMode: FlashMode = FlashMode.Off,
    val compositionGuide: CompositionGuide? = null,
    val aiCoachEnabled: Boolean = false,
    val activeOverlay: CameraOverlay? = null,
    val isFunctionTrayExpanded: Boolean = false,
    val selectedZoom: LensZoom = LensZoom.OneX,
    val timerMode: TimerMode = TimerMode.Off,
    val horizonEnabled: Boolean = false,
    val aiCoachIntensity: AiCoachIntensity = AiCoachIntensity.Off,
    val lastCapturedPhotoPath: String? = null,
    val countdownRemaining: Int? = null,
) {
    val gridActive: Boolean
        get() = compositionGuide != null
}
