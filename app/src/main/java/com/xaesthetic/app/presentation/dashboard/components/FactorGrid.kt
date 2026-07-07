package com.xaesthetic.app.presentation.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.presentation.design.xSurfaceColors
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FactorGrid(
    lightingScore: Float,
    compositionScore: Float,
    subjectScore: Float,
    backgroundScore: Float,
    lightingTrend: Float,
    compositionTrend: Float,
    subjectTrend: Float,
    backgroundTrend: Float,
    modifier: Modifier = Modifier,
) {
    val colors = xSurfaceColors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "CẢI THIỆN KỸ NĂNG",
            color = colors.primary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        // 2x2 Grid using FlowRow
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            maxItemsInEachRow = 2,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val itemModifier = Modifier
                .weight(1f)
                .background(colors.surface, shape = RoundedCornerShape(16.dp))
                .border(1.dp, colors.border.copy(alpha = 0.4f), shape = RoundedCornerShape(16.dp))
                .padding(12.dp)

            FactorGridItem(
                icon = Icons.Default.LightMode,
                label = "Ánh sáng",
                score = lightingScore,
                trend = lightingTrend,
                modifier = itemModifier
            )
            FactorGridItem(
                icon = Icons.Default.GridView,
                label = "Bố cục",
                score = compositionScore,
                trend = compositionTrend,
                modifier = itemModifier
            )
            FactorGridItem(
                icon = Icons.Default.CenterFocusStrong,
                label = "Chủ thể",
                score = subjectScore,
                trend = subjectTrend,
                modifier = itemModifier
            )
            FactorGridItem(
                icon = Icons.Default.Landscape,
                label = "Hậu cảnh",
                score = backgroundScore,
                trend = backgroundTrend,
                modifier = itemModifier
            )
        }
    }
}

@Composable
private fun FactorGridItem(
    icon: ImageVector,
    label: String,
    score: Float,
    trend: Float,
    modifier: Modifier = Modifier,
) {
    val colors = xSurfaceColors

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = colors.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label.uppercase(Locale.getDefault()),
                color = colors.textSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = String.format(Locale.US, "%.1f", score * 10f),
                color = colors.primary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            // Trend indicator badge
            if (trend != 0f) {
                val isPositive = trend > 0f
                val formattedTrend = String.format(Locale.US, "%s%.1f", if (isPositive) "+" else "", trend * 10f)
                val trendColor = if (isPositive) colors.success else colors.danger
                val arrow = if (isPositive) "▲" else "▼"
                Text(
                    text = "$arrow $formattedTrend",
                    color = trendColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}
