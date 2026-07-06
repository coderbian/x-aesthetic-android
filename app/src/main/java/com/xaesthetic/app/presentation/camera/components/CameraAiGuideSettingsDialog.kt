package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.xaesthetic.app.presentation.camera.AiCoachIntensity
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraAiGuideSettingsDialog(
    selected: AiCoachIntensity,
    onSelected: (AiCoachIntensity) -> Unit,
    onDismiss: () -> Unit,
) {
    CameraOverlayModal(
        title = "AI Guide",
        onDismiss = onDismiss,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceMd)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "AI Guide",
                    style = XAestheticTextStyle.sectionTitle,
                    color = cameraColors.textPrimary,
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = cameraColors.textSecondary,
                    )
                }
            }

            CameraLabeledSegmentedControl(
                options = AiCoachIntensity.entries.map { it.label },
                selectedIndex = AiCoachIntensity.entries.indexOf(selected),
                onSelected = { index -> onSelected(AiCoachIntensity.entries[index]) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
