package com.xaesthetic.app.presentation.review

import com.xaesthetic.app.domain.PhotoEvaluation
import com.xaesthetic.app.service.analysis.AnalysisPhase

data class ReviewAnalysisUiState(
    val phase: AnalysisPhase = AnalysisPhase.Idle,
    val evaluation: PhotoEvaluation? = null,
    val pendingPhotoId: String? = null,
) {
    val canSave: Boolean
        get() = phase is AnalysisPhase.Success && evaluation != null
}
