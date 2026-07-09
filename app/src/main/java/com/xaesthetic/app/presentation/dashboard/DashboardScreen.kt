package com.xaesthetic.app.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xaesthetic.app.domain.DashboardProgressState
import com.xaesthetic.app.domain.SkillFactor
import com.xaesthetic.app.presentation.dashboard.components.FactorGrid
import com.xaesthetic.app.presentation.dashboard.components.QuestChallengeCard
import com.xaesthetic.app.presentation.dashboard.components.RecentPhotosRow
import com.xaesthetic.app.presentation.dashboard.components.StreakHeader
import com.xaesthetic.app.presentation.dashboard.components.XRadarChart
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.components.XCard
import com.xaesthetic.app.presentation.design.xSurfaceColors
import com.xaesthetic.app.presentation.navigation.AppDestination
import com.xaesthetic.app.presentation.navigation.AppViewModel

import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import com.xaesthetic.app.presentation.dashboard.components.ApiKeySettingsDialog

@Composable
fun DashboardScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier,
) {
    val colors = xSurfaceColors
    val dashboardProgress by viewModel.dashboardProgress.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    var showSettingsDialog by remember { mutableStateOf(false) }

    val streakCount = when (val state = dashboardProgress) {
        is DashboardProgressState.Empty -> 0
        is DashboardProgressState.InsufficientData -> state.metrics.streakCount
        is DashboardProgressState.Ready -> state.metrics.streakCount
    }

    if (showSettingsDialog) {
        ApiKeySettingsDialog(
            currentApiKey = viewModel.getApiKey(),
            onSave = { viewModel.saveApiKey(it) },
            onDismiss = { showSettingsDialog = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        StreakHeader(
            streakCount = streakCount,
            onSettingsClick = { showSettingsDialog = true },
            modifier = Modifier.fillMaxWidth()
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = XAestheticSpacing.spaceMd, vertical = XAestheticSpacing.spaceSm),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            when (val state = dashboardProgress) {
                DashboardProgressState.Empty -> {
                    DashboardEmptyState(
                        onOpenCamera = { viewModel.setDestination(AppDestination.Camera) },
                    )
                }

                is DashboardProgressState.InsufficientData -> {
                    val metrics = state.metrics
                    DashboardMetricsContent(
                        overallScore = metrics.overallAverage,
                        lightingScore = metrics.lightingAverage,
                        compositionScore = metrics.compositionAverage,
                        subjectScore = metrics.subjectAverage,
                        backgroundScore = metrics.backgroundAverage,
                        lightingTrend = 0f,
                        compositionTrend = 0f,
                        subjectTrend = 0f,
                        backgroundTrend = 0f,
                        showTrends = false,
                        weakestSkill = metrics.weakestSkill,
                        weakestSkillScore = metrics.weakestSkill?.let { skill ->
                            skillScore(metrics, skill)
                        } ?: metrics.backgroundAverage,
                        latestShortComment = metrics.latestShortComment,
                        recentPhotos = metrics.recentPhotos,
                        onPracticeClick = { viewModel.setDestination(AppDestination.Camera) },
                        onViewAllClick = { viewModel.setDestination(AppDestination.Gallery) },
                    )
                    DashboardInsufficientDataBanner()
                }

                is DashboardProgressState.Ready -> {
                    val metrics = state.metrics
                    val trends = metrics.trends
                    DashboardMetricsContent(
                        overallScore = metrics.overallAverage,
                        lightingScore = metrics.lightingAverage,
                        compositionScore = metrics.compositionAverage,
                        subjectScore = metrics.subjectAverage,
                        backgroundScore = metrics.backgroundAverage,
                        lightingTrend = trends.lighting,
                        compositionTrend = trends.composition,
                        subjectTrend = trends.subject,
                        backgroundTrend = trends.background,
                        showTrends = metrics.hasTrendData,
                        weakestSkill = metrics.weakestSkill,
                        weakestSkillScore = metrics.weakestSkill?.let { skill ->
                            skillScore(metrics, skill)
                        } ?: metrics.backgroundAverage,
                        latestShortComment = metrics.latestShortComment,
                        recentPhotos = metrics.recentPhotos,
                        onPracticeClick = { viewModel.setDestination(AppDestination.Camera) },
                        onViewAllClick = { viewModel.setDestination(AppDestination.Gallery) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardMetricsContent(
    overallScore: Float,
    lightingScore: Float,
    compositionScore: Float,
    subjectScore: Float,
    backgroundScore: Float,
    lightingTrend: Float,
    compositionTrend: Float,
    subjectTrend: Float,
    backgroundTrend: Float,
    showTrends: Boolean,
    weakestSkill: SkillFactor?,
    weakestSkillScore: Float,
    latestShortComment: String?,
    recentPhotos: List<com.xaesthetic.app.domain.CapturedPhoto>,
    onPracticeClick: () -> Unit,
    onViewAllClick: () -> Unit,
) {
    val colors = xSurfaceColors

    XCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Phân bổ kỹ năng",
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Biểu đồ Radar",
                        color = colors.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(colors.primarySoft, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            XRadarChart(
                overallScore = overallScore,
                lightingScore = lightingScore,
                compositionScore = compositionScore,
                subjectScore = subjectScore,
                backgroundScore = backgroundScore
            )
        }
    }

    FactorGrid(
        lightingScore = lightingScore,
        compositionScore = compositionScore,
        subjectScore = subjectScore,
        backgroundScore = backgroundScore,
        lightingTrend = if (showTrends) lightingTrend else 0f,
        compositionTrend = if (showTrends) compositionTrend else 0f,
        subjectTrend = if (showTrends) subjectTrend else 0f,
        backgroundTrend = if (showTrends) backgroundTrend else 0f,
    )

    QuestChallengeCard(
        skillLabel = weakestSkill?.labelVi ?: SkillFactor.BACKGROUND.labelVi,
        currentSkillScore = weakestSkillScore,
        shortComment = latestShortComment,
        onPracticeClick = onPracticeClick,
    )

    if (recentPhotos.isNotEmpty()) {
        RecentPhotosRow(
            photos = recentPhotos,
            onViewAllClick = onViewAllClick,
        )
    }
}

private fun skillScore(
    metrics: com.xaesthetic.app.domain.DashboardProgressMetrics,
    skill: SkillFactor,
): Float {
    return when (skill) {
        SkillFactor.LIGHTING -> metrics.lightingAverage
        SkillFactor.COMPOSITION -> metrics.compositionAverage
        SkillFactor.SUBJECT -> metrics.subjectAverage
        SkillFactor.BACKGROUND -> metrics.backgroundAverage
    }
}
