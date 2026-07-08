package com.xaesthetic.app.data.local.fake

import com.xaesthetic.app.data.local.LocalPhotoStore
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.PhotoEvaluation
import com.xaesthetic.app.domain.PhotoScoreCalculator
import com.xaesthetic.app.domain.PostCaptureAnalysisRequest
import com.xaesthetic.app.service.analysis.PostCaptureAnalysisCoordinator
import com.xaesthetic.app.service.image.ImagePreprocessor
import com.xaesthetic.app.domain.PhotoAnalysisRepository

class FakeImagePreprocessor : ImagePreprocessor {
    override suspend fun prepare(photo: CapturedPhoto): PostCaptureAnalysisRequest {
        return PostCaptureAnalysisRequest(
            photoId = photo.id,
            image = photo.filePath,
            captureMetadata = photo.metadata,
            targetStyle = photo.targetStyle,
        )
    }
}

class FakePhotoAnalysisRepository(
    private val evaluation: PhotoEvaluation = defaultFakeEvaluation(),
    private val shouldFail: Boolean = false,
) : PhotoAnalysisRepository {
    override suspend fun analyze(request: PostCaptureAnalysisRequest): PhotoEvaluation {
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

private fun defaultFakeEvaluation(): PhotoEvaluation {
    val lightingScore = 0.82f
    val compositionScore = 0.82f
    val subjectScore = 0.82f
    val backgroundScore = 0.82f
    return PhotoEvaluation(
        overallScore = PhotoScoreCalculator.overallScoreFromFactors(
            lightingScore = lightingScore,
            compositionScore = compositionScore,
            subjectScore = subjectScore,
            backgroundScore = backgroundScore,
        ),
        lightingScore = lightingScore,
        compositionScore = compositionScore,
        subjectScore = subjectScore,
        backgroundScore = backgroundScore,
        shortComment = "Fake analysis short.",
        detailedComment = "Fake analysis detailed comment.",
        mainSuggestion = "Try a lower angle.",
        analysisStatus = "success",
        provider = "fake",
    )
}
