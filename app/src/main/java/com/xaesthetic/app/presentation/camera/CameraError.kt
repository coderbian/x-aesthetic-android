package com.xaesthetic.app.presentation.camera

sealed interface CameraError {
    data object PermissionDenied : CameraError

    data class CameraUnavailable(val message: String) : CameraError

    data class CaptureFailed(val message: String) : CameraError
}

fun CameraError.message(): String = when (this) {
    CameraError.PermissionDenied -> "Camera permission is required to preview and capture photos."
    is CameraError.CameraUnavailable -> message
    is CameraError.CaptureFailed -> message
}
