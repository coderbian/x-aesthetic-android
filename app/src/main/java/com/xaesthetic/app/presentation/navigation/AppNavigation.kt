package com.xaesthetic.app.presentation.navigation

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.content.ContextCompat
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.presentation.camera.CameraScreen
import com.xaesthetic.app.presentation.design.CameraDarkTheme
import com.xaesthetic.app.presentation.design.XAestheticTheme
import com.xaesthetic.app.presentation.design.components.XBottomBar
import com.xaesthetic.app.presentation.design.xSurfaceColors
import com.xaesthetic.app.presentation.gallery.GalleryScreen
import com.xaesthetic.app.presentation.gallery.GallerySelectionActionBar
import com.xaesthetic.app.presentation.gallery.PhotoDetailsPagerScreen
import com.xaesthetic.app.presentation.gallery.TrashScreen
import com.xaesthetic.app.presentation.dashboard.DashboardScreen
import com.xaesthetic.app.presentation.review.ReviewScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    viewModel: AppViewModel = viewModel(factory = AppViewModel.Factory),
) {
    val context = LocalContext.current
    val capturedPhotoPath by viewModel.capturedPhotoPath.collectAsStateWithLifecycle()
    val pendingCaptureMetadata by viewModel.pendingCaptureMetadata.collectAsStateWithLifecycle()
    val reviewAnalysisState by viewModel.reviewAnalysisState.collectAsStateWithLifecycle()
    val activeDestination by viewModel.activeDestination.collectAsStateWithLifecycle()
    val isDetailActive by viewModel.isDetailActive.collectAsStateWithLifecycle()
    val importMode by viewModel.importMode.collectAsStateWithLifecycle()
    var pendingExportPhotoIds by remember { mutableStateOf<List<String>>(emptyList()) }
    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.exportPhotos(pendingExportPhotoIds)
        } else {
            Toast.makeText(
                context,
                "Cần quyền truy cập bộ nhớ để lưu ảnh về máy.",
                Toast.LENGTH_SHORT,
            ).show()
        }
        pendingExportPhotoIds = emptyList()
    }
    val exportSelectedPhotos: (List<String>) -> Unit = { photoIds ->
        when {
            photoIds.isEmpty() -> Unit
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                ) == PackageManager.PERMISSION_GRANTED -> {
                viewModel.exportPhotos(photoIds)
            }
            else -> {
                pendingExportPhotoIds = photoIds
                storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.galleryExportResults.collect { result ->
            val message = when {
                result.failedCount == 0 && result.exportedCount > 0 ->
                    "Đã lưu ${result.exportedCount} ảnh về máy"
                result.failedCount == 0 ->
                    "${result.alreadyDownloadedCount} ảnh đã được lưu về máy trước đó"
                result.exportedCount > 0 ->
                    "Đã lưu ${result.exportedCount} ảnh, ${result.failedCount} ảnh không thể lưu"
                else ->
                    "Không thể lưu ${result.failedCount} ảnh về máy"
            }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            if (result.failedCount == 0) {
                viewModel.exitGallerySelectMode()
            }
        }
    }

    BackHandler {
        if (!viewModel.handleSystemBack()) {
            (context as? Activity)?.finish()
        }
    }

    if (capturedPhotoPath != null) {
        XAestheticTheme {
            ReviewScreen(
                modifier = Modifier.fillMaxSize(),
                photoPath = capturedPhotoPath!!,
                captureMetadata = pendingCaptureMetadata,
                analysisState = reviewAnalysisState,
                onRetake = viewModel::onRetake,
                onBack = viewModel::onReviewBack,
                onAnalyzeNow = viewModel::analyzeNow,
                onSaveAndAnalyzeLater = viewModel::saveAndAnalyzeLater,
                onFinishReview = viewModel::finishReview,
                onRetry = viewModel::retryReviewAnalysis,
                isImportMode = importMode,
                onDiscard = viewModel::discardImportedPhoto,
            )
        }
    } else {
        when (activeDestination) {
            AppDestination.Camera -> {
                CameraDarkTheme {
                    CameraScreen(
                        modifier = Modifier.fillMaxSize(),
                        onPhotoCaptured = viewModel::onPhotoCaptured,
                        onGalleryClicked = {
                            viewModel.setDestination(AppDestination.Gallery)
                        },
                        onClose = {
                            viewModel.exitCamera()
                        }
                    )
                }
            }
            AppDestination.Gallery -> {
                val gallerySelectMode by viewModel.gallerySelectMode.collectAsStateWithLifecycle()
                val gallerySelectedPhotoIds by viewModel.gallerySelectedPhotoIds.collectAsStateWithLifecycle()
                XAestheticTheme {
                    Scaffold(
                        bottomBar = {
                            when {
                                isDetailActive -> Unit
                                gallerySelectMode -> {
                                    GallerySelectionActionBar(
                                        hasSelection = gallerySelectedPhotoIds.isNotEmpty(),
                                        selectedCount = gallerySelectedPhotoIds.size,
                                        onShare = {},
                                        onSaveToDevice = {
                                            exportSelectedPhotos(gallerySelectedPhotoIds.toList())
                                        },
                                        onDelete = {
                                            val count = gallerySelectedPhotoIds.size
                                            viewModel.deletePhotos(gallerySelectedPhotoIds.toList())
                                            Toast.makeText(context, "Đã xóa $count ảnh", Toast.LENGTH_SHORT).show()
                                            viewModel.exitGallerySelectMode()
                                        },
                                        onFavorite = {
                                            if (gallerySelectedPhotoIds.isEmpty()) {
                                                Toast.makeText(context, "Chưa chọn ảnh nào", Toast.LENGTH_SHORT).show()
                                            } else {
                                                viewModel.toggleFavoritePhotos(gallerySelectedPhotoIds.toList())
                                                Toast.makeText(context, "Đã cập nhật yêu thích", Toast.LENGTH_SHORT).show()
                                                viewModel.exitGallerySelectMode()
                                            }
                                        },
                                    )
                                }
                                else -> {
                                    AppBottomBar(
                                        activeDestination = activeDestination,
                                        onDestinationSelected = viewModel::setDestination,
                                    )
                                }
                            }
                        },
                    ) { paddingValues ->
                        GalleryScreen(
                            viewModel = viewModel,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(if (isDetailActive) PaddingValues(0.dp) else paddingValues),
                        )
                    }
                }
            }
            AppDestination.Progress -> {
                XAestheticTheme {
                    Scaffold(
                        bottomBar = {
                            AppBottomBar(
                                activeDestination = activeDestination,
                                onDestinationSelected = viewModel::setDestination
                            )
                        }
                    ) { paddingValues ->
                        DashboardScreen(
                            viewModel = viewModel,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues)
                        )
                    }
                }
            }
            AppDestination.Trash -> {
                XAestheticTheme {
                    TrashScreen(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize(),
                        onBack = { viewModel.setDestination(AppDestination.Gallery) }
                    )
                }
            }
        }
    }
}

