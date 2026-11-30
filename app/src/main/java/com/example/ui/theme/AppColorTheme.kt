package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppThemeColor(
    val key: String,
    val title: String,
    val description: String,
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
    val onTertiaryContainer: Color
) {
    EMERALD(
        key = "emerald",
        title = "Hijau Zamrud",
        description = "Segar, alami & identitas khas Kedai Mama Afnan",
        primary = Color(0xFF006C50),
        primaryDark = Color(0xFF004B37),
        primaryLight = Color(0xFF10B981),
        primaryContainer = Color(0xFFE1F8EE),
        onPrimaryContainer = Color(0xFF003828),
        secondary = Color(0xFFD9480F),
        secondaryDark = Color(0xFF9C340B),
        secondaryLight = Color(0xFFF76707),
        secondaryContainer = Color(0xFFFFE8D6),
        onSecondaryContainer = Color(0xFF491200),
        tertiary = Color(0xFF0C8599),
        tertiaryContainer = Color(0xFFE3FAFC),
        onTertiaryContainer = Color(0xFF0B424C)
    ),
    OCEAN_BLUE(
        key = "ocean_blue",
        title = "Biru Bahari",
        description = "Modern, sejuk, terpercaya & sangat nyaman di mata",
        primary = Color(0xFF0284C7),
        primaryDark = Color(0xFF0369A1),
        primaryLight = Color(0xFF38BDF8),
        primaryContainer = Color(0xFFE0F2FE),
        onPrimaryContainer = Color(0xFF075985),
        secondary = Color(0xFFEA580C),
        secondaryDark = Color(0xFFC2410C),
        secondaryLight = Color(0xFFFB923C),
        secondaryContainer = Color(0xFFFFEDD5),
        onSecondaryContainer = Color(0xFF7C2D12),
        tertiary = Color(0xFF0D9488),
        tertiaryContainer = Color(0xFFCCFBF1),
        onTertiaryContainer = Color(0xFF115E59)
    ),
    RUBY_RED(
        key = "ruby_red",
        title = "Merah Delima",
        description = "Hangat, berani, dinamis & menggugah selera kuliner",
        primary = Color(0xFFBE123C),
        primaryDark = Color(0xFF9F1239),
        primaryLight = Color(0xFFFB7185),
        primaryContainer = Color(0xFFFFE4E6),
        onPrimaryContainer = Color(0xFF881337),
        secondary = Color(0xFFD97706),
        secondaryDark = Color(0xFFB45309),
        secondaryLight = Color(0xFFFBBF24),
        secondaryContainer = Color(0xFFFEF3C7),
        onSecondaryContainer = Color(0xFF78350F),
        tertiary = Color(0xFF4F46E5),
        tertiaryContainer = Color(0xFFEEF2FF),
        onTertiaryContainer = Color(0xFF312E81)
    ),
    AMBER_GOLD(
        key = "amber_gold",
        title = "Kuning Jingga",
        description = "Ceria, ramah, hangat & penuh energi kasir",
        primary = Color(0xFFD97706),
        primaryDark = Color(0xFFB45309),
        primaryLight = Color(0xFFFBBF24),
        primaryContainer = Color(0xFFFEF3C7),
        onPrimaryContainer = Color(0xFF78350F),
        secondary = Color(0xFF059669),
        secondaryDark = Color(0xFF047857),
        secondaryLight = Color(0xFF34D399),
        secondaryContainer = Color(0xFFD1FAE5),
        onSecondaryContainer = Color(0xFF065F46),
        tertiary = Color(0xFF2563EB),
        tertiaryContainer = Color(0xFFDBEAFE),
        onTertiaryContainer = Color(0xFF1E40AF)
    ),
    ROYAL_PURPLE(
        key = "royal_purple",
        title = "Ungu Mewah",
        description = "Elegan, eksklusif, artistik & berkelas",
        primary = Color(0xFF7C3AED),
        primaryDark = Color(0xFF6D28D9),
        primaryLight = Color(0xFFA78BFA),
        primaryContainer = Color(0xFFEDE9FE),
        onPrimaryContainer = Color(0xFF5B21B6),
        secondary = Color(0xFFE11D48),
        secondaryDark = Color(0xFFBE123C),
        secondaryLight = Color(0xFFFB7185),
        secondaryContainer = Color(0xFFFFE4E6),
        onSecondaryContainer = Color(0xFF9F1239),
        tertiary = Color(0xFF0284C7),
        tertiaryContainer = Color(0xFFE0F2FE),
        onTertiaryContainer = Color(0xFF0369A1)
    ),
    DARK_SLATE(
        key = "dark_slate",
        title = "Hitam Slate",
        description = "Minimalis, profesional, monokrom & kontras tajam",
        primary = Color(0xFF1E293B),
        primaryDark = Color(0xFF0F172A),
        primaryLight = Color(0xFF475569),
        primaryContainer = Color(0xFFE2E8F0),
        onPrimaryContainer = Color(0xFF0F172A),
        secondary = Color(0xFF0284C7),
        secondaryDark = Color(0xFF0369A1),
        secondaryLight = Color(0xFF38BDF8),
        secondaryContainer = Color(0xFFE0F2FE),
        onSecondaryContainer = Color(0xFF075985),
        tertiary = Color(0xFF16A34A),
        tertiaryContainer = Color(0xFFDCFCE7),
        onTertiaryContainer = Color(0xFF14532D)
    );

    companion object {
        fun fromKey(key: String?): AppThemeColor {
            return entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: EMERALD
        }
    }
}

enum class AppFontColorTheme(
    val key: String,
    val title: String,
    val description: String
) {
    HARMONIZED(
        key = "harmonized",
        title = "Selaras Warna Tema",
        description = "Warna font menyesuaikan otomatis mengikuti nuansa tema terpilih"
    ),
    CLASSIC_CONTRAST(
        key = "classic",
        title = "Kontras Standar",
        description = "Warna font navy & dark slate standar yang tajam dan nyaman dibaca"
    ),
    TRUE_BLACK(
        key = "black",
        title = "Hitam Pekat Maksimal",
        description = "Teks 100% hitam pekat untuk keterbacaan ekstra di ruangan terang"
    );

    companion object {
        fun fromKey(key: String?): AppFontColorTheme {
            return entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: HARMONIZED
        }
    }
}
