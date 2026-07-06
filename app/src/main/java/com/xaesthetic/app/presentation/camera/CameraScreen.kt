package com.xaesthetic.app.presentation.camera

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.AspectRatio as CameraXAspectRatio
import androidx.camera.core.ImageCapture
import androidx.camera.view.PreviewView
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xaesthetic.app.presentation.camera.components.CameraBottomControls
import com.xaesthetic.app.presentation.camera.components.CameraCountdownOverlay
import com.xaesthetic.app.presentation.camera.components.CameraHorizonSensorEffect
import com.xaesthetic.app.presentation.camera.components.CameraLensFunctionRow
import com.xaesthetic.app.presentation.camera.components.CameraOverlayHost
import com.xaesthetic.app.presentation.camera.components.CameraProControlPanel
import com.xaesthetic.app.presentation.camera.components.CameraQuickBar
import com.xaesthetic.app.presentation.camera.components.CameraViewfinderOverlay
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.cameraColors
import com.xaesthetic.app.service.camera.CameraCaptureController
import com.xaesthetic.app.domain.ProFocusMode
import kotlin.math.roundToInt

@Composable
fun CameraScreen(
    onPhotoCaptured: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CameraViewModel = viewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val cameraController = remember(context) {
        CameraCaptureController(context)
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.onPermissionChecked(granted)
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA,
        ) == PackageManager.PERMISSION_GRANTED
        viewModel.onPermissionChecked(granted)
        if (!granted) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    DisposableEffect(
        uiState.hasPermission,
        lifecycleOwner,
        previewView,
        uiState.lensFacing,
        uiState.aspectRatio,
    ) {
        if (uiState.hasPermission) {
            cameraController.bindToLifecycle(
                lifecycleOwner = lifecycleOwner,
                previewView = previewView,
                lensFacing = uiState.lensFacing,
                targetAspectRatio = uiState.aspectRatio.toCameraXAspectRatio(),
                onReady = viewModel::onCameraReady,
                onCapabilitiesReady = {
                    viewModel.onEvent(CameraUiEvent.CameraCapabilitiesUpdated(it))
                },
                onError = viewModel::onCameraUnavailable,
            )
        }

        onDispose {
            cameraController.unbind()
        }
    }

    LaunchedEffect(
        uiState.isCameraReady,
        uiState.flashMode,
        uiState.cameraCapabilities.flashSupported,
    ) {
        if (uiState.isCameraReady && uiState.cameraCapabilities.flashSupported) {
            cameraController.setFlashMode(uiState.flashMode.toImageCaptureFlashMode())
        }
    }

    LaunchedEffect(
        uiState.isCameraReady,
        uiState.selectedZoom,
        uiState.cameraCapabilities.zoomRatioRange,
    ) {
        if (uiState.isCameraReady) {
            cameraController.setZoomRatio(
                zoomRatio = uiState.selectedZoom.value,
                capabilities = uiState.cameraCapabilities,
            )
        }
    }

    LaunchedEffect(
        uiState.isCameraReady,
        uiState.cameraMode,
        uiState.proCameraSettings,
        uiState.cameraCapabilities,
    ) {
        if (!uiState.isCameraReady) return@LaunchedEffect
        if (uiState.cameraMode == CameraMode.Professional) {
            cameraController.applyProSettings(
                settings = uiState.proCameraSettings,
                capabilities = uiState.cameraCapabilities,
            )
        } else {
            cameraController.resetAutoControls()
        }
    }

    CameraHorizonSensorEffect(
        enabled = uiState.horizonEnabled,
        onAngleChanged = { viewModel.onEvent(CameraUiEvent.HorizonAngleChanged(it)) },
    )

    if (!uiState.hasPermission) {
        PermissionContent(
            modifier = modifier,
            errorMessage = uiState.error?.message(),
            onRequestPermission = {
                viewModel.clearError()
                permissionLauncher.launch(Manifest.permission.CAMERA)
            },
        )
        return
    }

    val colors = cameraColors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize(),
        )

        CameraViewfinderOverlay(
            compositionGuide = uiState.compositionGuide,
            horizonEnabled = uiState.horizonEnabled,
            horizonAngleDegrees = uiState.horizonAngleDegrees,
        )

        Column(modifier = Modifier.fillMaxSize()) {
            CameraQuickBar(
                state = uiState,
                onEvent = { event ->
                    if (event == CameraUiEvent.GalleryClicked) {
                        uiState.lastCapturedPhotoPath?.let(onPhotoCaptured)
                    } else {
                        viewModel.onEvent(event)
                    }
                },
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(
                        uiState.proCameraSettings.focusMode,
                        uiState.cameraCapabilities.tapToFocusSupported,
                    ) {
                        detectTapGestures { offset ->
                            viewModel.onEvent(CameraUiEvent.ViewfinderTapped)
                            if (uiState.proCameraSettings.focusMode == ProFocusMode.TapToFocus) {
                                viewModel.onEvent(
                                    CameraUiEvent.FocusPointSelected(
                                        x = offset.x,
                                        y = offset.y,
                                    ),
                                )
                                cameraController.focusAt(
                                    previewView = previewView,
                                    x = offset.x,
                                    y = offset.y,
                                    capabilities = uiState.cameraCapabilities,
                                )
                            }
                        }
                    },
            ) {
                uiState.focusPoint
                    ?.takeIf {
                        uiState.proCameraSettings.focusMode == ProFocusMode.TapToFocus &&
                            uiState.cameraCapabilities.tapToFocusSupported
                    }
                    ?.let { point ->
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = (point.x - 24.dp.toPx()).roundToInt(),
                                        y = (point.y - 24.dp.toPx()).roundToInt(),
                                    )
                                }
                                .size(48.dp)
                                .border(2.dp, colors.active, CircleShape),
                        )
                    }
            }

            if (uiState.proPanelVisible) {
                CameraProControlPanel(
                    state = uiState,
                    onEvent = viewModel::onEvent,
                    modifier = Modifier.padding(bottom = XAestheticSpacing.spaceSm),
                )
            }

            CameraLensFunctionRow(
                state = uiState,
                onEvent = viewModel::onEvent,
            )

            uiState.error?.let { error ->
                Text(
                    text = error.message(),
                    color = colors.danger,
                    style = XAestheticTextStyle.caption,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = XAestheticSpacing.spaceMd),
                )
            }

            CameraBottomControls(
                state = uiState,
                onEvent = { event ->
                    if (event == CameraUiEvent.GalleryClicked) {
                        uiState.lastCapturedPhotoPath?.let(onPhotoCaptured)
                    } else {
                        viewModel.onEvent(event)
                    }
                },
                captureEnabled = uiState.isCameraReady && !uiState.isCapturing,
                onCapture = {
                    if (uiState.countdownRemaining != null) {
                        viewModel.onCaptureCountdownTap()
                        return@CameraBottomControls
                    }
                    viewModel.clearError()
                    viewModel.onCaptureClicked {
                        viewModel.onCaptureStarted()
                        val metadata = viewModel.currentCaptureMetadata()
                        cameraController.capturePhoto(
                            metadata = metadata,
                            onPhotoCaptured = { path, captureMetadata ->
                                viewModel.onPhotoCaptured(path, captureMetadata)
                                viewModel.onCaptureSucceeded()
                                onPhotoCaptured(path)
                            },
                            onError = { message ->
                                viewModel.onCaptureFailed(message)
                            },
                        )
                    }
                },
            )
        }

        CameraOverlayHost(
            state = uiState,
            onEvent = viewModel::onEvent,
        )

        CameraCountdownOverlay(remainingSeconds = uiState.countdownRemaining)

        if (uiState.isCapturing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = colors.primary)
            }
        }
    }
}

