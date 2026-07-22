package com.xaesthetic.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.xaesthetic.app.presentation.AppShell
import com.xaesthetic.app.presentation.StartupSplash
import com.xaesthetic.app.presentation.design.XAestheticTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            XAestheticTheme {
                var showStartupSplash by rememberSaveable { mutableStateOf(true) }

                if (showStartupSplash) {
                    StartupSplash(onFinished = { showStartupSplash = false })
                } else {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        AppShell(contentPadding = innerPadding)
                    }
                }
            }
        }
    }
}