@Composable
fun AppBottomBar(
    activeDestination: AppDestination,
    onDestinationSelected: (AppDestination) -> Unit,
) {
    val colors = xSurfaceColors

    XBottomBar {
        AppBottomNavigationItem(
            modifier = Modifier.weight(1f),
            selected = activeDestination == AppDestination.Camera,
            onClick = { onDestinationSelected(AppDestination.Camera) },
            icon = Icons.Default.PhotoCamera,
            label = "Camera",
        )
        AppBottomNavigationItem(
            modifier = Modifier.weight(1f),
            selected = activeDestination == AppDestination.Gallery,
            onClick = { onDestinationSelected(AppDestination.Gallery) },
            icon = Icons.Default.PhotoLibrary,
            label = "Thư viện",
        )
        AppBottomNavigationItem(
            modifier = Modifier.weight(1f),
            selected = activeDestination == AppDestination.Progress,
            onClick = { onDestinationSelected(AppDestination.Progress) },
            icon = Icons.Default.BarChart,
            label = "Tiến bộ",
        )
    }
}

@Composable
private fun AppBottomNavigationItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = xSurfaceColors

    Surface(
        color = if (selected) colors.primarySoft else androidx.compose.ui.graphics.Color.Transparent,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) colors.primary else colors.textSecondary,
                modifier = Modifier.size(24.dp),
            )
            Text(
                text = label,
                color = if (selected) colors.primary else colors.textSecondary,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            )
        }
    }
}
