package com.xaesthetic.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xaesthetic.app.presentation.camera.CameraScreen
import com.xaesthetic.app.presentation.design.CameraDarkTheme
import com.xaesthetic.app.presentation.review.ReviewScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    viewModel: AppViewModel = viewModel(),
) {
    val capturedPhotoPath by viewModel.capturedPhotoPath.collectAsStateWithLifecycle()

    when (val photoPath = capturedPhotoPath) {
        null -> CameraDarkTheme {
            CameraScreen(
                modifier = Modifier.fillMaxSize(),
                onPhotoCaptured = viewModel::onPhotoCaptured,
            )
        }

        else -> ReviewScreen(
            modifier = modifier,
            photoPath = photoPath,
            onRetake = viewModel::onRetake,
        )
    }
}
