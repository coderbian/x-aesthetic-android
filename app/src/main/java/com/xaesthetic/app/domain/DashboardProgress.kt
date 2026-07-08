package com.xaesthetic.app.domain

enum class SkillFactor {
    LIGHTING,
    COMPOSITION,
    SUBJECT,
    BACKGROUND,
    ;

    val labelVi: String
        get() = when (this) {
            LIGHTING -> "Ánh sáng"
            COMPOSITION -> "Bố cục"
            SUBJECT -> "Chủ thể"
            BACKGROUND -> "Hậu cảnh"
        }
}

data class DashboardSkillTrends(
    val overall: Float = 0f,
    val lighting: Float = 0f,
    val composition: Float = 0f,
    val subject: Float = 0f,
    val background: Float = 0f,
)

data class DashboardProgressMetrics(
    val overallAverage: Float,
    val lightingAverage: Float,
    val compositionAverage: Float,
    val subjectAverage: Float,
    val backgroundAverage: Float,
    val trends: DashboardSkillTrends = DashboardSkillTrends(),
    val weeklyTrend: Float? = null,
    val mostImprovedSkill: SkillFactor? = null,
    val mostImprovedDelta: Float? = null,
    val weakestSkill: SkillFactor? = null,
    val recentPhotos: List<CapturedPhoto> = emptyList(),
    val latestShortComment: String? = null,
    val analyzedCount: Int = 0,
    val streakCount: Int = 0,
    val hasTrendData: Boolean = false,
    val hasWeeklyTrendData: Boolean = false,
)

sealed interface DashboardProgressState {
    data object Empty : DashboardProgressState

    data class InsufficientData(
        val metrics: DashboardProgressMetrics,
    ) : DashboardProgressState

    data class Ready(
        val metrics: DashboardProgressMetrics,
    ) : DashboardProgressState
}
