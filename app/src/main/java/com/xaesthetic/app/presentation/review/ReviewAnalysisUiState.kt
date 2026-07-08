package com.xaesthetic.app.presentation.review

import com.xaesthetic.app.domain.PhotoEvaluation
import com.xaesthetic.app.service.analysis.AnalysisPhase

data class ReviewAnalysisUiState(
    val phase: AnalysisPhase = AnalysisPhase.Idle,
    val evaluation: PhotoEvaluation? = null,
    val pendingPhotoId: String? = null,
    val photoPersisted: Boolean = false,
) {
    val isLoading: Boolean
        get() = phase is AnalysisPhase.Preprocessing ||
            phase is AnalysisPhase.Analyzing ||
            phase is AnalysisPhase.Retrying

    val canAnalyzeNow: Boolean
        get() = !photoPersisted && !isLoading && phase !is AnalysisPhase.Success

    val canSaveAndAnalyzeLater: Boolean
        get() = !photoPersisted && !isLoading

    val canFinishReview: Boolean
        get() = photoPersisted && phase is AnalysisPhase.Success && evaluation != null
}
