package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Dynamic Bento Color Palette Holder
 */
data class BentoColors(
    val primary: Color,
    val primaryDark: Color,
    val primaryLight: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val secondaryDark: Color,
    val secondaryLight: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val bgLight: Color = Color(0xFFF8FAFC),
    val surfaceLight: Color = Color(0xFFFFFFFF),
    val surfaceVariantLight: Color = Color(0xFFF1F5F9),
    val cardBorderLight: Color = Color(0xFFCBD5E1),
    val cardBorderFocused: Color = Color(0xFF94A3B8),
    val success: Color = Color(0xFF15803D),
    val successBg: Color = Color(0xFFDCFCE7),
    val successText: Color = Color(0xFF14532D),
    val warning: Color = Color(0xFFB45309),
    val warningBg: Color = Color(0xFFFEF3C7),
    val warningText: Color = Color(0xFF78350F),
    val error: Color = Color(0xFFB91C1C),
    val errorBg: Color = Color(0xFFFEE2E2),
    val errorText: Color = Color(0xFF7F1D1D),
    val info: Color = Color(0xFF0369A1),
    val infoBg: Color = Color(0xFFE0F2FE),
    val infoText: Color = Color(0xFF075985),
    val bgDark: Color = Color(0xFF0B1120),
    val surfaceDark: Color = Color(0xFF1E293B),
    val surfaceVariantDark: Color = Color(0xFF334155),
    val cardBorderDark: Color = Color(0xFF475569),
    val textPrimaryDark: Color = Color(0xFFF8FAFC),
    val textSecondaryDark: Color = Color(0xFFE2E8F0)
)

val DefaultBentoColors = getBentoColors(
    themeColor = AppThemeColor.EMERALD,
    fontColorTheme = AppFontColorTheme.HARMONIZED,
    darkTheme = false
)

val LocalBentoColors = staticCompositionLocalOf { DefaultBentoColors }

