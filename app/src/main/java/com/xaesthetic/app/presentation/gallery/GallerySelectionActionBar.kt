package com.xaesthetic.app.presentation.gallery

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.presentation.design.components.XBottomBar
import com.xaesthetic.app.presentation.design.xSurfaceColors

@Composable
fun GallerySelectionActionBar(
    hasSelection: Boolean,
    selectedCount: Int,
    onShare: () -> Unit,
    onSaveToDevice: () -> Unit,
    onDelete: () -> Unit,
    onFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = xSurfaceColors
    var showShareDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showShareDialog) {
        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            title = { Text("Chia sẻ") },
            text = { Text("Chức năng chia sẻ đang được phát triển.") },
            confirmButton = {
                TextButton(onClick = { showShareDialog = false }) {
                    Text("Đóng", color = colors.primary)
                }
            },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Xóa ảnh") },
            text = {
                Text(
                    if (selectedCount == 1) {
                        "Ảnh sẽ được chuyển vào thùng rác. Bạn có chắc không?"
                    } else {
                        "$selectedCount ảnh sẽ được chuyển vào thùng rác."
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Hủy", color = colors.textSecondary)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                ) {
                    Text("Xóa", color = colors.danger)
                }
            },
        )
    }

    XBottomBar(modifier = modifier) {
        GallerySelectionActionItem(
            icon = Icons.Default.Share,
            label = "Chia sẻ",
            tint = colors.textPrimary,
            onClick = {
                onShare()
                showShareDialog = true
            },
        )
        GallerySelectionActionItem(
            icon = Icons.Default.Download,
            label = "Lưu về máy",
            tint = if (hasSelection) colors.primary else colors.textMuted,
            onClick = onSaveToDevice,
            enabled = hasSelection,
        )
        GallerySelectionActionItem(
            icon = Icons.Default.Delete,
            label = "Xóa",
            tint = if (hasSelection) colors.danger else colors.textMuted,
            onClick = { showDeleteConfirm = true },
            enabled = hasSelection,
        )
        GallerySelectionActionItem(
            icon = Icons.Default.Favorite,
            label = "Yêu thích",
            tint = if (hasSelection) colors.danger else colors.textMuted,
            onClick = onFavorite,
            enabled = hasSelection,
        )
    }
}

@Composable
private fun GallerySelectionActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    Column(
        modifier = Modifier
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = label,
            color = tint,
            fontSize = 10.sp,
            fontWeight = FontWeight.Normal,
        )
    }
}
