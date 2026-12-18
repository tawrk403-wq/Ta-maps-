package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.firebase.configureAppCheck
import com.example.navigation.TaMapsRootNav
import com.example.ui.theme.TaMapsTheme
import com.example.ui.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase & App Check BEFORE any Firebase calls or ViewModels
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            val appViewModel: AppViewModel = viewModel()
            val settings by appViewModel.settings.collectAsStateWithLifecycle()

            TaMapsTheme(
                reduceMotion = settings.reduceMotion,
                highContrast = settings.highContrastMode,
                themeMode = settings.themeMode,
            ) {
                TaMapsRootNav(appViewModel = appViewModel)
            }
        }
    }
}
