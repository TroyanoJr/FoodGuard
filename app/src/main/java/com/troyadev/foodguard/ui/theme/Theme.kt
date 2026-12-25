package com.troyadev.foodguard.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FoodGuardColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = OnPrimaryText,
    secondary = SecondaryGreen,
    onSecondary = PrimaryText,
    background = BackgroundLight,
    onBackground = PrimaryText,
    surface = SurfaceWhite,
    onSurface = PrimaryText,
    error = ErrorRed,
    onError = OnPrimaryText,
    outline = OutlineBorder
)

@Composable
fun FoodGuardTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FoodGuardColorScheme,
        typography = Typography,
        content = content
    )
}
