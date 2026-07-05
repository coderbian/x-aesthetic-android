package com.xaesthetic.app.presentation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.xaesthetic.app.presentation.navigation.AppNavigation

@Composable
fun AppShell(contentPadding: PaddingValues) {
    AppNavigation(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
    )
}
