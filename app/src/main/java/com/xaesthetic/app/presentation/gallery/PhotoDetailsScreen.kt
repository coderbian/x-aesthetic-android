package com.xaesthetic.app.presentation.gallery

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.material.icons.filled.Image as ImageIcon
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.isAnalysisFailed
import com.xaesthetic.app.domain.isAnalysisInProgress
import com.xaesthetic.app.domain.isSuccessfulAnalysis
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.xSurfaceColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val detailsBitmapCache = mutableMapOf<String, Bitmap>()

@Composable
private fun DetailsAsyncImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val colors = xSurfaceColors
    var bitmap by remember(url) { mutableStateOf<Bitmap?>(detailsBitmapCache[url]) }
    var isLoading by remember(url) { mutableStateOf(bitmap == null) }
    var isError by remember(url) { mutableStateOf(false) }

    LaunchedEffect(url) {
        if (bitmap != null) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            try {
                if (url.startsWith("http")) {
                    val connection = URL(url).openConnection() as HttpURLConnection
                    connection.connectTimeout = 8000
                    connection.readTimeout = 8000
                    connection.doInput = true
                    val inputStream = connection.inputStream
                    val decoded = BitmapFactory.decodeStream(inputStream)
                    if (decoded != null) {
                        detailsBitmapCache[url] = decoded
                        bitmap = decoded
                    } else {
                        isError = true
                    }
                } else {
                    val file = File(url)
                    if (file.exists()) {
                        val decoded = com.xaesthetic.app.core.BitmapUtils.loadRotatedBitmap(url)
                        if (decoded != null) {
                            detailsBitmapCache[url] = decoded
                            bitmap = decoded
                        } else {
                            isError = true
                        }
                    } else {
                        isError = true
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                isError = true
            } finally {
                isLoading = false
            }
        }
    }

    Box(
        modifier = modifier.background(colors.surfaceSoft),
        contentAlignment = Alignment.Center
    ) {
        val currentBitmap = bitmap
        if (currentBitmap != null) {
            Image(
                bitmap = currentBitmap.asImageBitmap(),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale
            )
        } else if (isLoading) {
            CircularProgressIndicator(color = colors.primary, modifier = Modifier.size(24.dp))
        } else if (isError) {
            Icon(
                imageVector = Icons.Default.ImageIcon,
                contentDescription = "Lỗi tải ảnh",
                tint = colors.textMuted
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PhotoDetailsPagerScreen(
    photos: List<CapturedPhoto>,
    initialIndex: Int,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDelete: (String) -> Unit,
    onRetryAnalysis: (String) -> Unit = {},
) {
    val colors = xSurfaceColors
    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { photos.size }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    if (dragAmount.y > 60) {
                        onBack()
                    }
                }
            }
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            if (page in photos.indices) {
                val photo = photos[page]
                PhotoDetailsContent(
                    photo = photo,
                    onBack = onBack,
                    onToggleFavorite = onToggleFavorite,
                    onDelete = onDelete,
                    onRetryAnalysis = onRetryAnalysis,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoDetailsContent(
    photo: CapturedPhoto,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDelete: (String) -> Unit,
    onRetryAnalysis: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val colors = xSurfaceColors
    val formattedDate = remember(photo.createdAt) {
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            .withLocale(Locale.getDefault())
            .withZone(ZoneId.systemDefault())
            .format(photo.createdAt)
    }

    var isMenuExpanded by remember { mutableStateOf(false) }
    var isDetailsExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Fullscreen Image Section
        DetailsAsyncImage(
            url = photo.filePath,
            contentDescription = photo.evaluation?.summary ?: "Details photo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        // Custom Header Bar overlaid at TopCenter
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(colors.surface.copy(alpha = 0.7f))
                .statusBarsPadding()
                .padding(horizontal = XAestheticSpacing.spaceMd, vertical = XAestheticSpacing.spaceSm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
            }
            Text(
                text = "Chi tiết ảnh",
                color = colors.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = XAestheticSpacing.spaceSm)
            )
            Spacer(modifier = Modifier.weight(1f))
            // Share Button
            IconButton(onClick = {
                Toast.makeText(context, "Đã sao chép liên kết chia sẻ!", Toast.LENGTH_SHORT).show()
            }) {
                Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = colors.textPrimary)
            }
            // More menu Button
            Box {
                IconButton(onClick = { isMenuExpanded = !isMenuExpanded }) {
                    Icon(imageVector = Icons.Default.MoreVert, contentDescription = "More", tint = colors.textPrimary)
                }
                DropdownMenu(
                    expanded = isMenuExpanded,
                    onDismissRequest = { isMenuExpanded = false },
                    modifier = Modifier.background(colors.surface)
                ) {
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Xem chi tiết thông số", color = colors.textPrimary, fontSize = 14.sp)
                            }
                        },
                        onClick = {
                            isDetailsExpanded = true
                            isMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = colors.danger, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Xóa ảnh", color = colors.danger, fontSize = 14.sp)
                            }
                        },
                        onClick = {
                            onDelete(photo.id)
                            isMenuExpanded = false
                        }
                    )
                }
            }
        }

        // Translucent glass overlay card aligned at the bottom overlaying the fullscreen photo
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(XAestheticSpacing.spaceMd)
                .background(
                    colors.surface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(16.dp)
                )
                .border(
                    width = 1.dp,
                    color = colors.border.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(XAestheticSpacing.spaceMd)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)) {
                when {
                    photo.evaluation.isSuccessfulAnalysis() -> {
                        val eval = photo.evaluation!!
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = XAestheticSpacing.spaceXs),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.1f", (eval.overallScore ?: 0).toFloat() / 10f),
                                color = colors.primary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "OVERALL SCORE",
                                color = colors.textMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.primary.copy(alpha = 0.05f), shape = RoundedCornerShape(12.dp))
                                .border(1.dp, colors.primary.copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "AI ADVICE",
                                    color = colors.primary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = eval.summary.ifBlank { eval.detailedComment },
                                    color = colors.textSecondary,
                                    fontSize = 13.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        if (eval.metrics.isNotEmpty()) {
                            val metricsList = eval.metrics.toList()
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (i in metricsList.indices step 2) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            val (name, value) = metricsList[i]
                                            MetricItem(name = name, value = value)
                                        }
                                        if (i + 1 < metricsList.size) {
                                            Box(modifier = Modifier.weight(1f)) {
                                                val (name, value) = metricsList[i + 1]
                                                MetricItem(name = name, value = value)
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    photo.evaluation.isAnalysisInProgress() -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = colors.primary,
                                strokeWidth = 2.dp,
                            )
                            Text(
                                text = "Đang phân tích ảnh…",
                                color = colors.textSecondary,
                                fontSize = 14.sp,
                            )
                        }
                    }

                    photo.evaluation.isAnalysisFailed() -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = photo.evaluation?.shortComment ?: "Phân tích thất bại.",
                                color = colors.danger,
                                fontSize = 14.sp,
                            )
                            TextButton(onClick = { onRetryAnalysis(photo.id) }) {
                                Text(
                                    text = "Thử lại phân tích",
                                    color = colors.primary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = "Phân tích đang chờ xử lý.",
                            color = colors.textSecondary,
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }

        // Pop-up ModalBottomSheet for Metadata details only (No metrics)
        if (isDetailsExpanded) {
            ModalBottomSheet(
                onDismissRequest = { isDetailsExpanded = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = colors.surface,
                contentColor = colors.textPrimary
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = XAestheticSpacing.spaceMd, vertical = XAestheticSpacing.spaceSm),
                    verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceMd)
                ) {
                    Text(
                        text = "Thông tin chi tiết",
                        color = colors.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // 2-column Metadata grid (Technical information only)
                    Column(verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)
                        ) {
                            MetadataCard(
                                icon = Icons.Default.DateRange,
                                label = "Ngày chụp",
                                value = formattedDate,
                                modifier = Modifier.weight(1f)
                            )
                            MetadataCard(
                                icon = Icons.Default.Crop,
                                label = "Độ phân giải",
                                value = "${photo.metadata.aspectRatio ?: "3:4"} • 12.2 MP",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)
                        ) {
                            MetadataCard(
                                icon = Icons.Default.Tune,
                                label = "Chế độ chụp",
                                value = photo.metadata.captureMode ?: "Tự động",
                                modifier = Modifier.weight(1f)
                            )
                            MetadataCard(
                                icon = Icons.Default.Place,
                                label = "Vị trí",
                                value = photo.metadata.contextLabel ?: "Chưa xác định",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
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
            Text(text = displayName, color = colors.textMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(text = String.format(Locale.US, "%.1f", value * 10f), color = colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        androidx.compose.material3.LinearProgressIndicator(
            progress = value,
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape),
            color = colors.primary,
            trackColor = colors.surfaceSoft
        )
    }
}

@Composable
private fun MetadataCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = xSurfaceColors
    Row(
        modifier = modifier
            .background(colors.surfaceSoft, shape = RoundedCornerShape(12.dp))
            .border(1.dp, colors.border.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp))
            .padding(XAestheticSpacing.spaceSm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(24.dp)
        )
        Column {
            Text(text = label, color = colors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}
