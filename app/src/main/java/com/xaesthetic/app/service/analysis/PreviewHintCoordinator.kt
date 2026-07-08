package com.xaesthetic.app.service.analysis

import com.xaesthetic.app.data.remote.PreviewHintException
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.PreviewHintRepository
import com.xaesthetic.app.domain.PreviewHintResult
import com.xaesthetic.app.domain.PreviewHintSnapshot
import com.xaesthetic.app.service.image.PreviewHintPreprocessor
import java.io.File

sealed interface PreviewHintPhase {
    data object Idle : PreviewHintPhase
    data object Preprocessing : PreviewHintPhase
    data object Requesting : PreviewHintPhase
    data class Success(val result: PreviewHintResult) : PreviewHintPhase
    data class Error(val message: String) : PreviewHintPhase
}

class PreviewHintCoordinator(
    private val preprocessor: PreviewHintPreprocessor,
    private val previewHintRepository: PreviewHintRepository,
) {
    suspend fun requestHintWithPhases(
        imageFilePath: String,
        metadata: CaptureMetadata,
        targetStyle: String? = null,
        onPhase: (PreviewHintPhase) -> Unit = {},
    ): PreviewHintResult {
        var preprocessedPath: String? = null
        return try {
            onPhase(PreviewHintPhase.Preprocessing)
            val snapshot = PreviewHintSnapshot.fromCaptureMetadata(
                sourceImagePath = imageFilePath,
                metadata = metadata,
                targetStyle = targetStyle,
            )
            val prepared = preprocessor.prepare(snapshot)
            preprocessedPath = prepared.lowResImage

            onPhase(PreviewHintPhase.Requesting)
            val result = previewHintRepository.requestHint(prepared)
            onPhase(PreviewHintPhase.Success(result))
            result
        } catch (e: PreviewHintException) {
            onPhase(PreviewHintPhase.Error(e.message ?: "Preview hint failed"))
            throw e
        } catch (e: Exception) {
            onPhase(PreviewHintPhase.Error(e.message ?: "Preview hint failed"))
            throw e
        } finally {
            preprocessedPath?.let { path ->
                runCatching { File(path).delete() }
            }
        }
    }

    suspend fun requestHint(
        imageFilePath: String,
        metadata: CaptureMetadata,
        targetStyle: String? = null,
    ): PreviewHintResult = requestHintWithPhases(
        imageFilePath = imageFilePath,
        metadata = metadata,
        targetStyle = targetStyle,
    )
}
