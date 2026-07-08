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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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

@Composable
fun DashboardScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier,
) {
    val colors = xSurfaceColors
    val photos by viewModel.photos.collectAsStateWithLifecycle()
    val streakCount by viewModel.streakCount.collectAsStateWithLifecycle()
    val overallScore by viewModel.overallScore.collectAsStateWithLifecycle()
    val compositionScore by viewModel.compositionScore.collectAsStateWithLifecycle()
    val lightingScore by viewModel.lightingScore.collectAsStateWithLifecycle()
    val subjectScore by viewModel.subjectScore.collectAsStateWithLifecycle()
    val backgroundScore by viewModel.backgroundScore.collectAsStateWithLifecycle()

    val compositionTrend by viewModel.compositionTrend.collectAsStateWithLifecycle()
    val lightingTrend by viewModel.lightingTrend.collectAsStateWithLifecycle()
    val subjectTrend by viewModel.subjectTrend.collectAsStateWithLifecycle()
    val backgroundTrend by viewModel.backgroundTrend.collectAsStateWithLifecycle()

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Top streak and notification header
        StreakHeader(
            streakCount = streakCount,
            modifier = Modifier.fillMaxWidth()
        )

        // Scrollable content area
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = XAestheticSpacing.spaceMd, vertical = XAestheticSpacing.spaceSm),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Skill Radar Card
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

            // 2. Factor Skill Grid (2x2 grid)
            FactorGrid(
                lightingScore = lightingScore,
                compositionScore = compositionScore,
                subjectScore = subjectScore,
                backgroundScore = backgroundScore,
                lightingTrend = lightingTrend,
                compositionTrend = compositionTrend,
                subjectTrend = subjectTrend,
                backgroundTrend = backgroundTrend
            )

            // 3. Quest / Daily Challenge Card
            QuestChallengeCard(
                currentBackgroundScore = backgroundScore,
                onPracticeClick = {
                    viewModel.setDestination(AppDestination.Camera)
                }
            )

            // 4. Recent Photos list
            if (photos.isNotEmpty()) {
                RecentPhotosRow(
                    photos = photos,
                    onViewAllClick = {
                        viewModel.setDestination(AppDestination.Gallery)
                    }
                )
            }
        }
    }
}
