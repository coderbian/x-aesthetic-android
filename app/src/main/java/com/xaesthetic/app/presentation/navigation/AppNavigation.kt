package com.xaesthetic.app.presentation.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.presentation.camera.CameraScreen
import com.xaesthetic.app.presentation.design.CameraDarkTheme
import com.xaesthetic.app.presentation.design.XAestheticTheme
import com.xaesthetic.app.presentation.design.components.XBottomBar
import com.xaesthetic.app.presentation.design.xSurfaceColors
import com.xaesthetic.app.presentation.gallery.GalleryScreen
import com.xaesthetic.app.presentation.dashboard.DashboardScreen
import com.xaesthetic.app.presentation.review.ReviewScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    viewModel: AppViewModel = viewModel(factory = AppViewModel.Factory),
) {
    val capturedPhotoPath by viewModel.capturedPhotoPath.collectAsStateWithLifecycle()
    val pendingCaptureMetadata by viewModel.pendingCaptureMetadata.collectAsStateWithLifecycle()
    val reviewAnalysisState by viewModel.reviewAnalysisState.collectAsStateWithLifecycle()
    val activeDestination by viewModel.activeDestination.collectAsStateWithLifecycle()
    val isDetailActive by viewModel.isDetailActive.collectAsStateWithLifecycle()

    if (capturedPhotoPath != null) {
        LaunchedEffect(capturedPhotoPath) {
            viewModel.startReviewAnalysis()
        }
        XAestheticTheme {
            ReviewScreen(
                modifier = Modifier.fillMaxSize(),
                photoPath = capturedPhotoPath!!,
                captureMetadata = pendingCaptureMetadata,
                analysisState = reviewAnalysisState,
                onRetake = viewModel::onRetake,
                onRetry = viewModel::retryReviewAnalysis,
                onSave = { path, metadata ->
                    viewModel.savePhoto(path, metadata)
                }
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
                XAestheticTheme {
                    Scaffold(
                        bottomBar = {
                            if (!isDetailActive) {
                                AppBottomBar(
                                    activeDestination = activeDestination,
                                    onDestinationSelected = viewModel::setDestination
                                )
                            }
                        }
                    ) { paddingValues ->
                        GalleryScreen(
                            viewModel = viewModel,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(if (isDetailActive) PaddingValues(0.dp) else paddingValues)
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
            selected = activeDestination == AppDestination.Camera,
            onClick = { onDestinationSelected(AppDestination.Camera) },
            icon = Icons.Default.PhotoCamera,
            label = "Camera"
        )
        AppBottomNavigationItem(
            selected = activeDestination == AppDestination.Gallery,
            onClick = { onDestinationSelected(AppDestination.Gallery) },
            icon = Icons.Default.PhotoLibrary,
            label = "Thư viện"
        )
        AppBottomNavigationItem(
            selected = activeDestination == AppDestination.Progress,
            onClick = { onDestinationSelected(AppDestination.Progress) },
            icon = Icons.Default.BarChart,
            label = "Tiến bộ"
        )
    }
}

@Composable
private fun AppBottomNavigationItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
) {
    val colors = xSurfaceColors

    Surface(
        color = if (selected) colors.primarySoft else androidx.compose.ui.graphics.Color.Transparent,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) colors.primary else colors.textSecondary
            )
            if (selected) {
                Text(
                    text = label,
                    color = colors.primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
