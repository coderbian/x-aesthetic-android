package com.xaesthetic.app.presentation.camera

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.AspectRatio as CameraXAspectRatio
import androidx.camera.core.ImageCapture
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.presentation.camera.components.CameraBottomControls
import com.xaesthetic.app.presentation.camera.components.CameraCountdownOverlay
import com.xaesthetic.app.presentation.camera.components.CameraHorizonSensorEffect
import com.xaesthetic.app.presentation.camera.components.CameraLensFunctionRow
import com.xaesthetic.app.presentation.camera.components.CameraOverlayHost
import com.xaesthetic.app.presentation.camera.components.CameraProControlPanel
import com.xaesthetic.app.presentation.camera.components.CameraQuickBar
import com.xaesthetic.app.presentation.camera.components.CameraViewfinderHost
import com.xaesthetic.app.presentation.camera.components.CameraViewfinderOverlay
import com.xaesthetic.app.presentation.camera.components.PreviewHintOverlay
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.cameraColors
import com.xaesthetic.app.service.camera.CameraCaptureController
import com.xaesthetic.app.service.camera.PreviewSnapshotCapturer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun CameraScreen(
    onPhotoCaptured: (String, CaptureMetadata) -> Unit,
    onGalleryClicked: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CameraViewModel = viewModel(factory = CameraViewModel.Factory),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val cameraController = remember(context) {
        CameraCaptureController(context)
    }
    var topBarHeightPx by remember { mutableFloatStateOf(0f) }
    var bottomBarHeightPx by remember { mutableFloatStateOf(0f) }
    var bottomControlsHeightPx by remember { mutableFloatStateOf(0f) }
    var modeSelectorTopPx by remember { mutableFloatStateOf(0f) }
    var proPanelHeightPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current

    LaunchedEffect(uiState.proPanelVisible) {
        if (!uiState.proPanelVisible) {
            proPanelHeightPx = 0f
        }
    }


    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.onPermissionChecked(granted)
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraController.resetAutoControls()
            viewModel.resetForViewfinderExit()
        }
    }

    LaunchedEffect(uiState.previewSnapshotRequestId) {
        val requestId = uiState.previewSnapshotRequestId
        if (requestId == 0 || uiState.previewHintState !is PreviewHintUiState.Requesting) {
            return@LaunchedEffect
        }
        if (!uiState.isCameraReady) {
            viewModel.onPreviewSnapshotFailed("Camera chưa sẵn sàng.", requestId)
            return@LaunchedEffect
        }
        try {
            val path = withContext(Dispatchers.IO) {
                PreviewSnapshotCapturer.captureToCacheFile(context, previewView)
            }
            viewModel.deliverPreviewSnapshot(
                imageFilePath = path,
                requestId = requestId,
                topBar = topBarHeightPx,
                bottomBar = bottomBarHeightPx,
                bottomControls = bottomControlsHeightPx,
                modeSelectorTop = modeSelectorTopPx
            )
        } catch (e: Exception) {
            viewModel.onPreviewSnapshotFailed(e.message, requestId)
        }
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
        uiState.selectedZoom.cameraId,
        uiState.selectedZoom.usePhysicalCameraId,
    ) {
        if (uiState.hasPermission) {
            cameraController.setLiveReadoutListener { readout ->
                viewModel.onEvent(CameraUiEvent.LiveCameraReadoutUpdated(readout))
            }
            cameraController.bindToLifecycle(
                lifecycleOwner = lifecycleOwner,
                previewView = previewView,
                lensFacing = uiState.lensFacing,
                preferredCameraId = uiState.selectedZoom.cameraId,
                usePhysicalCameraId = uiState.selectedZoom.usePhysicalCameraId,
                targetAspectRatio = uiState.aspectRatio.toCameraXAspectRatio(),
                onCapabilitiesReady = {
                    viewModel.onEvent(CameraUiEvent.CameraCapabilitiesUpdated(it))
                },
                onReady = {
                    viewModel.onCameraReady()
                    applyHardwareCameraSettings(cameraController, viewModel.uiState.value)
                },
                onError = viewModel::onCameraUnavailable,
            )
        }

        onDispose {
            cameraController.setLiveReadoutListener(null)
            cameraController.unbind()
            viewModel.onCameraStopped()
        }
    }

    LaunchedEffect(
        uiState.isCameraReady,
        uiState.flashMode,
        uiState.cameraCapabilities,
        uiState.selectedZoom,
        uiState.zoomRatio,
        uiState.cameraMode,
        uiState.proCameraSettings,
    ) {
        applyHardwareCameraSettings(cameraController, uiState)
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
        CameraViewfinderHost(
            aspectRatio = uiState.aspectRatio,
            topBarHeightPx = topBarHeightPx,
            bottomBarHeightPx = bottomBarHeightPx,
            bottomControlsHeightPx = bottomControlsHeightPx,
            modeSelectorHeightPx = modeSelectorTopPx,
            previewView = previewView,
            captureStyle = uiState.captureStyle,
        ) { _, frameModifier ->
            CameraViewfinderOverlay(
                compositionGuide = uiState.compositionGuide,
                horizonEnabled = uiState.horizonEnabled,
                horizonAngleDegrees = uiState.horizonAngleDegrees,
                modifier = frameModifier,
            )

            Box(
                modifier = frameModifier
                    .pointerInput(Unit) {
                        detectTapGestures {
                            viewModel.onEvent(CameraUiEvent.ViewfinderTapped)
                        }
                    },
            )

            Box(
                modifier = frameModifier
                    .zIndex(1f),
                contentAlignment = Alignment.BottomCenter,
            ) {
                val previewHintModifier = if (uiState.proPanelVisible) {
                    Modifier.padding(
                        bottom = with(density) { proPanelHeightPx.toDp() } + XAestheticSpacing.spaceSm,
                    )
                } else {
                    Modifier
                }
                PreviewHintOverlay(
                    state = uiState.previewHintState,
                    isProfessionalMode = uiState.cameraMode == CameraMode.Professional,
                    onDismiss = { viewModel.onEvent(CameraUiEvent.PreviewHintDismissed) },
                    onApplyAll = { viewModel.onEvent(CameraUiEvent.PreviewHintApplyAll) },
                    onReject = { viewModel.onEvent(CameraUiEvent.PreviewHintRejected) },
                    modifier = previewHintModifier,
                )
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            CameraQuickBar(
                state = uiState,
                onClose = {
                    viewModel.clearPreviewHint()
                    onClose()
                },
                onEvent = { event ->
                    if (event == CameraUiEvent.GalleryClicked) {
                        onGalleryClicked()
                    } else {
                        viewModel.onEvent(event)
                    }
                },
                modifier = Modifier.onGloballyPositioned { coordinates ->
                    topBarHeightPx = coordinates.size.height.toFloat()
                },
            )

            Spacer(modifier = Modifier.weight(1f))

            if (uiState.proPanelVisible) {
                CameraProControlPanel(
                    state = uiState,
                    onEvent = viewModel::onEvent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { coordinates ->
                            proPanelHeightPx = coordinates.size.height.toFloat()
                        },
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coordinates ->
                        bottomBarHeightPx = coordinates.size.height.toFloat()
                    }
            ) {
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
                            onGalleryClicked()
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
                            val metadata = viewModel.currentCaptureMetadata(
                                topBar = topBarHeightPx,
                                bottomBar = bottomBarHeightPx,
                                bottomControls = bottomControlsHeightPx,
                                modeSelectorTop = modeSelectorTopPx
                            )
                            cameraController.capturePhoto(
                                metadata = metadata,
                                onPhotoCaptured = { path, captureMetadata ->
                                    viewModel.onPhotoCaptured(path, captureMetadata)
                                    viewModel.onCaptureSucceeded()
                                    onPhotoCaptured(path, captureMetadata)
                                },
                                onError = { message ->
                                    viewModel.onCaptureFailed(message)
                                },
                            )
                        }
                    },
                    onModeSelectorPositioned = { modeSelectorTopPx = it },
                    modifier = Modifier.onGloballyPositioned { coordinates ->
                        bottomControlsHeightPx = coordinates.size.height.toFloat()
                    },
                )
            }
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
                    .background(androidx.compose.ui.graphics.Color.Transparent)
                    .pointerInput(Unit) {
                        detectTapGestures { /* Block touches while capturing */ }
                    },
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

private fun applyHardwareCameraSettings(
    cameraController: CameraCaptureController,
    state: CameraUiState,
) {
    if (!state.isCameraReady) return
    if (state.cameraCapabilities.flashSupported) {
        cameraController.setFlashMode(state.flashMode.toImageCaptureFlashMode())
    }
    cameraController.setZoomRatio(
        zoomRatio = state.zoomRatio,
        capabilities = state.cameraCapabilities,
    )
    if (state.cameraMode == CameraMode.Professional) {
        cameraController.applyProSettings(
            settings = state.proCameraSettings,
            capabilities = state.cameraCapabilities,
        )
    } else {
        cameraController.resetAutoControls()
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
