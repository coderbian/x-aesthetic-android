package com.xaesthetic.app.presentation.gallery

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.isAnalysisFailed
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.components.XCard
import com.xaesthetic.app.presentation.design.components.XChip
import com.xaesthetic.app.presentation.design.components.XChipVariant
import com.xaesthetic.app.presentation.design.components.XMetricBar
import com.xaesthetic.app.presentation.design.components.XScoreBadge
import com.xaesthetic.app.presentation.design.components.XScoreBadgeSize
import com.xaesthetic.app.presentation.design.xSurfaceColors
import com.xaesthetic.app.presentation.navigation.AppViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.xaesthetic.app.presentation.gallery.CategoryTranslator.translateCategory
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val bitmapCache = mutableMapOf<String, Bitmap>()

@Composable
fun AsyncImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val colors = xSurfaceColors
    var bitmap by remember(url) { mutableStateOf<Bitmap?>(bitmapCache[url]) }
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
                        bitmapCache[url] = decoded
                        bitmap = decoded
                    } else {
                        isError = true
                    }
                } else {
                    val file = File(url)
                    if (file.exists()) {
                        val decoded = com.xaesthetic.app.core.BitmapUtils.loadRotatedBitmap(url)
                        if (decoded != null) {
                            bitmapCache[url] = decoded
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
                imageVector = Icons.Default.Image,
                contentDescription = "Lỗi tải ảnh",
                tint = colors.textMuted
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GalleryScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.importPhotoFromUri(context, uri)
        }
    }
    val colors = xSurfaceColors
    val photos by viewModel.photos.collectAsStateWithLifecycle()
    val galleryDetailPhotoIndex by viewModel.galleryDetailPhotoIndex.collectAsStateWithLifecycle()
    val gallerySelectMode by viewModel.gallerySelectMode.collectAsStateWithLifecycle()
    val selectedPhotoIds by viewModel.gallerySelectedPhotoIds.collectAsStateWithLifecycle()
    var selectedCategory by remember { mutableStateOf("Tất cả") }
    
    // Grid columns configuration (toggles between 2, 3, 4)
    var gridColumns by remember { mutableIntStateOf(3) }

    LaunchedEffect(Unit) {
        viewModel.loadPhotos()
    }

    val dynamicCategories = remember(photos) {
        val defaults = listOf("Tất cả", "Yêu thích", "Chân dung", "Phong cảnh", "Đồ vật", "Món ăn", "Tài liệu")
        val uniqueLabels = photos
            .mapNotNull { it.metadata.contextLabel }
            .map { translateCategory(it) }
            .filter { it.isNotBlank() && it !in defaults }
            .distinct()
            .sorted()
        defaults + uniqueLabels
    }

    val filteredPhotos = remember(photos, selectedCategory) {
        when (selectedCategory) {
            "Tất cả" -> photos
            "Yêu thích" -> photos.filter { it.isFavorite }
            else -> photos.filter { 
                val label = it.metadata.contextLabel ?: ""
                translateCategory(label) == selectedCategory 
            }
        }
    }

    // Dynamic grouping by calendar date
    val groupedPhotos = remember(filteredPhotos) {
        val sorted = filteredPhotos.sortedByDescending { it.createdAt }
        val groups = mutableMapOf<String, MutableList<CapturedPhoto>>()
        
        val zone = ZoneId.systemDefault()
        val nowLocal = Instant.now().atZone(zone).toLocalDate()
        
        sorted.forEach { photo ->
            val photoDate = photo.createdAt.atZone(zone).toLocalDate()
            val daysDiff = ChronoUnit.DAYS.between(photoDate, nowLocal)
            
            val key = when {
                daysDiff == 0L -> "Hôm nay"
                daysDiff == 1L -> "Hôm qua"
                else -> {
                    val formatter = if (photoDate.year == nowLocal.year) {
                        DateTimeFormatter.ofPattern("'Tháng' M", Locale.forLanguageTag("vi"))
                    } else {
                        DateTimeFormatter.ofPattern("'Tháng' M, yyyy", Locale.forLanguageTag("vi"))
                    }
                    photoDate.format(formatter)
                }
            }
            groups.getOrPut(key) { mutableListOf() }.add(photo)
        }
        groups.toList()
    }

    var accumulativeZoom by remember { mutableStateOf(1f) }

    Box(modifier = modifier.fillMaxSize().background(colors.background)) {
        if (galleryDetailPhotoIndex != null) {
            PhotoDetailsPagerScreen(
                photos = filteredPhotos,
                initialIndex = galleryDetailPhotoIndex!!,
                onBack = viewModel::closeGalleryDetail,
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onDelete = {
                    viewModel.deletePhoto(it)
                    viewModel.closeGalleryDetail()
                },
                onRetryAnalysis = { viewModel.retryPhotoAnalysis(it) },
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val changes = event.changes
                                if (changes.size >= 2) {
                                    val prevDistance = (changes[0].previousPosition - changes[1].previousPosition).getDistance()
                                    val currentDistance = (changes[0].position - changes[1].position).getDistance()
                                    if (prevDistance > 0f && currentDistance > 0f) {
                                        val zoom = currentDistance / prevDistance
                                        accumulativeZoom *= zoom
                                        
                                        if (accumulativeZoom > 1.25f) {
                                            if (gridColumns > 2) {
                                                gridColumns--
                                            }
                                            accumulativeZoom = 1f
                                        } else if (accumulativeZoom < 0.75f) {
                                            if (gridColumns < 5) {
                                                gridColumns++
                                            }
                                            accumulativeZoom = 1f
                                        }
                                    }
                                    changes.forEach { it.consume() }
                                }
                            }
                        }
                    }
            ) {
                // Header Bar (Adapts when multi-selecting)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = XAestheticSpacing.spaceMd),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (gallerySelectMode) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    val allIds = filteredPhotos.map { it.id }
                                    val allSelected = allIds.isNotEmpty() && allIds.all { selectedPhotoIds.contains(it) }
                                    if (allSelected) {
                                        viewModel.clearGallerySelection()
                                    } else {
                                        viewModel.selectAllGalleryPhotos(allIds)
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        ) {
                            val allIds = filteredPhotos.map { it.id }
                            val allSelected = allIds.isNotEmpty() && allIds.all { selectedPhotoIds.contains(it) }
                            Icon(
                                imageVector = if (allSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = "Chọn tất cả",
                                tint = if (allSelected) colors.primary else colors.textSecondary,
                                modifier = Modifier.size(28.dp),
                            )
                            Text(
                                text = "Tất cả",
                                color = colors.textSecondary,
                                fontSize = 10.sp,
                            )
                        }
                        Text(
                            text = "Đã chọn ${selectedPhotoIds.size}",
                            color = colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = XAestheticSpacing.spaceSm),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                        Text(
                            text = "Thoát",
                            color = colors.primary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .clip(XAestheticShapes.smallButton)
                                .clickable {
                                    viewModel.exitGallerySelectMode()
                                }
                                .padding(horizontal = XAestheticSpacing.spaceSm, vertical = XAestheticSpacing.spaceXs),
                        )
                    } else {
                        Text(
                            text = "Thư viện",
                            color = colors.textPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Thêm ảnh", tint = colors.textSecondary)
                        }
                        IconButton(onClick = {}) {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = colors.textSecondary)
                        }
                        IconButton(
                            onClick = {
                                viewModel.setDestination(com.xaesthetic.app.presentation.navigation.AppDestination.Trash)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Thùng rác",
                                tint = colors.textSecondary
                            )
                        }
                    }
                }

                // Scrollable category filters
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = XAestheticSpacing.spaceMd),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = XAestheticSpacing.spaceMd),
                    horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)
                ) {
                    items(dynamicCategories) { cat ->
                        val isSelected = cat == selectedCategory
                        XChip(
                            text = cat,
                            onClick = { selectedCategory = cat },
                            variant = if (isSelected) XChipVariant.Selected else XChipVariant.Default
                        )
                    }
                }

                // Grid list
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = XAestheticSpacing.spaceMd,
                        end = XAestheticSpacing.spaceMd,
                        bottom = XAestheticSpacing.spaceXl
                    ),
                    horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm),
                    verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)
                ) {
                    // Dynamic grouped photos sections
                    groupedPhotos.forEach { (sectionTitle, sectionPhotos) ->
                        item(span = { GridItemSpan(gridColumns) }) {
                            val sectionIds = sectionPhotos.map { it.id }
                            val sectionAllSelected = sectionIds.isNotEmpty() && sectionIds.all { selectedPhotoIds.contains(it) }
                            val sectionPartiallySelected = sectionIds.any { selectedPhotoIds.contains(it) } && !sectionAllSelected
                            SectionHeader(
                                title = sectionTitle,
                                count = sectionPhotos.size,
                                isSelectMode = gallerySelectMode,
                                isSectionSelected = sectionAllSelected,
                                isSectionPartiallySelected = sectionPartiallySelected,
                                onToggleSection = {
                                    viewModel.toggleGallerySectionSelection(sectionPhotos.map { it.id })
                                },
                            )
                        }
                        items(sectionPhotos) { photo ->
                            val isSelected = selectedPhotoIds.contains(photo.id)
                            PhotoGridItem(
                                photo = photo,
                                isSelectMode = gallerySelectMode,
                                isSelected = isSelected,
                                onClick = {
                                    if (gallerySelectMode) {
                                        viewModel.toggleGalleryPhotoSelection(photo.id)
                                    } else {
                                        viewModel.openGalleryDetail(filteredPhotos.indexOf(photo))
                                    }
                                },
                                onLongClick = {
                                    if (!gallerySelectMode) {
                                        viewModel.enterGallerySelectMode()
                                        viewModel.addGalleryPhotoSelection(photo.id)
                                    }
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onRetryAnalysis = { viewModel.retryPhotoAnalysis(it) },
                            )
                        }
                    }

                    // Empty state helper
                    if (filteredPhotos.isEmpty()) {
                        item(span = { GridItemSpan(gridColumns) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 64.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (photos.isEmpty()) {
                                        "Chưa có ảnh nào. Hãy chụp và lưu từ Camera."
                                    } else {
                                        "Không có bức ảnh nào trong mục này."
                                    },
                                    color = colors.textMuted,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    count: Int,
    isSelectMode: Boolean = false,
    isSectionSelected: Boolean = false,
    isSectionPartiallySelected: Boolean = false,
    onToggleSection: () -> Unit = {},
) {
    val colors = xSurfaceColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = XAestheticSpacing.spaceMd, bottom = XAestheticSpacing.spaceSm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm),
        ) {
            if (isSelectMode) {
                Icon(
                    imageVector = when {
                        isSectionSelected -> Icons.Default.CheckCircle
                        isSectionPartiallySelected -> Icons.Default.CheckCircle
                        else -> Icons.Default.RadioButtonUnchecked
                    },
                    contentDescription = "Chọn nhóm $title",
                    tint = when {
                        isSectionSelected -> colors.primary
                        isSectionPartiallySelected -> colors.primary.copy(alpha = 0.6f)
                        else -> colors.textSecondary
                    },
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleSection),
                )
            }
            Text(
                text = title,
                color = colors.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            text = "$count ảnh",
            color = colors.textMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PhotoGridItem(
    photo: CapturedPhoto,
    isSelectMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRetryAnalysis: (String) -> Unit,
) {
    val colors = xSurfaceColors
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(XAestheticShapes.thumbnail)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceSoft),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                url = photo.thumbnailPath ?: photo.filePath,
                contentDescription = photo.evaluation?.summary ?: "Photo",
                modifier = Modifier.fillMaxSize(),
            )

            if (isSelectMode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isSelected) colors.primary.copy(alpha = 0.25f)
                            else colors.surface.copy(alpha = 0.1f),
                        ),
                )
                Icon(
                    imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Selection State",
                    tint = if (isSelected) colors.primary else colors.surface.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(XAestheticSpacing.spaceXs)
                        .size(24.dp),
                )
            } else {
                PhotoAnalysisBadge(
                    evaluation = photo.evaluation,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(XAestheticSpacing.spaceXs),
                    onRetryClick = if (photo.evaluation.isAnalysisFailed()) {
                        { onRetryAnalysis(photo.id) }
                    } else {
                        null
                    },
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(XAestheticSpacing.spaceXs),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (photo.isDownloaded) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.35f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.DownloadDone,
                                contentDescription = "Đã lưu về máy",
                                tint = Color.White.copy(alpha = 0.95f),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.35f))
                            .clickable { onToggleFavorite(photo.id) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (photo.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (photo.isFavorite) "Bỏ yêu thích" else "Yêu thích",
                            tint = if (photo.isFavorite) colors.danger else Color.White.copy(alpha = 0.95f),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

// Smartphone-like swipeable horizontal pager screen
