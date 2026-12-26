package com.troyadev.foodguard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.troyadev.foodguard.ui.FoodGuardApp
import com.troyadev.foodguard.ui.theme.FoodGuardTheme
import com.troyadev.foodguard.viewmodel.FoodGuardViewModel
import com.troyadev.foodguard.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()
    private val foodGuardViewModel: FoodGuardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FoodGuardTheme {
                FoodGuardApp(
                    mainViewModel = mainViewModel,
                    foodGuardViewModel = foodGuardViewModel
                )
            }
        }
    }
}
