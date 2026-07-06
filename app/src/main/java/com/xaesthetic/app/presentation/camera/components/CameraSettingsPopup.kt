package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.camera.AiCoachIntensity
import com.xaesthetic.app.presentation.camera.CompositionGuide
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraSettingsPopup(
    horizonEnabled: Boolean,
    compositionGuide: CompositionGuide?,
    aiCoachIntensity: AiCoachIntensity,
    onHorizonToggled: (Boolean) -> Unit,
    onGridTypeClicked: () -> Unit,
    onAiIntensitySelected: (AiCoachIntensity) -> Unit,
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

            HorizontalDivider(color = cameraColors.divider)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onGridTypeClicked)
                    .padding(vertical = XAestheticSpacing.spaceSm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.GridOn,
                    contentDescription = null,
                    tint = cameraColors.textPrimary,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = XAestheticSpacing.spaceMd),
                ) {
                    Text(
                        text = "Grid type",
                        style = XAestheticTextStyle.bodyStrong,
                        color = cameraColors.textPrimary,
                    )
                    Text(
                        text = compositionGuide?.title ?: "Off",
                        style = XAestheticTextStyle.caption,
                        color = cameraColors.textSecondary,
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = cameraColors.textSecondary,
                )
            }

            HorizontalDivider(color = cameraColors.divider)

            Text(
                text = "AI Coach intensity",
                style = XAestheticTextStyle.caption,
                color = cameraColors.textSecondary,
            )
            CameraLabeledSegmentedControl(
                options = AiCoachIntensity.entries.map { it.label },
                selectedIndex = AiCoachIntensity.entries.indexOf(aiCoachIntensity),
                onSelected = { index -> onAiIntensitySelected(AiCoachIntensity.entries[index]) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
