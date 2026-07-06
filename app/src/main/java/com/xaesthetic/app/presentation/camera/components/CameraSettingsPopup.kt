package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraSettingsPopup(
    horizonEnabled: Boolean,
    onHorizonToggled: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    CameraOverlayModal(
        title = "Settings",
        onDismiss = onDismiss,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Camera Settings",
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

            CameraToggleRow(
                icon = {
                    Icon(
                        imageVector = Icons.Default.Straighten,
                        contentDescription = null,
                        tint = cameraColors.textPrimary,
                    )
                },
                title = "Horizon",
                subtitle = "Căn chỉnh đường chân trời",
                checked = horizonEnabled,
                onCheckedChange = onHorizonToggled,
            )
        }
    }
}
