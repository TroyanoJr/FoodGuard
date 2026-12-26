package com.troyadev.foodguard

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.troyadev.foodguard.ui.screens.FoodFormScreen
import com.troyadev.foodguard.ui.theme.FoodGuardTheme
import com.troyadev.foodguard.viewmodel.LoadState
import com.troyadev.foodguard.viewmodel.MutationState
import org.junit.Rule
import org.junit.Test

class FoodFormSmokeTest {
    @get:Rule val compose = createComposeRule()

    @Test fun editWithoutLoadedDetailDoesNotShowSaveAction() {
        compose.setContent {
            FoodGuardTheme {
                FoodFormScreen(101L, LoadState.Loading, MutationState.Idle,
                    onLoadDetail = {}, onSaveFood = { _, _ -> error("Unexpected save") }, onNavigateBack = {})
            }
        }
        compose.onNodeWithText("更新食品信息").assertDoesNotExist()
    }
    @Test fun addFormExposesSaveAction() {
        compose.setContent {
            FoodGuardTheme {
                FoodFormScreen(null, LoadState.Idle, MutationState.Idle,
                    onLoadDetail = {}, onSaveFood = { _, _ -> }, onNavigateBack = {})
            }
        }
        compose.onNodeWithText("保存食品信息").assertIsEnabled()
    }
}
