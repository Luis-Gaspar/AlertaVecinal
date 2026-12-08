package com.example.alertavecinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.alertavecinal.domain.usecase.ObserveAuthSessionUseCase
import com.example.alertavecinal.domain.usecase.ObserveUserPreferencesUseCase
import com.example.alertavecinal.presentation.navigation.AppNavGraph
import com.example.alertavecinal.ui.theme.AlertaVecinalTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var observeUserPreferencesUseCase: ObserveUserPreferencesUseCase

    @Inject
    lateinit var observeAuthSessionUseCase: ObserveAuthSessionUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs by observeUserPreferencesUseCase().collectAsState(initial = null)
            val darkTheme = prefs?.darkTheme ?: isSystemInDarkTheme()

            AlertaVecinalTheme(darkTheme = darkTheme) {
                AppNavGraph(observeAuthSessionUseCase = observeAuthSessionUseCase)
            }
        }
    }
}
