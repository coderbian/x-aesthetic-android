package com.xaesthetic.app.presentation.review

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

@Composable
fun ReviewScreen(
    photoPath: String,
    onRetake: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bitmap = remember(photoPath) {
        BitmapFactory.decodeFile(photoPath)?.asImageBitmap()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Review",
            style = MaterialTheme.typography.headlineMedium,
        )

        if (bitmap == null) {
            Text(
                text = "Unable to load the captured image.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            Image(
                bitmap = bitmap,
                contentDescription = "Captured photo",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Fit,
            )
        }

        Text(
            text = photoPath,
            style = MaterialTheme.typography.bodySmall,
        )

        Button(
            onClick = onRetake,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Retake")
        }
    }
}
