package com.xaesthetic.app.service.camera

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.File
import java.util.UUID
import java.util.concurrent.ExecutionException

class CameraCaptureController(
    private val context: Context,
) {
    private var cameraProvider: ProcessCameraProvider? = null
    private var imageCapture: ImageCapture? = null

    fun bindToLifecycle(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        onReady: () -> Unit = {},
        onError: (String) -> Unit = {},
    ) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener(
            {
                try {
                    val provider = cameraProviderFuture.get()
                    val preview = Preview.Builder()
                        .build()
                        .also { it.surfaceProvider = previewView.surfaceProvider }
                    imageCapture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()

                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageCapture,
                    )
                    cameraProvider = provider
                    onReady()
                } catch (exception: ExecutionException) {
                    onError(exception.cause?.message ?: "Camera is unavailable.")
                } catch (exception: InterruptedException) {
                    Thread.currentThread().interrupt()
                    onError("Camera initialization was interrupted.")
                } catch (exception: Exception) {
                    onError(exception.message ?: "Camera is unavailable.")
                }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    fun capturePhoto(
        onPhotoCaptured: (String) -> Unit,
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
                    onPhotoCaptured(outputFile.absolutePath)
                }

                override fun onError(exception: ImageCaptureException) {
                    onError(exception.message ?: "Failed to capture photo.")
                }
            },
        )
    }

    fun unbind() {
        cameraProvider?.unbindAll()
        imageCapture = null
    }
}
