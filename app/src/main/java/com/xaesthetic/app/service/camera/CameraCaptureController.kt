package com.xaesthetic.app.service.camera

import android.content.Context
import android.hardware.camera2.CameraCaptureSession
import android.os.Build
import android.util.Size
import androidx.camera.camera2.interop.Camera2Interop
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.core.AspectRatio
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.xaesthetic.app.domain.CameraCapabilities
import com.xaesthetic.app.domain.CameraLensFacing
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.CaptureStyle
import com.xaesthetic.app.domain.LiveCameraReadout
import com.xaesthetic.app.domain.ProCameraSettings
import com.xaesthetic.app.service.image.CaptureStyleProcessor
import java.io.File
import java.util.UUID
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit

class CameraCaptureController(
    private val context: Context,
) {
    private val capabilitiesRepository = CameraCapabilitiesRepository(context)
    private val manualCameraControl = ManualCameraControl()
    private val mainExecutor = ContextCompat.getMainExecutor(context)

    private var cameraProvider: ProcessCameraProvider? = null
    private var imageCapture: ImageCapture? = null
    private var camera: Camera? = null
    private var lensFacing: CameraLensFacing = CameraLensFacing.Back
    private var liveReadoutListener: ((LiveCameraReadout) -> Unit)? = null
    private var liveReadoutMonitor: LiveCameraReadoutMonitor? = null
    private var sessionCaptureCallback: CameraCaptureSession.CaptureCallback? = null
    private var bindingGeneration: Long = 0L

    fun setLiveReadoutListener(listener: ((LiveCameraReadout) -> Unit)?) {
        liveReadoutListener = listener
        liveReadoutMonitor?.reset()
    }

    fun bindToLifecycle(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        lensFacing: CameraLensFacing = CameraLensFacing.Back,
        preferredCameraId: String? = null,
        usePhysicalCameraId: Boolean = false,
        targetAspectRatio: Int? = AspectRatio.RATIO_4_3,
        onReady: () -> Unit = {},
        onCapabilitiesReady: (CameraCapabilities) -> Unit = {},
        onError: (String) -> Unit = {},
    ) {
        val requestedGeneration = ++bindingGeneration
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener(
            {
                if (requestedGeneration != bindingGeneration) return@addListener
                try {
                    val provider = cameraProviderFuture.get()
                    if (requestedGeneration != bindingGeneration) return@addListener
                    
                    val aspectStrategy = if (targetAspectRatio != null) {
                        AspectRatioStrategy(targetAspectRatio, AspectRatioStrategy.FALLBACK_RULE_AUTO)
                    } else {
                        AspectRatioStrategy(AspectRatio.RATIO_4_3, AspectRatioStrategy.FALLBACK_RULE_AUTO)
                    }

                    val previewResolutionSelector = ResolutionSelector.Builder()
                        .setAspectRatioStrategy(aspectStrategy)
                        .build()

                    val captureResolutionSelector = ResolutionSelector.Builder()
                        .setAspectRatioStrategy(aspectStrategy)
                        .setResolutionStrategy(
                            ResolutionStrategy(
                                Size(2560, 1920), // Target ~5MP (detailed but fast)
                                ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                            )
                        )
                        .build()

                    val previewBuilder = Preview.Builder()
                        .setResolutionSelector(previewResolutionSelector)
                    preferredCameraId?.takeIf { usePhysicalCameraId }?.let { physicalCameraId ->
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            Camera2Interop.Extender(previewBuilder)
                                .setPhysicalCameraId(physicalCameraId)
                        }
                    }
                    val monitor = LiveCameraReadoutMonitor { readout ->
                        liveReadoutListener?.let { listener ->
                            mainExecutor.execute { listener(readout) }
                        }
                    }
                    liveReadoutMonitor = monitor
                    sessionCaptureCallback = monitor.sessionCaptureCallback
                    Camera2Interop.Extender(previewBuilder)
                        .setSessionCaptureCallback(monitor.sessionCaptureCallback)
                    val preview = previewBuilder
                        .build()
                        .also { it.surfaceProvider = previewView.surfaceProvider }
                    
                    val imageCaptureBuilder = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .setResolutionSelector(captureResolutionSelector)
                    preferredCameraId?.takeIf { usePhysicalCameraId }?.let { physicalCameraId ->
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            Camera2Interop.Extender(imageCaptureBuilder)
                                .setPhysicalCameraId(physicalCameraId)
                        }
                    }
                    imageCapture = imageCaptureBuilder.build()

                    if (requestedGeneration != bindingGeneration) return@addListener
                    provider.unbindAll()
                    this.lensFacing = lensFacing
                    camera = provider.bindToLifecycle(
                        lifecycleOwner,
                        createCameraSelector(
                            lensFacing = lensFacing,
                            preferredCameraId = preferredCameraId,
                            usePhysicalCameraId = usePhysicalCameraId,
                        ),
                        preview,
                        imageCapture,
                    )
                    cameraProvider = provider
                    if (requestedGeneration != bindingGeneration) {
                        provider.unbindAll()
                        return@addListener
                    }
                    onCapabilitiesReady(
                        capabilitiesRepository.getCapabilities(
                            lensFacing = lensFacing,
                            activeCameraId = preferredCameraId,
                        ),
                    )
                    onReady()
                } catch (exception: ExecutionException) {
                    if (requestedGeneration == bindingGeneration) {
                        onError(exception.cause?.message ?: "Camera is unavailable.")
                    }
                } catch (exception: InterruptedException) {
                    Thread.currentThread().interrupt()
                    if (requestedGeneration == bindingGeneration) {
                        onError("Camera initialization was interrupted.")
                    }
                } catch (exception: Exception) {
                    if (requestedGeneration == bindingGeneration) {
                        onError(exception.message ?: "Camera is unavailable.")
                    }
                }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    fun refreshCapabilities(): CameraCapabilities = capabilitiesRepository.getCapabilities(lensFacing)

    fun setFlashMode(flashMode: Int) {
        imageCapture?.flashMode = flashMode
    }

    fun setZoomRatio(zoomRatio: Float, capabilities: CameraCapabilities) {
        camera?.cameraControl?.setZoomRatio(capabilities.zoomRatioRange.clamp(zoomRatio))
    }

    fun focusAt(
        previewView: PreviewView,
        x: Float,
        y: Float,
        capabilities: CameraCapabilities,
    ) {
        if (!capabilities.tapToFocusSupported) return
        val meteringPoint = previewView.meteringPointFactory.createPoint(x, y)
        val action = FocusMeteringAction.Builder(
            meteringPoint,
            FocusMeteringAction.FLAG_AF,
        )
            .setAutoCancelDuration(3, TimeUnit.SECONDS)
            .build()
        camera?.cameraControl?.startFocusAndMetering(action)
    }

    fun applyProSettings(
        settings: ProCameraSettings,
        capabilities: CameraCapabilities,
    ) {
        manualCameraControl.apply(camera, settings, capabilities)
    }

    fun resetAutoControls() {
        manualCameraControl.resetAuto(camera)
    }

    fun capturePhoto(
        metadata: CaptureMetadata = CaptureMetadata(),
        onPhotoCaptured: (String, CaptureMetadata) -> Unit,
        onError: (String) -> Unit,
    ) {
        val activeImageCapture = imageCapture
        if (activeImageCapture == null) {
            onError("Camera is not ready yet.")
            return
        }

        val outputFile = File(
            context.cacheDir,
            "capture_${UUID.randomUUID()}.jpg",
        )
        val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()

        activeImageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    Thread {
                        val targetRatio = when (metadata.aspectRatio) {
                            "1:1" -> 1.0f
                            "3:4" -> 3f / 4f
                            "9:16" -> 9f / 16f
                            "Full" -> {
                                val dm = context.resources.displayMetrics
                                val screenWidth = minOf(dm.widthPixels, dm.heightPixels)
                                val screenHeight = maxOf(dm.widthPixels, dm.heightPixels)
                                screenWidth.toFloat() / screenHeight.toFloat()
                            }
                            else -> null
                        }

                        val isFront = lensFacing == CameraLensFacing.Front
                        val processed = com.xaesthetic.app.core.BitmapUtils.processCapturedPhotoFile(
                            outputFile.absolutePath,
                            targetRatio,
                            isFront,
                        ) { bitmap ->
                            CaptureStyleProcessor.apply(
                                source = bitmap,
                                style = CaptureStyle.fromValue(metadata.targetStyle),
                            )
                        }

                        ContextCompat.getMainExecutor(context).execute {
                            if (processed) {
                                onPhotoCaptured(outputFile.absolutePath, metadata)
                            } else {
                                outputFile.delete()
                                onError("Không thể áp dụng phong cách chụp cho ảnh.")
                            }
                        }
                    }.start()
                }

                override fun onError(exception: ImageCaptureException) {
                    onError(exception.message ?: "Failed to capture photo.")
                }
            },
        )
    }

    fun unbind() {
        bindingGeneration += 1
        cameraProvider?.unbindAll()
        camera = null
        imageCapture = null
        liveReadoutMonitor?.reset()
        liveReadoutMonitor = null
        sessionCaptureCallback = null
    }
}

private fun createCameraSelector(
    lensFacing: CameraLensFacing,
    preferredCameraId: String?,
    usePhysicalCameraId: Boolean,
): CameraSelector {
    return CameraSelector.Builder()
        .requireLensFacing(lensFacing.toCameraSelectorLensFacing())
        .apply {
            preferredCameraId
                ?.takeUnless { usePhysicalCameraId }
                ?.let { requestedId ->
                addCameraFilter { cameraInfos ->
                    cameraInfos.filter { cameraInfo ->
                        Camera2CameraInfo.from(cameraInfo).cameraId == requestedId
                    }
                }
            }
        }
        .build()
}

private fun CameraLensFacing.toCameraSelectorLensFacing(): Int {
    return when (this) {
        CameraLensFacing.Back -> CameraSelector.LENS_FACING_BACK
        CameraLensFacing.Front -> CameraSelector.LENS_FACING_FRONT
    }
}

// Deprecated target aspect ratio functions removed as we use ResolutionSelector now.
