package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PostCaptureAnalysisResponseDto
import com.xaesthetic.app.domain.PhotoEvaluation
import com.xaesthetic.app.domain.PhotoScoreCalculator
import java.time.Instant

object PostCaptureAnalysisMapper {
    fun toDomain(dto: PostCaptureAnalysisResponseDto): PhotoEvaluation =
        PhotoEvaluation(
            overallScore = PhotoScoreCalculator.overallScoreFromFactors(
                lightingScore = dto.lightingScore,
                compositionScore = dto.compositionScore,
                subjectScore = dto.subjectScore,
                backgroundScore = dto.backgroundScore,
            ),
            lightingScore = dto.lightingScore,
            compositionScore = dto.compositionScore,
            subjectScore = dto.subjectScore,
            backgroundScore = dto.backgroundScore,
            shortComment = dto.shortComment,
            detailedComment = dto.detailedComment,
            mainSuggestion = dto.mainSuggestion,
            analysisStatus = "success",
            createdAt = Instant.now(),
            provider = dto.provider,
            contextLabel = dto.contextLabel,
        )
}
