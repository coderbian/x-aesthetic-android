package com.xaesthetic.app.presentation.camera

data class CameraUiState(
    val hasPermission: Boolean = false,
    val isCapturing: Boolean = false,
    val isCameraReady: Boolean = false,
    val error: CameraError? = null,
)
