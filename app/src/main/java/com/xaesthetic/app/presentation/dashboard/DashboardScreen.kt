package com.xaesthetic.app.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.components.XCard
import com.xaesthetic.app.presentation.design.components.XMetricBar
import com.xaesthetic.app.presentation.design.components.XScoreBadge
import com.xaesthetic.app.presentation.design.components.XScoreBadgeSize
import com.xaesthetic.app.presentation.design.xSurfaceColors
import com.xaesthetic.app.presentation.gallery.AsyncImage
import com.xaesthetic.app.presentation.navigation.AppViewModel

@Composable
fun DashboardScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier,
) {
    val colors = xSurfaceColors
    val photos by viewModel.photos.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(XAestheticSpacing.spaceMd)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceMd)
    ) {
        // Title
        Text(
            text = "Tiến bộ",
            color = colors.textPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = XAestheticSpacing.spaceXs)
        )

        // Overall Score card
        XCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Điểm số tuần này",
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Bạn đã cải thiện kỹ năng bố cục đáng kể trong tuần này. Hãy tiếp tục phát huy!",
                        color = colors.textSecondary,
                        style = XAestheticTextStyle.body
                    )
                }
                Spacer(modifier = Modifier.padding(horizontal = XAestheticSpacing.spaceSm))
                XScoreBadge(score = 8.4f, size = XScoreBadgeSize.Medium)
            }
        }

        // Skill analysis breakdown
        Text(
            text = "Phân tích kỹ năng",
            color = colors.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        XCard {
            Column(verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)) {
                XMetricBar(label = "Bố cục (Composition)", value = 0.84f)
                XMetricBar(label = "Ánh sáng (Lighting)", value = 0.76f)
                XMetricBar(label = "Chủ thể chính (Subject Focus)", value = 0.81f)
                XMetricBar(label = "Phông nền (Background Contrast)", value = 0.72f)
            }
        }

        // Suggested Challenge Card
        Text(
            text = "Thử thách gợi ý",
            color = colors.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        XCard {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Bóng râm nghệ thuật (Shadow Play)",
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                    style = XAestheticTextStyle.body
                )
                Text(
                    text = "Hãy thử chụp 3 bức ảnh tập trung vào độ tương phản cao giữa ánh sáng mặt trời và bóng râm lúc chiều tà.",
                    color = colors.textSecondary,
                    style = XAestheticTextStyle.body
                )
            }
        }

        // Recent Photos Strip
        if (photos.isNotEmpty()) {
            Text(
                text = "Ảnh gần đây",
                color = colors.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)
            ) {
                items(photos.take(5)) { photo ->
                    AsyncImage(
                        url = photo.filePath,
                        contentDescription = "Recent photo",
                        modifier = Modifier
                            .size(100.dp)
                            .clip(XAestheticShapes.thumbnail)
                    )
                }
            }
        }
    }
}
