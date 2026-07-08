package com.xaesthetic.app.presentation.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.domain.PhotoEvaluation
import com.xaesthetic.app.domain.isAnalysisFailed
import com.xaesthetic.app.domain.isAnalysisInProgress
import com.xaesthetic.app.domain.isAnalysisPendingOrQueued
import com.xaesthetic.app.domain.isSuccessfulAnalysis
import com.xaesthetic.app.presentation.design.xSurfaceColors
import java.util.Locale

@Composable
fun PhotoAnalysisBadge(
    evaluation: PhotoEvaluation?,
    modifier: Modifier = Modifier,
    onRetryClick: (() -> Unit)? = null,
) {
    val colors = xSurfaceColors

    when {
        evaluation.isSuccessfulAnalysis() -> {
            val score = evaluation?.overallScore ?: return
            Box(
                modifier = modifier
                    .size(24.dp)
                    .background(colors.surface.copy(alpha = 0.82f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = String.format(Locale.US, "%.1f", score.toFloat() / 10f),
                    color = colors.primary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        evaluation.isAnalysisInProgress() || evaluation.isAnalysisPendingOrQueued() -> {
            Box(
                modifier = modifier
                    .background(colors.surface.copy(alpha = 0.82f), CircleShape)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (evaluation.isAnalysisPendingOrQueued()) {
                    Text(
                        text = "…",
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                } else {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        color = colors.primary,
                        strokeWidth = 2.dp,
                    )
                }
            }
        }

        evaluation.isAnalysisFailed() -> {
            Box(
                modifier = modifier
                    .background(colors.danger.copy(alpha = 0.15f), CircleShape)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .then(
                        if (onRetryClick != null) {
                            Modifier.clickable(onClick = onRetryClick)
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "!",
                    color = colors.danger,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
