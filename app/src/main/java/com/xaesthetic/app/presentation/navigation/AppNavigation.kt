package com.xaesthetic.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.xaesthetic.app.presentation.camera.CameraScreen
import com.xaesthetic.app.presentation.review.ReviewScreen

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    var capturedPhotoPath by rememberSaveable { mutableStateOf<String?>(null) }

    when (val photoPath = capturedPhotoPath) {
        null -> CameraScreen(
            modifier = modifier,
            onPhotoCaptured = { capturedPhotoPath = it },
        )

        else -> ReviewScreen(
            modifier = modifier,
            photoPath = photoPath,
            onRetake = { capturedPhotoPath = null },
        )
    }
}
