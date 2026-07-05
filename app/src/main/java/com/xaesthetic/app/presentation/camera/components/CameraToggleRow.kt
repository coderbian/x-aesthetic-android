package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraToggleRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accentPrimary: Boolean = false,
) {
    val colors = cameraColors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = XAestheticSpacing.spaceXs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = XAestheticSpacing.spaceMd),
        ) {
            Text(
                text = title,
                style = XAestheticTextStyle.bodyStrong,
                color = colors.textPrimary,
            )
            Text(
                text = subtitle,
                style = XAestheticTextStyle.caption,
                color = colors.textSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.background,
                checkedTrackColor = if (accentPrimary) colors.primary else colors.active,
                uncheckedThumbColor = colors.textPrimary,
                uncheckedTrackColor = colors.surfaceSoft,
                uncheckedBorderColor = colors.divider,
            ),
        )
    }
}
