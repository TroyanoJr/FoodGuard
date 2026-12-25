package com.troyadev.foodguard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.troyadev.foodguard.ui.screens.InitializationScreen
import com.troyadev.foodguard.ui.theme.FoodGuardTheme
import com.troyadev.foodguard.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FoodGuardTheme {
                val uiState by mainViewModel.uiState.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    InitializationScreen(
                        uiState = uiState,
                        onRetry = { mainViewModel.checkHealth() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
