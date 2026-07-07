package com.xaesthetic.app.presentation.review

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.components.XCard
import com.xaesthetic.app.presentation.design.components.XMetricBar
import com.xaesthetic.app.presentation.design.components.XScoreBadge
import com.xaesthetic.app.presentation.design.xSurfaceColors

@Composable
fun ReviewScreen(
    photoPath: String,
    onRetake: () -> Unit,
    onSave: (path: String, metadata: CaptureMetadata) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bitmap = remember(photoPath) {
        BitmapFactory.decodeFile(photoPath)?.asImageBitmap()
    }
    val colors = xSurfaceColors
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(XAestheticSpacing.spaceMd)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceMd),
    ) {
        Text(
            text = "Xem lại ảnh",
            color = colors.textPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = XAestheticSpacing.spaceXs)
        )

        if (bitmap == null) {
            XCard {
                Text(
                    text = "Không thể tải ảnh đã chụp.",
                    color = colors.danger,
                    style = XAestheticTextStyle.body,
                )
            }
        } else {
            Image(
                bitmap = bitmap,
                contentDescription = "Captured photo",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .clip(XAestheticShapes.card)
                    .background(colors.surfaceSoft),
                contentScale = ContentScale.Crop,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Chẩn đoán thẩm mỹ",
                    color = colors.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Phân tích tự động bởi X-Aesthetic AI",
                    color = colors.textMuted,
                    style = XAestheticTextStyle.caption
                )
            }
            XScoreBadge(score = 8.2f, label = "Điểm số")
        }

        XCard {
            Column(verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)) {
                Text(
                    text = "Lời khuyên huấn luyện viên:",
                    color = colors.primary,
                    fontWeight = FontWeight.Medium,
                    style = XAestheticTextStyle.body
                )
                Text(
                    text = "Bố cục của bạn rất cân đối. Hãy thử điều chỉnh góc chụp thấp xuống một chút để tăng tính nghệ thuật cho bức ảnh tiếp theo.",
                    color = colors.textSecondary,
                    style = XAestheticTextStyle.body
                )
            }
        }

        XCard {
            Column(verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)) {
                Text(
                    text = "Chi tiết các chỉ số:",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Medium,
                    style = XAestheticTextStyle.body
                )
                XMetricBar(label = "Bố cục (Rule of Thirds)", value = 0.85f)
                XMetricBar(label = "Ánh sáng (Exposure)", value = 0.78f)
                XMetricBar(label = "Độ nét chủ thể (Focus)", value = 0.82f)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)
        ) {
            OutlinedButton(
                onClick = onRetake,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textSecondary)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Chụp lại",
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("Chụp lại")
            }

            Button(
                onClick = { onSave(photoPath, CaptureMetadata()) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.surface)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Lưu",
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("Lưu ảnh")
            }
        }
    }
}
