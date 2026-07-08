package com.xaesthetic.app.data.local.fake

import com.xaesthetic.app.data.local.LocalPhotoStore
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.PhotoEvaluation
import com.xaesthetic.app.service.analysis.AnalysisPhase
import com.xaesthetic.app.service.analysis.PostCaptureAnalysisCoordinator
import com.xaesthetic.app.service.image.ImagePreprocessor
import com.xaesthetic.app.core.analysis.PhotoAnalysisInput
import com.xaesthetic.app.domain.PhotoAnalysisRepository

class FakeImagePreprocessor : ImagePreprocessor {
    override suspend fun prepare(photo: CapturedPhoto): PhotoAnalysisInput {
        return PhotoAnalysisInput(
            photoId = photo.id,
            filePath = photo.filePath,
            preprocessedFilePath = photo.filePath,
            metadata = photo.metadata,
            targetStyle = photo.targetStyle,
        )
    }
}

class FakePhotoAnalysisRepository(
    private val evaluation: PhotoEvaluation = PhotoEvaluation(
        overallScore = 82,
        lightingScore = 0.8f,
        compositionScore = 0.78f,
        subjectScore = 0.76f,
        backgroundScore = 0.74f,
        shortComment = "Fake analysis short.",
        detailedComment = "Fake analysis detailed comment.",
        mainSuggestion = "Try a lower angle.",
        analysisStatus = "success",
        provider = "fake",
    ),
    private val shouldFail: Boolean = false,
) : PhotoAnalysisRepository {
    override suspend fun analyze(input: PhotoAnalysisInput): PhotoEvaluation {
        if (shouldFail) {
            throw com.xaesthetic.app.data.remote.AnalysisException("Fake failure")
        }
        return evaluation
    }
}

fun createFakeAnalysisCoordinator(
    photoStore: LocalPhotoStore = FakeLocalPhotoStore(),
    shouldFail: Boolean = false,
): PostCaptureAnalysisCoordinator {
    return PostCaptureAnalysisCoordinator(
        imagePreprocessor = FakeImagePreprocessor(),
        photoAnalysisRepository = FakePhotoAnalysisRepository(shouldFail = shouldFail),
        localPhotoStore = photoStore,
    )
}
