package com.xaesthetic.app.presentation.review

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import com.xaesthetic.app.presentation.camera.AspectRatio
import com.xaesthetic.app.presentation.camera.computeViewfinderFrame
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.presentation.design.components.XChip
import com.xaesthetic.app.presentation.design.components.XChipVariant
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.xSurfaceColors
import com.xaesthetic.app.service.analysis.AnalysisPhase
import java.util.Locale

@Composable
fun ReviewScreen(
    photoPath: String,
    captureMetadata: CaptureMetadata,
    analysisState: ReviewAnalysisUiState,
    onRetake: () -> Unit,
    onBack: () -> Unit,
    onAnalyzeNow: (path: String, metadata: CaptureMetadata) -> Unit,
    onSaveAndAnalyzeLater: (path: String, metadata: CaptureMetadata) -> Unit,
    onFinishReview: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    isImportMode: Boolean = false,
    onDiscard: () -> Unit = {},
) {
    val bitmap = remember(photoPath) {
        com.xaesthetic.app.core.BitmapUtils.loadRotatedBitmap(photoPath)?.asImageBitmap()
    }
    val colors = xSurfaceColors
    val evaluation = analysisState.evaluation
    val isLoading = analysisState.isLoading
    val isError = analysisState.phase is AnalysisPhase.Error
    val showResults = evaluation != null && analysisState.phase is AnalysisPhase.Success

    val actionButtonFontSize = 13.sp

    var topBarHeightPx by remember { mutableFloatStateOf(0f) }
    var bottomBarHeightPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }

        if (bitmap == null) {
            Text(
                text = "Không thể tải ảnh đã chụp.",
                color = colors.danger,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.align(Alignment.Center),
            )
        } else {
            val parsedRatio = AspectRatio.entries.firstOrNull { it.label == captureMetadata.aspectRatio }
                ?: AspectRatio.ThreeFour

            val frame = remember(parsedRatio, screenWidthPx, screenHeightPx, captureMetadata) {
                computeViewfinderFrame(
                    aspectRatio = parsedRatio,
                    screenWidthPx = screenWidthPx,
                    screenHeightPx = screenHeightPx,
                    topBarHeightPx = captureMetadata.viewfinderTopBarHeightPx ?: 0f,
                    bottomBarHeightPx = captureMetadata.viewfinderBottomBarHeightPx ?: 0f,
                    bottomControlsHeightPx = captureMetadata.viewfinderBottomControlsHeightPx ?: 0f,
                    modeSelectorHeightPx = captureMetadata.viewfinderModeSelectorTopPx ?: 0f,
                )
            }

            val frameLeftDp = with(density) { frame.left.toDp() }
            val frameTopDp = with(density) { frame.top.toDp() }
            val frameWidthDp = with(density) { frame.width.toDp() }
            val frameHeightDp = with(density) { frame.height.toDp() }

            Image(
                bitmap = bitmap,
                contentDescription = "Captured photo",
                modifier = Modifier
                    .offset(x = frameLeftDp, y = frameTopDp)
                    .width(frameWidthDp)
                    .height(frameHeightDp),
                contentScale = ContentScale.Crop,
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(colors.surface.copy(alpha = 0.7f))
                .statusBarsPadding()
                .onGloballyPositioned { coordinates ->
                    topBarHeightPx = coordinates.size.height.toFloat()
                }
                .padding(horizontal = XAestheticSpacing.spaceSm, vertical = 0.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
            }
            Text(
                text = "Xem lại ảnh",
                color = colors.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = XAestheticSpacing.spaceSm),
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .onGloballyPositioned { coordinates ->
                    bottomBarHeightPx = coordinates.size.height.toFloat()
                }
                .padding(horizontal = XAestheticSpacing.spaceMd, vertical = XAestheticSpacing.spaceSm)
                .background(
                    colors.surface.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
                )
                .border(
                    width = 1.dp,
                    color = colors.border.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
                )
                .padding(horizontal = XAestheticSpacing.spaceMd, vertical = 12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when {
                    isLoading -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = colors.primary,
                                strokeWidth = 2.dp,
                            )
                            Text(
                                text = analysisStatusText(analysisState.phase),
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(CircleShape),
                            color = colors.primary,
                            trackColor = colors.surfaceSoft.copy(alpha = 0.5f),
                        )
                    }

                    isError -> {
                        Text(
                            text = (analysisState.phase as AnalysisPhase.Error).message,
                            color = colors.danger,
                            fontSize = 12.sp,
                        )
                        OutlinedButton(
                            onClick = onRetry,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Thử lại", fontSize = actionButtonFontSize)
                        }
                    }

                    showResults -> {
                        EvaluationResultsCard(evaluation = evaluation!!)
                    }
                }

                if (showResults || isLoading || isError) {
                    Spacer(modifier = Modifier.height(4.dp))
                }

                when {
                    analysisState.canFinishReview -> {
                        if (isImportMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm),
                            ) {
                                OutlinedButton(
                                    onClick = onDiscard,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.danger),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text("Bỏ qua", fontSize = actionButtonFontSize)
                                }

                                Button(
                                    onClick = onFinishReview,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.primary,
                                        contentColor = colors.surface,
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Lưu ảnh", fontSize = actionButtonFontSize)
                                }
                            }
                        } else {
                            Button(
                                onClick = onFinishReview,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.surface,
                                ),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                                Text("Xem thư viện", fontSize = actionButtonFontSize)
                            }
                        }
                    }

                    isLoading || isError -> Unit

                    else -> {
                        if (isImportMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm),
                            ) {
                                OutlinedButton(
                                    onClick = onDiscard,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textSecondary),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text("Hủy", fontSize = actionButtonFontSize)
                                }

                                Button(
                                    onClick = { onAnalyzeNow(photoPath, captureMetadata) },
                                    enabled = analysisState.canAnalyzeNow,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.primary,
                                        contentColor = colors.surface,
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(
                                        Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Phân tích", fontSize = actionButtonFontSize)
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm),
                            ) {
                                OutlinedButton(
                                    onClick = onRetake,
                                    modifier = Modifier.weight(1f),
                                    enabled = analysisState.canSaveAndAnalyzeLater,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textSecondary),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text("Chụp lại", fontSize = actionButtonFontSize)
                                }

                                Button(
                                    onClick = { onAnalyzeNow(photoPath, captureMetadata) },
                                    enabled = analysisState.canAnalyzeNow,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.primary,
                                        contentColor = colors.surface,
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(
                                        Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Phân tích", fontSize = actionButtonFontSize)
                                }
                            }

                            OutlinedButton(
                                onClick = { onSaveAndAnalyzeLater(photoPath, captureMetadata) },
                                enabled = analysisState.canSaveAndAnalyzeLater,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Default.SaveAlt, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Lưu & phân tích sau", fontSize = actionButtonFontSize)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EvaluationResultsCard(
    evaluation: com.xaesthetic.app.domain.PhotoEvaluation,
) {
    val colors = xSurfaceColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = String.format(
                Locale.US,
                "%.1f",
                (evaluation.overallScore ?: 0) / 10f,
            ),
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
        evaluation.contextLabel?.takeIf { it.isNotBlank() }?.let { category ->
            Spacer(modifier = Modifier.width(10.dp))
            XChip(
                text = category,
                onClick = {},
                variant = XChipVariant.Default
            )
        }
    }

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
                text = evaluation.shortComment.ifBlank { evaluation.detailedComment },
                color = colors.textSecondary,
                fontSize = 11.sp,
                lineHeight = 13.sp
            )
            evaluation.mainSuggestion?.let { suggestion ->
                Text(
                    text = suggestion,
                    color = colors.primary,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                MetricItem(name = "composition", value = evaluation.compositionScore)
            }
            Box(modifier = Modifier.weight(1f)) {
                MetricItem(name = "lighting", value = evaluation.lightingScore)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                MetricItem(name = "subject", value = evaluation.subjectScore)
            }
            Box(modifier = Modifier.weight(1f)) {
                MetricItem(name = "background", value = evaluation.backgroundScore)
            }
        }
    }
}

private fun analysisStatusText(phase: AnalysisPhase): String = when (phase) {
    AnalysisPhase.Preprocessing -> "Đang chuẩn bị ảnh..."
    AnalysisPhase.Analyzing -> "Đang phân tích ảnh..."
    AnalysisPhase.Retrying -> "Đang thử lại..."
    else -> "Đang xử lý..."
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
            progress = { value },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape),
            color = colors.primary,
            trackColor = colors.surfaceSoft
        )
    }
}
