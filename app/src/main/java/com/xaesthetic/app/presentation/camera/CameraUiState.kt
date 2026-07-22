package com.xaesthetic.app.presentation.camera

import com.xaesthetic.app.domain.CameraCapabilities
import com.xaesthetic.app.domain.CameraLensFacing
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.CaptureStyle
import com.xaesthetic.app.domain.LiveCameraReadout
import com.xaesthetic.app.domain.ProCameraSettings

data class CameraUiState(
    val hasPermission: Boolean = false,
    val isCapturing: Boolean = false,
    val isCameraReady: Boolean = false,
    val error: CameraError? = null,
    val lensFacing: CameraLensFacing = CameraLensFacing.Back,
    val cameraCapabilities: CameraCapabilities = CameraCapabilities.Default,
    val aspectRatio: AspectRatio = AspectRatio.ThreeFour,
    val cameraMode: CameraMode = CameraMode.Auto,
    val flashMode: FlashMode = FlashMode.Off,
    val compositionGuide: CompositionGuide? = null,
    val captureStyle: CaptureStyle = CaptureStyle.Natural,
    val previewHintState: PreviewHintUiState = PreviewHintUiState.Idle,
    val previewSnapshotRequestId: Int = 0,
    val activeOverlay: CameraOverlay? = null,
    val isFunctionTrayExpanded: Boolean = false,
    val selectedZoom: LensZoom = LensZoom.OneX,
    val zoomRatio: Float = 1.0f,
    val availableZoomOptions: List<LensZoom> = LensZoom.defaultOptions,
    val timerMode: TimerMode = TimerMode.Off,
    val horizonEnabled: Boolean = false,
    val horizonAngleDegrees: Float = 0f,
    val proCameraSettings: ProCameraSettings = ProCameraSettings.Default,
    val liveCameraReadout: LiveCameraReadout = LiveCameraReadout.Empty,
    val activeProControl: ProControlType? = null,
    val focusPoint: FocusPoint? = null,
    val cameraHint: String? = null,
    val lastCapturedPhotoPath: String? = null,
    val lastCaptureMetadata: CaptureMetadata? = null,
    val countdownRemaining: Int? = null,
    val reopenFunctionTrayAfterOverlay: Boolean = false,
) {
    val gridActive: Boolean
        get() = compositionGuide != null

    val proPanelVisible: Boolean
        get() = cameraMode == CameraMode.Professional

    val aiCoachActive: Boolean
        get() = previewHintState is PreviewHintUiState.Requesting ||
            previewHintState is PreviewHintUiState.Success
}
