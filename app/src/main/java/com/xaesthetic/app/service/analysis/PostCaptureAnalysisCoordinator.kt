package com.xaesthetic.app.service.analysis

import com.xaesthetic.app.data.remote.AnalysisException
import com.xaesthetic.app.data.local.LocalPhotoStore
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.PhotoAnalysisRepository
import com.xaesthetic.app.domain.PhotoEvaluation
import com.xaesthetic.app.service.image.ImagePreprocessor
import java.io.File

sealed interface AnalysisPhase {
    data object Idle : AnalysisPhase
    data object Preprocessing : AnalysisPhase
    data object Analyzing : AnalysisPhase
    data object Retrying : AnalysisPhase
    data class Success(val evaluation: PhotoEvaluation) : AnalysisPhase
    data class Error(val message: String) : AnalysisPhase
}

class PostCaptureAnalysisCoordinator(
    private val imagePreprocessor: ImagePreprocessor,
    private val photoAnalysisRepository: PhotoAnalysisRepository,
    private val localPhotoStore: LocalPhotoStore,
) {
    suspend fun analyzeWithPhases(
        photo: CapturedPhoto,
        onPhase: (AnalysisPhase) -> Unit = {},
    ): PhotoEvaluation {
        var preprocessedPath: String? = null
        return try {
            onPhase(AnalysisPhase.Preprocessing)
            val input = imagePreprocessor.prepare(photo)
            preprocessedPath = input.preprocessedFilePath

            onPhase(AnalysisPhase.Analyzing)
            val evaluation = photoAnalysisRepository.analyze(input)
            onPhase(AnalysisPhase.Success(evaluation))
            evaluation
        } catch (e: AnalysisException) {
            onPhase(AnalysisPhase.Error(e.message ?: "Analysis failed"))
            throw e
        } catch (e: Exception) {
            onPhase(AnalysisPhase.Error(e.message ?: "Analysis failed"))
            throw e
        } finally {
            preprocessedPath?.let { path ->
                runCatching { File(path).delete() }
            }
        }
    }

    suspend fun analyze(photo: CapturedPhoto): PhotoEvaluation =
        analyzeWithPhases(photo)

    suspend fun analyzeAndSave(photo: CapturedPhoto): CapturedPhoto {
        val evaluation = analyzeWithPhases(photo)
        return localPhotoStore.save(photo.copy(evaluation = evaluation))
    }
}
