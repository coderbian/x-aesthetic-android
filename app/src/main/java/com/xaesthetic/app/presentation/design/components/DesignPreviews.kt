package com.xaesthetic.app.presentation.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.design.CameraDarkTheme
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTheme
import com.xaesthetic.app.presentation.design.xSurfaceColors

@Preview(name = "Ocean Light", showBackground = true)
@Composable
private fun DesignPrimitivesOceanLightPreview() {
    XAestheticTheme(darkTheme = false) {
        DesignPrimitivesShowcase()
    }
}

@Preview(name = "Ocean Dark", showBackground = true)
@Composable
private fun DesignPrimitivesOceanDarkPreview() {
    XAestheticTheme(darkTheme = true) {
        DesignPrimitivesShowcase()
    }
}

@Preview(name = "Camera Dark", showBackground = true)
@Composable
private fun DesignPrimitivesCameraDarkPreview() {
    CameraDarkTheme {
        DesignPrimitivesShowcase(includeBottomBar = false)
    }
}

@Composable
private fun DesignPrimitivesShowcase(includeBottomBar: Boolean = true) {
    val colors = xSurfaceColors

    Column(
        modifier = Modifier
            .background(colors.background)
            .padding(XAestheticSpacing.spaceMd),
        verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceMd),
    ) {
        XCard {
            Text("Card content", color = colors.textPrimary)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)) {
            XIconButton(
                onClick = {},
                icon = Icons.Default.Settings,
                contentDescription = "Settings",
                variant = XIconButtonVariant.Soft,
            )
            XIconButton(
                onClick = {},
                icon = Icons.Default.Star,
                contentDescription = "Favorite",
                variant = XIconButtonVariant.Primary,
            )
        }

        XScoreBadge(score = 7.2f, label = "Overall")

        XMetricBar(label = "Composition", value = 0.64f)

        Row(horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)) {
            XChip(text = "Cinematic", onClick = {}, variant = XChipVariant.Default)
            XChip(text = "Selected", onClick = {}, variant = XChipVariant.Selected)
            XChip(text = "Improved", onClick = {}, variant = XChipVariant.Success)
        }

        if (includeBottomBar) {
            XBottomBar {
                Text("Home", color = colors.textSecondary)
                Text("Gallery", color = colors.primary)
                Text("Profile", color = colors.textSecondary)
            }
        }
    }
}

@Preview(name = "XCard variants", showBackground = true, widthDp = 360)
@Composable
private fun XCardVariantsPreview() {
    XAestheticTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            XCard(variant = XCardVariant.Default) {
                Text("Default card")
            }
            XCard(variant = XCardVariant.Soft) {
                Text("Soft card")
            }
            XCard(variant = XCardVariant.Elevated) {
                Text("Elevated card")
            }
        }
    }
}

@Preview(name = "XScoreBadge sizes", showBackground = true)
@Composable
private fun XScoreBadgeSizesPreview() {
    XAestheticTheme(darkTheme = true) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            XScoreBadge(score = 6.4f, size = XScoreBadgeSize.Small)
            XScoreBadge(score = 7.2f, size = XScoreBadgeSize.Medium, label = "Overall")
            XScoreBadge(score = 8.5f, size = XScoreBadgeSize.Large, label = "Lighting")
        }
    }
}

@Preview(name = "XMetricBar", showBackground = true, widthDp = 320)
@Composable
private fun XMetricBarPreview() {
    XAestheticTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            XMetricBar(label = "Composition", value = 0.64f)
            XMetricBar(label = "Lighting", value = 8.5f, maxValue = 10f)
        }
    }
}

@Preview(name = "XChip variants", showBackground = true)
@Composable
private fun XChipVariantsPreview() {
    XAestheticTheme(darkTheme = false) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            XChip(text = "Default", onClick = {})
            XChip(text = "Selected", onClick = {}, variant = XChipVariant.Selected)
            XChip(text = "Success", onClick = {}, variant = XChipVariant.Success)
            XChip(text = "Warning", onClick = {}, variant = XChipVariant.Warning)
        }
    }
}

@Preview(name = "XIconButton Camera", showBackground = true)
@Composable
private fun XIconButtonCameraPreview() {
    CameraDarkTheme {
        val colors = xSurfaceColors
        Row(
            modifier = Modifier
                .background(colors.background)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            XIconButton(
                onClick = {},
                icon = Icons.Default.Settings,
                contentDescription = "Settings",
                variant = XIconButtonVariant.Ghost,
            )
            XIconButton(
                onClick = {},
                icon = Icons.Default.Star,
                contentDescription = "Star",
                variant = XIconButtonVariant.Primary,
            )
        }
    }
}
