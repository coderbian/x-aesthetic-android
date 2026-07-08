package com.xaesthetic.app.presentation.review

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.xSurfaceColors
import java.util.Locale

@Composable
fun ReviewScreen(
    photoPath: String,
    captureMetadata: CaptureMetadata,
    onRetake: () -> Unit,
    onSave: (path: String, metadata: CaptureMetadata) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bitmap = remember(photoPath) {
        com.xaesthetic.app.core.BitmapUtils.loadRotatedBitmap(photoPath)?.asImageBitmap()
    }
    val colors = xSurfaceColors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Custom Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface.copy(alpha = 0.7f))
                .statusBarsPadding()
                .padding(horizontal = XAestheticSpacing.spaceSm, vertical = 0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onRetake) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
            }
            Text(
                text = "Xem lại ảnh",
                color = colors.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = XAestheticSpacing.spaceSm)
            )
        }

        // Photo Viewport Box (takes up all remaining space between top and bottom bars)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap == null) {
                Text(
                    text = "Không thể tải ảnh đã chụp.",
                    color = colors.danger,
                    fontWeight = FontWeight.Medium
                )
            } else {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Captured photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }

        // Glassmorphic details card sitting directly below the photo viewport (non-overlapping)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = XAestheticSpacing.spaceMd, vertical = XAestheticSpacing.spaceSm)
                .background(
                    colors.surface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(16.dp)
                )
                .border(
                    width = 1.dp,
                    color = colors.border.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = XAestheticSpacing.spaceMd, vertical = 12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // Header of details card (Overall score only)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 2.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "8.2",
                        color = colors.primary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "OVERALL SCORE",
                        color = colors.textMuted,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }

                // AI Advice card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.primary.copy(alpha = 0.05f), shape = RoundedCornerShape(10.dp))
                        .border(1.dp, colors.primary.copy(alpha = 0.1f), shape = RoundedCornerShape(10.dp))
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "AI ADVICE",
                            color = colors.primary,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Bố cục của bạn rất cân đối. Hãy thử điều chỉnh góc chụp thấp xuống một chút để tăng tính nghệ thuật cho bức ảnh tiếp theo.",
                            color = colors.textSecondary,
                            fontSize = 11.sp,
                            lineHeight = 13.sp
                        )
                    }
                }

                // Grid of metrics (2 columns, always visible)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            MetricItem(name = "composition", value = 0.85f)
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            MetricItem(name = "lighting", value = 0.78f)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            MetricItem(name = "subject", value = 0.82f)
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            MetricItem(name = "background", value = 0.75f)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Bottom actions: Chụp lại & Lưu ảnh
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)
                ) {
                    OutlinedButton(
                        onClick = onRetake,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textSecondary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Chụp lại",
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text("Chụp lại")
                    }

                    Button(
                        onClick = { onSave(photoPath, captureMetadata) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.surface),
                        shape = RoundedCornerShape(12.dp)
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
    }
}

@Composable
private fun MetricItem(name: String, value: Float) {
    val colors = xSurfaceColors
    val displayName = when (name) {
        "composition" -> "Bố cục"
        "lighting" -> "Ánh sáng"
        "subject" -> "Chủ thể"
        "background" -> "Hậu cảnh"
        else -> name.replaceFirstChar { it.uppercase() }
    }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = displayName, color = colors.textMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(text = String.format(Locale.US, "%.1f", value * 10f), color = colors.primary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = value,
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape),
            color = colors.primary,
            trackColor = colors.surfaceSoft
        )
    }
}
