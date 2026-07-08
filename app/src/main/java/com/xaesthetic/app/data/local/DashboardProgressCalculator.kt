package com.xaesthetic.app.data.local

import com.xaesthetic.app.domain.AnalysisStatus
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.DashboardProgressMetrics
import com.xaesthetic.app.domain.DashboardProgressState
import com.xaesthetic.app.domain.DashboardSkillTrends
import com.xaesthetic.app.domain.SkillFactor
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

object DashboardProgressCalculator {

    private const val MIN_PHOTOS_FOR_TRENDS = 2
    private const val RECENT_PHOTOS_LIMIT = 6

    fun calculate(photos: List<CapturedPhoto>, now: Instant = Instant.now()): DashboardProgressState {
        val analyzed = photos
            .filter { it.evaluation?.analysisStatus == AnalysisStatus.SUCCESS }
            .sortedByDescending { it.createdAt }

        if (analyzed.isEmpty()) {
            return DashboardProgressState.Empty
        }

        val metrics = buildMetrics(analyzed, now)
        return if (analyzed.size >= MIN_PHOTOS_FOR_TRENDS && metrics.hasTrendData) {
            DashboardProgressState.Ready(metrics)
        } else {
            DashboardProgressState.InsufficientData(metrics)
        }
    }

    private fun buildMetrics(analyzed: List<CapturedPhoto>, now: Instant): DashboardProgressMetrics {
        val overallAverage = average(analyzed) { (it.evaluation?.overallScore ?: 0) / 10f }
        val lightingAverage = average(analyzed) { it.evaluation?.lightingScore ?: 0f }
        val compositionAverage = average(analyzed) { it.evaluation?.compositionScore ?: 0f }
        val subjectAverage = average(analyzed) { it.evaluation?.subjectScore ?: 0f }
        val backgroundAverage = average(analyzed) { it.evaluation?.backgroundScore ?: 0f }

        val skillAverages = mapOf(
            SkillFactor.LIGHTING to lightingAverage,
            SkillFactor.COMPOSITION to compositionAverage,
            SkillFactor.SUBJECT to subjectAverage,
            SkillFactor.BACKGROUND to backgroundAverage,
        )
        val weakestSkill = skillAverages.minByOrNull { it.value }?.key

        val trends = computeLatestVsPriorTrends(analyzed)
        val hasTrendData = analyzed.size >= MIN_PHOTOS_FOR_TRENDS &&
            analyzed.drop(1).any { it.evaluation != null }

        val zone = ZoneId.systemDefault()
        val today = now.atZone(zone).toLocalDate()
        val thisWeek = analyzed.filter { photo ->
            val days = ChronoUnit.DAYS.between(photo.createdAt.atZone(zone).toLocalDate(), today)
            days in 0..6
        }
        val lastWeek = analyzed.filter { photo ->
            val days = ChronoUnit.DAYS.between(photo.createdAt.atZone(zone).toLocalDate(), today)
            days in 7..13
        }

        val weeklyTrend = if (thisWeek.isNotEmpty() && lastWeek.isNotEmpty()) {
            average(thisWeek) { (it.evaluation?.overallScore ?: 0) / 10f } -
                average(lastWeek) { (it.evaluation?.overallScore ?: 0) / 10f }
        } else {
            null
        }

        val mostImproved = if (thisWeek.isNotEmpty() && lastWeek.isNotEmpty()) {
            val deltas = SkillFactor.entries.associateWith { skill ->
                weekAverage(thisWeek, skill) - weekAverage(lastWeek, skill)
            }
            deltas.maxByOrNull { it.value }?.let { (skill, delta) ->
                skill to delta
            }
        } else {
            null
        }

        return DashboardProgressMetrics(
            overallAverage = overallAverage,
            lightingAverage = lightingAverage,
            compositionAverage = compositionAverage,
            subjectAverage = subjectAverage,
            backgroundAverage = backgroundAverage,
            trends = trends,
            weeklyTrend = weeklyTrend,
            mostImprovedSkill = mostImproved?.first,
            mostImprovedDelta = mostImproved?.second,
            weakestSkill = weakestSkill,
            recentPhotos = analyzed.take(RECENT_PHOTOS_LIMIT),
            latestShortComment = analyzed.firstOrNull()?.evaluation?.shortComment?.takeIf { it.isNotBlank() },
            analyzedCount = analyzed.size,
            streakCount = computeStreak(analyzed, today, zone),
            hasTrendData = hasTrendData,
            hasWeeklyTrendData = weeklyTrend != null,
        )
    }

    private fun computeLatestVsPriorTrends(analyzed: List<CapturedPhoto>): DashboardSkillTrends {
        if (analyzed.size < MIN_PHOTOS_FOR_TRENDS) {
            return DashboardSkillTrends()
        }

        val latest = analyzed.first().evaluation ?: return DashboardSkillTrends()
        val older = analyzed.drop(1)

        val olderOverall = average(older) { (it.evaluation?.overallScore ?: 0) / 10f }
        val olderLighting = average(older) { it.evaluation?.lightingScore ?: 0f }
        val olderComposition = average(older) { it.evaluation?.compositionScore ?: 0f }
        val olderSubject = average(older) { it.evaluation?.subjectScore ?: 0f }
        val olderBackground = average(older) { it.evaluation?.backgroundScore ?: 0f }

        return DashboardSkillTrends(
            overall = (latest.overallScore ?: 0) / 10f - olderOverall,
            lighting = latest.lightingScore - olderLighting,
            composition = latest.compositionScore - olderComposition,
            subject = latest.subjectScore - olderSubject,
            background = latest.backgroundScore - olderBackground,
        )
    }

    private fun weekAverage(photos: List<CapturedPhoto>, skill: SkillFactor): Float {
        return average(photos) { photo ->
            when (skill) {
                SkillFactor.LIGHTING -> photo.evaluation?.lightingScore ?: 0f
                SkillFactor.COMPOSITION -> photo.evaluation?.compositionScore ?: 0f
                SkillFactor.SUBJECT -> photo.evaluation?.subjectScore ?: 0f
                SkillFactor.BACKGROUND -> photo.evaluation?.backgroundScore ?: 0f
            }
        }
    }

    private fun computeStreak(
        analyzed: List<CapturedPhoto>,
        today: LocalDate,
        zone: ZoneId,
    ): Int {
        val daysWithPhotos = analyzed
            .map { it.createdAt.atZone(zone).toLocalDate() }
            .toSet()
        if (daysWithPhotos.isEmpty()) return 0

        var cursor = if (today in daysWithPhotos) today else today.minusDays(1)
        if (cursor !in daysWithPhotos) return 0

        var streak = 0
        while (cursor in daysWithPhotos) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    private inline fun average(
        photos: List<CapturedPhoto>,
        selector: (CapturedPhoto) -> Float,
    ): Float {
        if (photos.isEmpty()) return 0f
        return photos.sumOf { selector(it).toDouble() }.toFloat() / photos.size
    }
}