fun getBentoColors(
    themeColor: AppThemeColor,
    fontColorTheme: AppFontColorTheme,
    darkTheme: Boolean
): BentoColors {
    if (darkTheme) {
        return BentoColors(
            primary = themeColor.primaryLight,
            primaryDark = themeColor.primary,
            primaryLight = themeColor.primaryLight,
            primaryContainer = themeColor.primaryDark,
            onPrimaryContainer = themeColor.primaryContainer,
            secondary = themeColor.secondaryLight,
            secondaryDark = themeColor.secondaryDark,
            secondaryLight = themeColor.secondaryLight,
            secondaryContainer = themeColor.secondaryDark,
            onSecondaryContainer = themeColor.secondaryContainer,
            tertiary = themeColor.tertiary,
            tertiaryContainer = themeColor.tertiaryContainer,
            onTertiaryContainer = themeColor.onTertiaryContainer,
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFFCBD5E1),
            textMuted = Color(0xFF94A3B8),
            bgLight = Color(0xFF0B1120),
            surfaceLight = Color(0xFF1E293B),
            surfaceVariantLight = Color(0xFF334155),
            cardBorderLight = Color(0xFF475569),
            cardBorderFocused = themeColor.primaryLight,
            success = Color(0xFF22C55E),
            successBg = Color(0xFF14532D),
            successText = Color(0xFF86EFAC),
            warning = Color(0xFFF59E0B),
            warningBg = Color(0xFF78350F),
            warningText = Color(0xFFFDE68A),
            error = Color(0xFFEF4444),
            errorBg = Color(0xFF7F1D1D),
            errorText = Color(0xFFFCA5A5),
            info = Color(0xFF38BDF8),
            infoBg = Color(0xFF0C4A6E),
            infoText = Color(0xFFBAE6FD)
        )
    }

    // Light Theme Font Colors based on fontColorTheme & themeColor
    val (txtPrimary, txtSecondary, txtMuted) = when (fontColorTheme) {
        AppFontColorTheme.HARMONIZED -> {
            when (themeColor) {
                AppThemeColor.EMERALD -> Triple(
                    Color(0xFF022C22), // Deep Forest Slate
                    Color(0xFF134E4A), // Deep Emerald Slate
                    Color(0xFF2D5550)
                )
                AppThemeColor.OCEAN_BLUE -> Triple(
                    Color(0xFF082F49), // Deep Oceanic Slate
                    Color(0xFF0C4A6E), // Dark Ocean Teal
                    Color(0xFF2A5370)
                )
                AppThemeColor.RUBY_RED -> Triple(
                    Color(0xFF3B0716), // Deep Burgundy Slate
                    Color(0xFF501323), // Dark Crimson Slate
                    Color(0xFF642838)
                )
                AppThemeColor.AMBER_GOLD -> Triple(
                    Color(0xFF2E1700), // Deep Warm Espresso
                    Color(0xFF451A03), // Dark Amber Brown
                    Color(0xFF5C3316)
                )
                AppThemeColor.ROYAL_PURPLE -> Triple(
                    Color(0xFF20073B), // Deep Plum Slate
                    Color(0xFF33145A), // Dark Violet Slate
                    Color(0xFF4D2B70)
                )
                AppThemeColor.DARK_SLATE -> Triple(
                    Color(0xFF020617), // Pure Obsidian Slate
                    Color(0xFF1E293B), // Dark Slate
                    Color(0xFF475569)
                )
            }
        }
        AppFontColorTheme.CLASSIC_CONTRAST -> Triple(
            Color(0xFF0F172A), // Deep Slate Navy
            Color(0xFF334155), // Dark Slate
            Color(0xFF64748B)  // Slate Muted
        )
        AppFontColorTheme.TRUE_BLACK -> Triple(
            Color(0xFF000000), // True 100% Black
            Color(0xFF1F2937), // Very Dark Gray
            Color(0xFF4B5563)  // Dark Gray
        )
    }

    return BentoColors(
        primary = themeColor.primary,
        primaryDark = themeColor.primaryDark,
        primaryLight = themeColor.primaryLight,
        primaryContainer = themeColor.primaryContainer,
        onPrimaryContainer = themeColor.onPrimaryContainer,
        secondary = themeColor.secondary,
        secondaryDark = themeColor.secondaryDark,
        secondaryLight = themeColor.secondaryLight,
        secondaryContainer = themeColor.secondaryContainer,
        onSecondaryContainer = themeColor.onSecondaryContainer,
        tertiary = themeColor.tertiary,
        tertiaryContainer = themeColor.tertiaryContainer,
        onTertiaryContainer = themeColor.onTertiaryContainer,
        textPrimary = txtPrimary,
        textSecondary = txtSecondary,
        textMuted = txtMuted,
        bgLight = Color(0xFFF8FAFC),
        surfaceLight = Color(0xFFFFFFFF),
        surfaceVariantLight = Color(0xFFF1F5F9),
        cardBorderLight = Color(0xFFCBD5E1),
        cardBorderFocused = themeColor.primary,
        success = Color(0xFF15803D),
        successBg = Color(0xFFDCFCE7),
        successText = Color(0xFF14532D),
        warning = Color(0xFFB45309),
        warningBg = Color(0xFFFEF3C7),
        warningText = Color(0xFF78350F),
        error = Color(0xFFB91C1C),
        errorBg = Color(0xFFFEE2E2),
        errorText = Color(0xFF7F1D1D),
        info = Color(0xFF0369A1),
        infoBg = Color(0xFFE0F2FE),
        infoText = Color(0xFF075985)
    )
}

// Composable Getters for Universal Dynamic Binding
val BentoPrimary: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.primary

val BentoPrimaryDark: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.primaryDark

val BentoPrimaryLight: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.primaryLight

val BentoPrimaryContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.primaryContainer

val OnBentoPrimaryContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.onPrimaryContainer

val BentoSecondary: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.secondary

val BentoSecondaryDark: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.secondaryDark

val BentoSecondaryLight: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.secondaryLight

val BentoSecondaryContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.secondaryContainer

val OnBentoSecondaryContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.onSecondaryContainer

val BentoTertiary: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.tertiary

val BentoTertiaryContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.tertiaryContainer

val OnBentoTertiaryContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.onTertiaryContainer

val BentoTextPrimary: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.textPrimary

val BentoTextSecondary: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.textSecondary

