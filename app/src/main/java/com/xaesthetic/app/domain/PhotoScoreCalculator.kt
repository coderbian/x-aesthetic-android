package com.xaesthetic.app.domain

/**
 * Derives display/storage overall score from the four factor scores (0–1 each).
 * Result is 0–100 where [PhotoEvaluation.overallScore] / 10 ≈ score out of 10.
 */
object PhotoScoreCalculator {
    fun overallScoreFromFactors(
        lightingScore: Float,
        compositionScore: Float,
        subjectScore: Float,
        backgroundScore: Float,
    ): Int {
        val average = (lightingScore + compositionScore + subjectScore + backgroundScore) / 4f
        return (average * 100f).toInt().coerceIn(0, 100)
    }
}
