package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = HighDensityPrimaryDark,
    secondary = HighDensitySecondaryContainer,
    tertiary = HighDensityTertiary,
    background = HighDensityBgDark,
    surface = HighDensitySurfaceDark,
    surfaceVariant = HighDensitySurfaceVariantDark,
    onPrimary = HighDensitySurfaceDark,
    onSecondary = HighDensitySurfaceDark,
    onTertiary = HighDensitySurfaceDark,
    onBackground = HighDensityTextPrimaryDark,
    onSurface = HighDensityTextPrimaryDark,
    onSurfaceVariant = HighDensityTextSecondaryDark,
    outline = HighDensityBorderDark
)

private val LightColorScheme = lightColorScheme(
    primary = HighDensityPrimary,
    secondary = HighDensitySecondaryContainer,
    tertiary = HighDensityTertiary,
    background = HighDensityBg,
    surface = HighDensitySurface,
    surfaceVariant = HighDensitySurfaceVariant,
    onPrimary = HighDensityOnPrimary,
    onSecondary = HighDensityOnSecondaryContainer,
    onTertiary = HighDensitySurface,
    onBackground = HighDensityTextPrimary,
    onSurface = HighDensityTextPrimary,
    onSurfaceVariant = HighDensityTextSecondary,
    outline = HighDensityBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep consistent crafted brand palette
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