private fun AspectRatio.toCameraXAspectRatio(): Int? {
    return when (this) {
        AspectRatio.OneOne,
        AspectRatio.ThreeFour -> CameraXAspectRatio.RATIO_4_3
        AspectRatio.NineSixteen -> CameraXAspectRatio.RATIO_16_9
        AspectRatio.Full -> null
    }
}

private fun FlashMode.toImageCaptureFlashMode(): Int {
    return when (this) {
        FlashMode.Off -> ImageCapture.FLASH_MODE_OFF
        FlashMode.Auto -> ImageCapture.FLASH_MODE_AUTO
        FlashMode.On -> ImageCapture.FLASH_MODE_ON
    }
}

@Composable
private fun PermissionContent(
    errorMessage: String?,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(24.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(
            16.dp,
            Alignment.CenterVertically,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Camera permission is required.",
            style = XAestheticTextStyle.title,
            color = colors.textPrimary,
        )
        Text(
            text = "Grant permission to preview the camera and capture a photo.",
            style = XAestheticTextStyle.body,
            color = colors.textSecondary,
        )
        errorMessage?.let { message ->
            Text(
                text = message,
                color = colors.danger,
                style = XAestheticTextStyle.body,
            )
        }
        Button(onClick = onRequestPermission) {
            Text("Grant Camera Permission")
        }
    }
}
