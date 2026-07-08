package com.xaesthetic.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PhotoScoreCalculatorTest {
    @Test
    fun overallScoreFromFactors_averagesFourScoresOnZeroToOneScale() {
        val overall = PhotoScoreCalculator.overallScoreFromFactors(
            lightingScore = 0.8f,
            compositionScore = 0.7f,
            subjectScore = 0.9f,
            backgroundScore = 0.6f,
        )

        assertEquals(75, overall)
    }

    @Test
    fun overallScoreFromFactors_equalFactors_mapToHundredScale() {
        val overall = PhotoScoreCalculator.overallScoreFromFactors(
            lightingScore = 0.82f,
            compositionScore = 0.82f,
            subjectScore = 0.82f,
            backgroundScore = 0.82f,
        )

        assertEquals(82, overall)
    }
}
