package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.statusBarsPadding
import com.xaesthetic.app.presentation.camera.CameraUiEvent
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.components.XIconButton
import com.xaesthetic.app.presentation.design.components.XIconButtonVariant

@Composable
fun CameraTopBar(
    isSettingsPanelExpanded: Boolean,
    onEvent: (CameraUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = XAestheticSpacing.spaceSm, vertical = XAestheticSpacing.spaceSm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        XIconButton(
            onClick = { onEvent(CameraUiEvent.CloseClicked) },
            icon = Icons.Default.Close,
            contentDescription = "Close",
            variant = XIconButtonVariant.Ghost,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)) {
            XIconButton(
                onClick = { onEvent(CameraUiEvent.FlashClicked) },
                icon = Icons.Default.FlashOn,
                contentDescription = "Flash",
                variant = XIconButtonVariant.Ghost,
            )
            XIconButton(
                onClick = { onEvent(CameraUiEvent.SettingsPanelToggled) },
                icon = if (isSettingsPanelExpanded) {
                    Icons.Default.KeyboardArrowUp
                } else {
                    Icons.Default.KeyboardArrowDown
                },
                contentDescription = "Toggle settings",
                variant = XIconButtonVariant.Soft,
            )
        }
    }
}
