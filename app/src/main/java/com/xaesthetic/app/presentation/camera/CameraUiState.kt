package com.xaesthetic.app.presentation.camera

data class CameraUiState(
    val hasPermission: Boolean = false,
    val isCapturing: Boolean = false,
    val isCameraReady: Boolean = false,
    val error: CameraError? = null,
    val aspectRatio: AspectRatio = AspectRatio.ThreeFour,
    val cameraMode: CameraMode = CameraMode.Auto,
    val flashMode: FlashMode = FlashMode.Off,
    val gridEnabled: Boolean = false,
    val aiCoachEnabled: Boolean = false,
)
