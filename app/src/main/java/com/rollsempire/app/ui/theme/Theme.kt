package com.rollsempire.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

private val LightColorScheme = lightColorScheme(
    primary = DarkMaroon,
    onPrimary = TextLight,
    primaryContainer = SoftCream,
    onPrimaryContainer = DeepMaroon,
    secondary = DeepBrown,
    onSecondary = TextLight,
    secondaryContainer = SoftCream,
    onSecondaryContainer = DeepBrown,
    tertiary = GoldAccent,
    background = CreamBackground,
    onBackground = TextPrimary,
    surface = CreamBackground,
    onSurface = TextPrimary,
    surfaceVariant = SoftCream,
    onSurfaceVariant = TextSecondary,
    outline = CardBorderCream
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkMaroon,
    onPrimary = TextLight,
    primaryContainer = DeepMaroon,
    onPrimaryContainer = SoftCream,
    secondary = MediumBrown,
    onSecondary = TextLight,
    secondaryContainer = DeepBrown,
    onSecondaryContainer = SoftCream,
    tertiary = GoldAccent,
    background = DeepBrown,
    onBackground = SoftCream,
    surface = DeepBrown,
    onSurface = SoftCream,
    surfaceVariant = MediumBrown,
    onSurfaceVariant = SoftCream,
    outline = MediumBrown
)

@Composable
fun RollsEmpireTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
