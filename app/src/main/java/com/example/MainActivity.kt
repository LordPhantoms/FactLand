package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.FactlandAppShell
import com.example.ui.FactlandViewModel
import com.example.ui.theme.FactlandTheme

class MainActivity : ComponentActivity() {

    private val viewModel: FactlandViewModel by viewModels {
        val app = application as FactlandApplication
        FactlandViewModel.Factory(
            repository = app.repository,
            preferences = app.preferencesRepository,
            ttsManager = app.ttsManager,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#090909")),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#151515")),
        )
        setContent {
            val settings by viewModel.userSettings.collectAsStateWithLifecycle()
            FactlandTheme(
                fontScale = settings.fontScaleOption.scale,
                lineHeightMultiplier = settings.lineSpacingOption.multiplier,
                animationsEnabled = settings.animationsEnabled,
                compactCards = settings.compactCards,
            ) {
                FactlandAppShell(viewModel = viewModel)
            }
        }
    }
}
