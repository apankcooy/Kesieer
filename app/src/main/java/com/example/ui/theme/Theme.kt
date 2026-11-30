package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

fun getDarkColorScheme(colors: BentoColors): ColorScheme = darkColorScheme(
    primary = colors.primary,
    onPrimary = Color(0xFF003730),
    primaryContainer = colors.primaryContainer,
    onPrimaryContainer = Color(0xFF9CF2E6),
    secondary = colors.secondary,
    onSecondary = Color(0xFF452200),
    secondaryContainer = colors.secondaryContainer,
    onSecondaryContainer = Color(0xFFFFDCBE),
    tertiary = colors.tertiary,
    tertiaryContainer = colors.tertiaryContainer,
    background = colors.bgDark,
    surface = colors.surfaceDark,
    surfaceVariant = colors.surfaceVariantDark,
    onBackground = colors.textPrimaryDark,
    onSurface = colors.textPrimaryDark,
    onSurfaceVariant = colors.textSecondaryDark,
    outline = colors.cardBorderDark,
    outlineVariant = colors.cardBorderDark,
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A)
)

fun getLightColorScheme(colors: BentoColors): ColorScheme = lightColorScheme(
    primary = colors.primary,
    onPrimary = Color.White,
    primaryContainer = colors.primaryContainer,
    onPrimaryContainer = colors.onPrimaryContainer,
    secondary = colors.secondary,
    onSecondary = Color.White,
    secondaryContainer = colors.secondaryContainer,
    onSecondaryContainer = colors.onSecondaryContainer,
    tertiary = colors.tertiary,
    tertiaryContainer = colors.tertiaryContainer,
    onTertiaryContainer = colors.onTertiaryContainer,
    background = colors.bgLight,
    surface = colors.surfaceLight,
    surfaceVariant = colors.surfaceVariantLight,
    onBackground = colors.textPrimary,
    onSurface = colors.textPrimary,
    onSurfaceVariant = colors.textSecondary,
    outline = colors.cardBorderLight,
    outlineVariant = colors.cardBorderLight,
    error = colors.error,
    errorContainer = colors.errorBg
)

@Composable
fun KedaiMamaAfnanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    fontSizeScale: Float = 1.0f,
    appThemeColor: AppThemeColor = AppThemeColor.EMERALD,
    appFontColorTheme: AppFontColorTheme = AppFontColorTheme.HARMONIZED,
    content: @Composable () -> Unit
) {
    val bentoColors = remember(appThemeColor, appFontColorTheme, darkTheme) {
        getBentoColors(appThemeColor, appFontColorTheme, darkTheme)
    }

    val colorScheme = remember(bentoColors, darkTheme, dynamicColor) {
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                null // Will evaluate in composable if dynamicColor is requested
            }
            darkTheme -> getDarkColorScheme(bentoColors)
            else -> getLightColorScheme(bentoColors)
        }
    } ?: run {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = bentoColors.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    CompositionLocalProvider(
        LocalBentoColors provides bentoColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = getAppTypography(fontSizeScale),
            content = content
        )
    }
}
