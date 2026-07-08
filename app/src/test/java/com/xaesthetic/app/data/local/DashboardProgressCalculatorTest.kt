package com.xaesthetic.app.data.local

import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.DashboardProgressState
import com.xaesthetic.app.domain.PhotoEvaluation
import com.xaesthetic.app.domain.SkillFactor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.temporal.ChronoUnit

class DashboardProgressCalculatorTest {

    private val now = Instant.parse("2026-07-08T12:00:00Z")

    @Test
    fun calculate_emptyPhotos_returnsEmpty() {
        val result = DashboardProgressCalculator.calculate(emptyList(), now)

        assertTrue(result is DashboardProgressState.Empty)
    }

    @Test
    fun calculate_singlePhoto_returnsInsufficientDataWithAverages() {
        val photo = analyzedPhoto(
            id = "p1",
            createdAt = now,
            overall = 80,
            lighting = 0.8f,
            composition = 0.7f,
            subject = 0.75f,
            background = 0.6f,
        )

        val result = DashboardProgressCalculator.calculate(listOf(photo), now)

        assertTrue(result is DashboardProgressState.InsufficientData)
        val metrics = (result as DashboardProgressState.InsufficientData).metrics
        assertEquals(8f, metrics.overallAverage, 0.01f)
        assertEquals(0.8f, metrics.lightingAverage, 0.01f)
        assertEquals(SkillFactor.BACKGROUND, metrics.weakestSkill)
        assertEquals(false, metrics.hasTrendData)
        assertNull(metrics.weeklyTrend)
    }

    @Test
    fun calculate_twoPhotos_returnsReadyWithTrends() {
        val latest = analyzedPhoto(
            id = "p2",
            createdAt = now,
            overall = 90,
            lighting = 0.9f,
            composition = 0.85f,
            subject = 0.8f,
            background = 0.7f,
        )
        val older = analyzedPhoto(
            id = "p1",
            createdAt = now.minus(1, ChronoUnit.DAYS),
            overall = 70,
            lighting = 0.7f,
            composition = 0.65f,
            subject = 0.6f,
            background = 0.55f,
        )

        val result = DashboardProgressCalculator.calculate(listOf(older, latest), now)

        assertTrue(result is DashboardProgressState.Ready)
        val metrics = (result as DashboardProgressState.Ready).metrics
        assertEquals(8f, metrics.overallAverage, 0.01f)
        assertTrue(metrics.hasTrendData)
        assertEquals(2f, metrics.trends.overall, 0.01f)
        assertEquals(2, metrics.analyzedCount)
    }

    @Test
    fun calculate_weeklyTrend_whenBothWeeksHavePhotos() {
        val thisWeek = analyzedPhoto(
            id = "p-this",
            createdAt = now.minus(2, ChronoUnit.DAYS),
            overall = 90,
            lighting = 0.9f,
            composition = 0.85f,
            subject = 0.8f,
            background = 0.75f,
        )
        val lastWeek = analyzedPhoto(
            id = "p-last",
            createdAt = now.minus(10, ChronoUnit.DAYS),
            overall = 70,
            lighting = 0.7f,
            composition = 0.65f,
            subject = 0.6f,
            background = 0.55f,
        )

        val result = DashboardProgressCalculator.calculate(listOf(lastWeek, thisWeek), now)

        val metrics = when (result) {
            is DashboardProgressState.Ready -> result.metrics
            is DashboardProgressState.InsufficientData -> result.metrics
            DashboardProgressState.Empty -> error("Expected metrics")
        }
        assertEquals(2f, metrics.weeklyTrend!!, 0.01f)
        assertTrue(metrics.hasWeeklyTrendData)
        assertTrue(metrics.mostImprovedSkill != null)
    }

    @Test
    fun calculate_ignoresPhotosWithoutSuccessfulEvaluation() {
        val photo = CapturedPhoto(
            id = "p1",
            filePath = "/files/photos/p1.jpg",
            evaluation = PhotoEvaluation(analysisStatus = "idle"),
        )

        val result = DashboardProgressCalculator.calculate(listOf(photo), now)

        assertTrue(result is DashboardProgressState.Empty)
    }

    private fun analyzedPhoto(
        id: String,
        createdAt: Instant,
        overall: Int,
        lighting: Float,
        composition: Float,
        subject: Float,
        background: Float,
    ): CapturedPhoto {
        return CapturedPhoto(
            id = id,
            filePath = "/files/photos/$id.jpg",
            createdAt = createdAt,
            metadata = CaptureMetadata(captureMode = "AUTO"),
            evaluation = PhotoEvaluation(
                overallScore = overall,
                lightingScore = lighting,
                compositionScore = composition,
                subjectScore = subject,
                backgroundScore = background,
                shortComment = "Nhận xét ngắn.",
                analysisStatus = "success",
                createdAt = createdAt,
                provider = "fake",
            ),
        )
    }
}
