package com.xaesthetic.app.presentation.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.xaesthetic.app.data.local.ApiKeyManager
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.xSurfaceColors

@Composable
fun ApiKeySettingsDialog(
    currentApiKey: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = xSurfaceColors
    var keyText by remember { mutableStateOf(currentApiKey) }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surface.copy(alpha = 0.95f))
                .border(1.dp, colors.border.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                .padding(XAestheticSpacing.spaceLg)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceMd)
            ) {
                Text(
                    text = "Cài đặt API Key",
                    color = colors.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Nhập API Key của bạn để sử dụng HLV nhiếp ảnh AI. Bạn có thể lấy khóa này từ Google AI Studio.",
                    color = colors.textSecondary,
                    style = XAestheticTextStyle.caption,
                    lineHeight = 16.sp
                )

                // Custom outlined text field for dark premium theme
                BasicTextField(
                    value = keyText,
                    onValueChange = { keyText = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(colors.primary),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.surfaceSoft)
                                .border(1.5.dp, colors.border.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(horizontal = XAestheticSpacing.spaceSm),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (keyText.isEmpty()) {
                                Text(
                                    text = "Nhập API Key...",
                                    color = colors.textMuted,
                                    fontSize = 14.sp
                                )
                            }
                            innerTextField()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Reset to default button
                    OutlinedButton(
                        onClick = { keyText = ApiKeyManager.DEFAULT_KEY },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textSecondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Mặc định", fontSize = 12.sp)
                    }

                    // Save button
                    Button(
                        onClick = {
                            onSave(keyText)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.surface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Lưu", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Text(
                    text = "Hủy bỏ",
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clickable { onDismiss() }
                        .padding(vertical = 4.dp)
                )
            }
        }
    }
}
