package com.xaesthetic.app.presentation.gallery

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.material.icons.filled.Image as ImageIcon
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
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
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Iso
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ShutterSpeed
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.isAnalysisFailed
import com.xaesthetic.app.domain.isAnalysisInProgress
import com.xaesthetic.app.domain.isSuccessfulAnalysis
import com.xaesthetic.app.presentation.design.components.XChip
import com.xaesthetic.app.presentation.design.components.XChipVariant
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.xSurfaceColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.xaesthetic.app.presentation.gallery.CategoryTranslator.translateCategory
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
    isFromTrash: Boolean = false,
    onRestore: (String) -> Unit = {},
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
                    isFromTrash = isFromTrash,
                    onRestore = onRestore,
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
    isFromTrash: Boolean = false,
    onRestore: (String) -> Unit = {},
) {
    val colors = xSurfaceColors
    val formattedDate = remember(photo.createdAt) {
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            .withLocale(Locale.getDefault())
            .withZone(ZoneId.systemDefault())
            .format(photo.createdAt)
    }

    val metadataRows = remember(photo.metadata, formattedDate) {
        buildCaptureMetadataRows(photo.metadata, formattedDate)
    }

    var isMenuExpanded by remember { mutableStateOf(false) }
    var isDetailsExpanded by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    BackHandler(enabled = isDetailsExpanded) {
        isDetailsExpanded = false
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(if (isFromTrash) "Xóa vĩnh viễn" else "Xóa ảnh") },
            text = { Text(if (isFromTrash) "Ảnh này sẽ bị xóa hoàn toàn khỏi thiết bị và không thể khôi phục. Bạn có chắc chắn không?" else "Ảnh sẽ bị xóa vĩnh viễn. Bạn có chắc không?") },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Hủy", color = colors.textSecondary)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        isMenuExpanded = false
                        onDelete(photo.id)
                    },
                ) {
                    Text("Xóa", color = colors.danger)
                }
            },
        )
    }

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
                .padding(horizontal = XAestheticSpacing.spaceSm, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(44.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                text = "Chi tiết ảnh",
                color = colors.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 3.dp),
            )
            Spacer(modifier = Modifier.weight(1f))
            Box {
                IconButton(
                    onClick = { isMenuExpanded = !isMenuExpanded },
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(24.dp),
                    )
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
                    if (isFromTrash) {
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Khôi phục ảnh", color = colors.primary, fontSize = 14.sp)
                                }
                            },
                            onClick = {
                                isMenuExpanded = false
                                onRestore(photo.id)
                                onBack()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = colors.danger, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isFromTrash) "Xóa vĩnh viễn" else "Xóa ảnh", color = colors.danger, fontSize = 14.sp)
                            }
                        },
                        onClick = {
                            isMenuExpanded = false
                            showDeleteConfirm = true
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
                val hasSuccessfulAnalysis = photo.evaluation.isSuccessfulAnalysis()
                if (!isFromTrash && !hasSuccessfulAnalysis) {
                    PhotoDetailActions(
                        photo = photo,
                        onToggleFavorite = onToggleFavorite,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                when {
                    hasSuccessfulAnalysis -> {
                        val eval = photo.evaluation!!
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%.1f", (eval.overallScore ?: 0).toFloat() / 10f),
                                    color = colors.primary,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "OVERALL SCORE",
                                    color = colors.textMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp,
                                )
                                photo.metadata.contextLabel?.takeIf { it.isNotBlank() }?.let { category ->
                                    Spacer(modifier = Modifier.width(12.dp))
                                    XChip(
                                        text = translateCategory(category),
                                        onClick = {},
                                        variant = XChipVariant.Default
                                    )
                                }
                            }
                            if (!isFromTrash) {
                                PhotoDetailActions(
                                    photo = photo,
                                    onToggleFavorite = onToggleFavorite,
                                )
                            }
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
                if (isFromTrash) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                onRestore(photo.id)
                                onBack()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Khôi phục", color = Color.White)
                        }
                        Button(
                            onClick = { showDeleteConfirm = true },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.danger),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Xóa vĩnh viễn", color = Color.White)
                        }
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
                        text = "Thông số chụp",
                        color = colors.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)) {
                        metadataRows.chunked(2).forEach { rowPair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm),
                            ) {
                                rowPair.forEach { (label, value) ->
                                    MetadataCard(
                                        icon = metadataIconFor(label),
                                        label = label,
                                        value = value,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (rowPair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun PhotoDetailActions(
    photo: CapturedPhoto,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = xSurfaceColors
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (photo.isDownloaded) {
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.DownloadDone,
                    contentDescription = "Đã lưu về máy",
                    tint = colors.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        IconButton(
            onClick = { onToggleFavorite(photo.id) },
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                imageVector = if (photo.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (photo.isFavorite) "Bỏ yêu thích" else "Yêu thích",
                tint = if (photo.isFavorite) colors.danger else colors.textSecondary,
                modifier = Modifier.size(22.dp),
            )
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
    modifier: Modifier = Modifier,
) {
    val colors = xSurfaceColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surfaceSoft, shape = RoundedCornerShape(12.dp))
            .border(1.dp, colors.border.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp))
            .padding(XAestheticSpacing.spaceSm),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, color = colors.textMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

private fun buildCaptureMetadataRows(metadata: CaptureMetadata, formattedDate: String): List<Pair<String, String>> {
    val rows = mutableListOf<Pair<String, String>>()
    rows += "Ngày chụp" to formattedDate
    metadata.captureMode?.let { rows += "Chế độ" to formatCaptureMode(it) }
    metadata.aspectRatio?.let { rows += "Tỷ lệ khung hình" to it }
    metadata.compositionGuide?.takeIf { it.isNotBlank() }?.let { rows += "Lưới" to it }
    metadata.lensZoom?.let { rows += "Zoom ống kính" to it }
    metadata.flashMode?.let { rows += "Đèn flash" to formatFlashMode(it) }
    metadata.iso?.let { rows += "ISO" to it.toString() }
    metadata.exposureTimeNs?.let { rows += "Tốc độ màn trập" to formatShutterSpeed(it) }
    formatWhiteBalance(metadata)?.let { rows += "Cân bằng trắng" to it }
    metadata.exposureCompensation?.let { rows += "Bù EV" to formatEv(it) }
    formatFocus(metadata)?.let { rows += "Lấy nét" to it }
    metadata.timerSeconds?.takeIf { it > 0 }?.let { rows += "Hẹn giờ" to "${it}s" }
    metadata.horizonAngleDegrees?.let { rows += "Chân trời" to String.format(Locale.US, "%.1f°", it) }
    metadata.deviceModel?.let { rows += "Thiết bị" to it }
    metadata.contextLabel?.takeIf { it.isNotBlank() }?.let { rows += "Danh mục" to translateCategory(it) }
    return rows
}

private fun metadataIconFor(label: String): ImageVector = when (label) {
    "Ngày chụp" -> Icons.Default.DateRange
    "Chế độ" -> Icons.Default.CameraAlt
    "Tỷ lệ khung hình" -> Icons.Default.Crop
    "Lưới" -> Icons.Default.GridView
    "Zoom ống kính" -> Icons.Default.ZoomIn
    "Đèn flash" -> Icons.Default.FlashOn
    "ISO" -> Icons.Default.Iso
    "Tốc độ màn trập" -> Icons.Default.ShutterSpeed
    "Cân bằng trắng" -> Icons.Default.LightMode
    "Bù EV" -> Icons.Default.Brightness6
    "Lấy nét" -> Icons.Default.CenterFocusStrong
    "Hẹn giờ" -> Icons.Default.Timer
    "Chân trời" -> Icons.Default.Straighten
    "Thiết bị" -> Icons.Default.Smartphone
    "Danh mục" -> Icons.Default.Info
    else -> Icons.Default.Info
}

private fun formatCaptureMode(mode: String): String = when (mode.uppercase(Locale.US)) {
    "AUTO" -> "Tự động"
    "PROFESSIONAL" -> "Chuyên nghiệp"
    else -> mode
}

private fun formatFlashMode(mode: String): String = when (mode.uppercase(Locale.US)) {
    "OFF" -> "Tắt"
    "ON" -> "Bật"
    "AUTO" -> "Tự động"
    else -> mode
}

private fun formatShutterSpeed(exposureTimeNs: Long): String {
    if (exposureTimeNs <= 0L) return "—"
    val seconds = exposureTimeNs / 1_000_000_000.0
    return if (seconds >= 1.0) {
        String.format(Locale.US, "%.1f s", seconds)
    } else {
        val denominator = (1.0 / seconds).toInt().coerceAtLeast(1)
        "1/$denominator s"
    }
}

private fun formatEv(ev: Float): String {
    val sign = if (ev > 0f) "+" else ""
    return "EV $sign${String.format(Locale.US, "%.1f", ev)}"
}

private fun formatWhiteBalance(metadata: CaptureMetadata): String? {
    val mode = metadata.whiteBalanceMode ?: return metadata.whiteBalanceTemperatureKelvin?.let { "$it K" }
    val label = when (mode.uppercase(Locale.US)) {
        "AUTO" -> "Tự động"
        "DAYLIGHT" -> "Ban ngày"
        "CLOUDY" -> "Nhiều mây"
        "TUNGSTEN" -> "Đèn vàng"
        "FLUORESCENT" -> "Đèn huỳnh quang"
        else -> mode
    }
    return metadata.whiteBalanceTemperatureKelvin?.let { "$label • ${it}K" } ?: label
}

private fun formatFocus(metadata: CaptureMetadata): String? {
    val mode = metadata.focusMode
    val distance = metadata.focusDistance
    return when {
        mode != null && distance != null -> "${formatFocusMode(mode)} • ${formatFocusDistance(distance)}"
        mode != null -> formatFocusMode(mode)
        distance != null -> formatFocusDistance(distance)
        else -> null
    }
}

private fun formatFocusMode(mode: String): String = when (mode.uppercase(Locale.US)) {
    "AUTO" -> "Auto"
    "MANUAL" -> "Manual"
    "CONTINUOUS" -> "Continuous"
    else -> mode
}

private fun formatFocusDistance(distance: Float): String =
    if (distance <= 0f) "∞" else String.format(Locale.US, "%.2f m", distance)
