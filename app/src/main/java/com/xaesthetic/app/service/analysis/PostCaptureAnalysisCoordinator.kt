package com.xaesthetic.app.service.analysis

import com.xaesthetic.app.data.local.LocalPhotoStore
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.PhotoAnalysisRepository
import com.xaesthetic.app.service.image.ImagePreprocessor

class PostCaptureAnalysisCoordinator(
    private val imagePreprocessor: ImagePreprocessor,
    private val photoAnalysisRepository: PhotoAnalysisRepository,
    private val localPhotoStore: LocalPhotoStore,
) {
    suspend fun analyze(photo: CapturedPhoto) =
        photoAnalysisRepository.analyze(imagePreprocessor.prepare(photo))

    suspend fun analyzeAndSave(photo: CapturedPhoto): CapturedPhoto {
        val evaluation = analyze(photo)
        return localPhotoStore.save(photo.copy(evaluation = evaluation))
    }
}