val BentoTextMuted: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.textMuted

val BentoBgLight: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.bgLight

val BentoSurfaceLight: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.surfaceLight

val BentoSurfaceVariantLight: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.surfaceVariantLight

val BentoCardBorderLight: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.cardBorderLight

val BentoCardBorderFocused: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.cardBorderFocused

val BentoSuccess: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.success

val BentoSuccessBg: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.successBg

val BentoSuccessText: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.successText

val BentoWarning: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.warning

val BentoWarningBg: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.warningBg

val BentoWarningText: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.warningText

val BentoError: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.error

val BentoErrorBg: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.errorBg

val BentoErrorText: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.errorText

val BentoInfo: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.info

val BentoInfoBg: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.infoBg

val BentoInfoText: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.infoText

val BentoBgDark: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.bgDark

val BentoSurfaceDark: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.surfaceDark

val BentoSurfaceVariantDark: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.surfaceVariantDark

val BentoCardBorderDark: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.cardBorderDark

val BentoTextPrimaryDark: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.textPrimaryDark

val BentoTextSecondaryDark: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.textSecondaryDark

val BentoPrimaryDarkTheme: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.primaryLight

val BentoPrimaryContainerDarkTheme: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalBentoColors.current.primaryDark

// Aliases for backward compatibility
val EmeraldPrimary: Color @Composable @ReadOnlyComposable get() = BentoPrimary
val EmeraldPrimaryDark: Color @Composable @ReadOnlyComposable get() = BentoPrimaryDark
val EmeraldPrimaryLight: Color @Composable @ReadOnlyComposable get() = BentoPrimaryLight
val EmeraldContainer: Color @Composable @ReadOnlyComposable get() = BentoPrimaryContainer
val OnEmeraldContainer: Color @Composable @ReadOnlyComposable get() = OnBentoPrimaryContainer
val AmberSecondary: Color @Composable @ReadOnlyComposable get() = BentoSecondary
val AmberSecondaryDark: Color @Composable @ReadOnlyComposable get() = BentoSecondaryDark
val AmberContainer: Color @Composable @ReadOnlyComposable get() = BentoSecondaryContainer
val OnAmberContainer: Color @Composable @ReadOnlyComposable get() = OnBentoSecondaryContainer
val TertiaryTeal: Color @Composable @ReadOnlyComposable get() = BentoTertiary
val TertiaryContainer: Color @Composable @ReadOnlyComposable get() = BentoTertiaryContainer
val BackgroundLight: Color @Composable @ReadOnlyComposable get() = BentoBgLight
val SurfaceLight: Color @Composable @ReadOnlyComposable get() = BentoSurfaceLight
val SurfaceVariantLight: Color @Composable @ReadOnlyComposable get() = BentoSurfaceVariantLight
val TextPrimaryLight: Color @Composable @ReadOnlyComposable get() = BentoTextPrimary
val TextSecondaryLight: Color @Composable @ReadOnlyComposable get() = BentoTextSecondary
val OutlineLight: Color @Composable @ReadOnlyComposable get() = BentoCardBorderLight
val SuccessGreen: Color @Composable @ReadOnlyComposable get() = BentoSuccess
val SuccessContainer: Color @Composable @ReadOnlyComposable get() = BentoSuccessBg
val ErrorRed: Color @Composable @ReadOnlyComposable get() = BentoError
val ErrorContainer: Color @Composable @ReadOnlyComposable get() = BentoErrorBg
val WarningOrange: Color @Composable @ReadOnlyComposable get() = BentoWarning
val BackgroundDark: Color @Composable @ReadOnlyComposable get() = BentoBgDark
val SurfaceDark: Color @Composable @ReadOnlyComposable get() = BentoSurfaceDark
val SurfaceVariantDark: Color @Composable @ReadOnlyComposable get() = BentoSurfaceVariantDark
val TextPrimaryDark: Color @Composable @ReadOnlyComposable get() = BentoTextPrimaryDark
val TextSecondaryDark: Color @Composable @ReadOnlyComposable get() = BentoTextSecondaryDark
val OutlineDark: Color @Composable @ReadOnlyComposable get() = BentoCardBorderDark
