package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = DeepNavy,
    onPrimary = LightWhite,
    primaryContainer = DeepNavy,
    onPrimaryContainer = SoftBlue,
    secondary = SoftBlue,
    onSecondary = DeepNavy,
    secondaryContainer = GoldLight,
    onSecondaryContainer = DeepNavy,
    tertiary = WarmGold,
    onTertiary = DeepNavy,
    background = CreamBg,
    onBackground = DeepNavy,
    surface = LightWhite,
    onSurface = DeepNavy,
    surfaceVariant = CreamBg,
    onSurfaceVariant = SlateGray,
    outline = SoftBlue,
    error = RedMuted,
    onError = LightWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = WarmGold,
    onPrimary = DarkNavy,
    primaryContainer = DeepNavy,
    onPrimaryContainer = CreamBg,
    secondary = SoftBlue,
    onSecondary = DarkNavy,
    secondaryContainer = DeepNavy,
    onSecondaryContainer = WarmGold,
    tertiary = AccentGold,
    onTertiary = DarkNavy,
    background = DarkNavy,
    onBackground = CreamBg,
    surface = DarkNavy,
    onSurface = CreamBg,
    surfaceVariant = DeepNavy,
    onSurfaceVariant = SoftBlue,
    outline = SoftBlue,
    error = RedMuted,
    onError = LightWhite
)

@Composable
fun SelahMornTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
