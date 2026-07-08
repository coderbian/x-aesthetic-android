package com.xaesthetic.app.presentation.gallery

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.components.XBottomBar
import com.xaesthetic.app.presentation.design.xSurfaceColors
import com.xaesthetic.app.presentation.navigation.AppViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TrashScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val colors = xSurfaceColors
    val deletedPhotos by viewModel.deletedPhotos.collectAsStateWithLifecycle()
    val trashDetailPhotoIndex by viewModel.trashDetailPhotoIndex.collectAsStateWithLifecycle()

    var selectMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showEmptyTrashConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadPhotos()
    }

    BackHandler {
        if (trashDetailPhotoIndex != null) {
            viewModel.closeTrashDetail()
        } else if (selectMode) {
            selectMode = false
            selectedIds = emptySet()
        } else {
            onBack()
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Xóa ảnh") },
            text = { Text("Đã chọn ${selectedIds.size} ảnh để xóa vĩnh viễn. Thao tác này không thể khôi phục. Bạn có chắc chắn không?") },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Hủy", color = colors.textSecondary)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deletePhotosPermanently(selectedIds.toList())
                        Toast.makeText(context, "Đã xóa vĩnh viễn ${selectedIds.size} ảnh", Toast.LENGTH_SHORT).show()
                        showDeleteConfirm = false
                        selectMode = false
                        selectedIds = emptySet()
                    },
                ) {
                    Text("Xóa", color = colors.danger)
                }
            },
        )
    }

    if (showEmptyTrashConfirm) {
        AlertDialog(
            onDismissRequest = { showEmptyTrashConfirm = false },
            title = { Text("Dọn sạch thùng rác") },
            text = { Text("Tất cả ảnh trong thùng rác sẽ bị xóa vĩnh viễn. Bạn có chắc không?") },
            dismissButton = {
                TextButton(onClick = { showEmptyTrashConfirm = false }) {
                    Text("Hủy", color = colors.textSecondary)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deletePhotosPermanently(deletedPhotos.map { it.id })
                        Toast.makeText(context, "Đã dọn sạch thùng rác", Toast.LENGTH_SHORT).show()
                        showEmptyTrashConfirm = false
                    },
                ) {
                    Text("Dọn sạch", color = colors.danger)
                }
            },
        )
    }

    Box(modifier = modifier.fillMaxSize().background(colors.background)) {
        if (trashDetailPhotoIndex != null) {
            PhotoDetailsPagerScreen(
                photos = deletedPhotos,
                initialIndex = trashDetailPhotoIndex!!,
                onBack = viewModel::closeTrashDetail,
                onToggleFavorite = {},
                onDelete = {
                    viewModel.deletePhotosPermanently(listOf(it))
                    viewModel.closeTrashDetail()
                },
                onRetryAnalysis = {},
                isFromTrash = true,
                onRestore = {
                    viewModel.restorePhotos(listOf(it))
                    viewModel.closeTrashDetail()
                }
            )
        } else {
            Scaffold(
                topBar = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surface)
                            .statusBarsPadding()
                            .padding(horizontal = XAestheticSpacing.spaceMd, vertical = XAestheticSpacing.spaceSm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (selectMode) {
                                    selectMode = false
                                    selectedIds = emptySet()
                                } else {
                                    onBack()
                                }
                            }
                        ) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Quay lại", tint = colors.textPrimary)
                        }
                        Text(
                            text = if (selectMode) "Đã chọn ${selectedIds.size}" else "Thùng rác",
                            color = colors.textPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        if (!selectMode && deletedPhotos.isNotEmpty()) {
                            IconButton(onClick = { showEmptyTrashConfirm = true }) {
                                Icon(
                                    imageVector = Icons.Default.DeleteSweep,
                                    contentDescription = "Dọn sạch thùng rác",
                                    tint = colors.danger
                                )
                            }
                        } else if (selectMode && deletedPhotos.isNotEmpty()) {
                            val allSelected = selectedIds.size == deletedPhotos.size
                            IconButton(
                                onClick = {
                                    selectedIds = if (allSelected) emptySet() else deletedPhotos.map { it.id }.toSet()
                                }
                            ) {
                                Icon(
                                    imageVector = if (allSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = "Chọn tất cả",
                                    tint = if (allSelected) colors.primary else colors.textSecondary
                                )
                            }
                        }
                    }
                },
                bottomBar = {
                    if (selectMode) {
                        XBottomBar {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = XAestheticSpacing.spaceMd, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.restorePhotos(selectedIds.toList())
                                        Toast.makeText(context, "Đã khôi phục ${selectedIds.size} ảnh về thư viện", Toast.LENGTH_SHORT).show()
                                        selectMode = false
                                        selectedIds = emptySet()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySoft),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    enabled = selectedIds.isNotEmpty()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Restore, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                                        Text("Khôi phục", color = colors.primary, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Button(
                                    onClick = { showDeleteConfirm = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.danger.copy(alpha = 0.1f)),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    enabled = selectedIds.isNotEmpty()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = colors.danger, modifier = Modifier.size(18.dp))
                                        Text("Xóa ảnh", color = colors.danger, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                },
                containerColor = colors.background
            ) { paddingValues ->
                if (deletedPhotos.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(XAestheticSpacing.spaceLg),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = null,
                            tint = colors.textMuted.copy(alpha = 0.5f),
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.size(16.dp))
                        Text(
                            text = "Thùng rác trống",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Ảnh bị xóa sẽ được lưu giữ tạm thời tại đây trước khi biến mất hoàn toàn.",
                            fontSize = 13.sp,
                            color = colors.textMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentPadding = PaddingValues(XAestheticSpacing.spaceMd),
                        horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm),
                        verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)
                    ) {
                        itemsIndexed(deletedPhotos) { index, photo ->
                            val isSelected = selectedIds.contains(photo.id)
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) colors.primary else colors.border.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .combinedClickable(
                                        onClick = {
                                            if (selectMode) {
                                                selectedIds = if (isSelected) selectedIds - photo.id else selectedIds + photo.id
                                                if (selectedIds.isEmpty()) {
                                                    selectMode = false
                                                }
                                            } else {
                                                viewModel.openTrashDetail(index)
                                            }
                                        },
                                        onLongClick = {
                                            if (!selectMode) {
                                                selectMode = true
                                                selectedIds = setOf(photo.id)
                                            }
                                        }
                                    )
                            ) {
                                AsyncImage(
                                    url = photo.thumbnailPath ?: photo.filePath,
                                    contentDescription = "Deleted Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )

                                if (selectMode) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(24.dp)
                                            .background(
                                                color = if (isSelected) colors.primary else Color.Black.copy(alpha = 0.4f),
                                                shape = CircleShape
                                            )
                                            .border(1.5.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
