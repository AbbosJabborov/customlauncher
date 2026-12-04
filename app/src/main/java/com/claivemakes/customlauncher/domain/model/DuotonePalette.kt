package com.claivemakes.customlauncher.domain.model

import androidx.compose.ui.graphics.Color

enum class DuotonePalette(
    val storageValue: String,
    val displayName: String,
    val darkBackground: Color,
    val darkSurface: Color,
    val darkSurfaceVariant: Color,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkOnSurface: Color,
    val darkOnSurfaceMuted: Color,
    val darkOutline: Color,
    val darkIconShadow: Color,
    val darkIconHighlight: Color,
    val lightBackground: Color,
    val lightSurface: Color,
    val lightSurfaceVariant: Color,
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightOnSurface: Color,
    val lightOnSurfaceMuted: Color,
    val lightOutline: Color,
    val lightIconShadow: Color,
    val lightIconHighlight: Color
) {
    SLATE_ICE(
        storageValue = "slate_ice",
        displayName = "Slate & Ice",
        darkBackground = Color(0xFF0C0F14),
        darkSurface = Color(0xFF131820),
        darkSurfaceVariant = Color(0xFF1B2330),
        darkPrimary = Color(0xFF93B8F3),
        darkOnPrimary = Color(0xFF0B111A),
        darkOnSurface = Color(0xFFE9EFF8),
        darkOnSurfaceMuted = Color(0xFF8D9CB3),
        darkOutline = Color(0xFF283344),
        darkIconShadow = Color(0xFF162030),
        darkIconHighlight = Color(0xFFD6E4FA),
        lightBackground = Color(0xFFF3F6FA),
        lightSurface = Color(0xFFE7ECF4),
        lightSurfaceVariant = Color(0xFFD9E1EE),
        lightPrimary = Color(0xFF23426B),
        lightOnPrimary = Color(0xFFF3F6FA),
        lightOnSurface = Color(0xFF142030),
        lightOnSurfaceMuted = Color(0xFF53647D),
        lightOutline = Color(0xFFC4D0E2),
        lightIconShadow = Color(0xFF1B3354),
        lightIconHighlight = Color(0xFFCBDAF0)
    ),
    INK_AMBER(
        storageValue = "ink_amber",
        displayName = "Ink & Amber",
        darkBackground = Color(0xFF100E0C),
        darkSurface = Color(0xFF191512),
        darkSurfaceVariant = Color(0xFF251F1A),
        darkPrimary = Color(0xFFE6B56E),
        darkOnPrimary = Color(0xFF171109),
        darkOnSurface = Color(0xFFF5EFE6),
        darkOnSurfaceMuted = Color(0xFFA89986),
        darkOutline = Color(0xFF362D24),
        darkIconShadow = Color(0xFF261D13),
        darkIconHighlight = Color(0xFFF5DFBE),
        lightBackground = Color(0xFFF8F4EE),
        lightSurface = Color(0xFFEFE8DE),
        lightSurfaceVariant = Color(0xFFE3D8C8),
        lightPrimary = Color(0xFF6E4718),
        lightOnPrimary = Color(0xFFF8F4EE),
        lightOnSurface = Color(0xFF261B0E),
        lightOnSurfaceMuted = Color(0xFF75634D),
        lightOutline = Color(0xFFD3C5B2),
        lightIconShadow = Color(0xFF4F3210),
        lightIconHighlight = Color(0xFFE8D3B5)
    ),
    PINE_SAGE(
        storageValue = "pine_sage",
        displayName = "Pine & Sage",
        darkBackground = Color(0xFF0B100D),
        darkSurface = Color(0xFF121A15),
        darkSurfaceVariant = Color(0xFF1A261F),
        darkPrimary = Color(0xFF8CC5A8),
        darkOnPrimary = Color(0xFF09140E),
        darkOnSurface = Color(0xFFEAF3EE),
        darkOnSurfaceMuted = Color(0xFF88A394),
        darkOutline = Color(0xFF26382E),
        darkIconShadow = Color(0xFF15261D),
        darkIconHighlight = Color(0xFFD3EDE0),
        lightBackground = Color(0xFFF2F6F3),
        lightSurface = Color(0xFFE5EDE7),
        lightSurfaceVariant = Color(0xFFD5E2D9),
        lightPrimary = Color(0xFF214E39),
        lightOnPrimary = Color(0xFFF2F6F3),
        lightOnSurface = Color(0xFF13261C),
        lightOnSurfaceMuted = Color(0xFF516E5E),
        lightOutline = Color(0xFFC0D2C6),
        lightIconShadow = Color(0xFF183D2B),
        lightIconHighlight = Color(0xFFC8E0D1)
    ),
    DUSK_ROSE(
        storageValue = "dusk_rose",
        displayName = "Dusk & Rose",
        darkBackground = Color(0xFF110D13),
        darkSurface = Color(0xFF1A141D),
        darkSurfaceVariant = Color(0xFF261D2B),
        darkPrimary = Color(0xFFD8A2C6),
        darkOnPrimary = Color(0xFF190C15),
        darkOnSurface = Color(0xFFF4ECF2),
        darkOnSurfaceMuted = Color(0xFFA792A2),
        darkOutline = Color(0xFF392B40),
        darkIconShadow = Color(0xFF26192C),
        darkIconHighlight = Color(0xFFF2D9EA),
        lightBackground = Color(0xFFF8F3F6),
        lightSurface = Color(0xFFEFE6EC),
        lightSurfaceVariant = Color(0xFFE3D5DF),
        lightPrimary = Color(0xFF632B52),
        lightOnPrimary = Color(0xFFF8F3F6),
        lightOnSurface = Color(0xFF261320),
        lightOnSurfaceMuted = Color(0xFF72566A),
        lightOutline = Color(0xFFD2C0CD),
        lightIconShadow = Color(0xFF4D1F3F),
        lightIconHighlight = Color(0xFFE8CDE0)
    ),
    CYBER_NEON(
        storageValue = "cyber_neon",
        displayName = "Cyber & Neon",
        darkBackground = Color(0xFF070B12),
        darkSurface = Color(0xFF0F1724),
        darkSurfaceVariant = Color(0xFF182436),
        darkPrimary = Color(0xFF00E5FF),
        darkOnPrimary = Color(0xFF00202B),
        darkOnSurface = Color(0xFFE0F7FA),
        darkOnSurfaceMuted = Color(0xFF70A9B4),
        darkOutline = Color(0xFF1F384F),
        darkIconShadow = Color(0xFF003847),
        darkIconHighlight = Color(0xFF80F7FF),
        lightBackground = Color(0xFFF0FBFC),
        lightSurface = Color(0xFFE0F5F8),
        lightSurfaceVariant = Color(0xFFCCEEF4),
        lightPrimary = Color(0xFF00838F),
        lightOnPrimary = Color(0xFFF0FBFC),
        lightOnSurface = Color(0xFF002C33),
        lightOnSurfaceMuted = Color(0xFF43747E),
        lightOutline = Color(0xFFB2E2EB),
        lightIconShadow = Color(0xFF005662),
        lightIconHighlight = Color(0xFFA6F3FC)
    ),
    SUNSET_ORANGE(
        storageValue = "sunset_orange",
        displayName = "Sunset & Amber",
        darkBackground = Color(0xFF140D0A),
        darkSurface = Color(0xFF201510),
        darkSurfaceVariant = Color(0xFF2F1F18),
        darkPrimary = Color(0xFFFF8A65),
        darkOnPrimary = Color(0xFF2B0B02),
        darkOnSurface = Color(0xFFFBEBE6),
        darkOnSurfaceMuted = Color(0xFFBD8E80),
        darkOutline = Color(0xFF422B22),
        darkIconShadow = Color(0xFF33160D),
        darkIconHighlight = Color(0xFFFFCCBC),
        lightBackground = Color(0xFFFCF5F2),
        lightSurface = Color(0xFFF7E8E2),
        lightSurfaceVariant = Color(0xFFEED7CE),
        lightPrimary = Color(0xFFD84315),
        lightOnPrimary = Color(0xFFFCF5F2),
        lightOnSurface = Color(0xFF321006),
        lightOnSurfaceMuted = Color(0xFF8C5646),
        lightOutline = Color(0xFFE0BDB2),
        lightIconShadow = Color(0xFF9F2B07),
        lightIconHighlight = Color(0xFFFBE3DB)
    ),
    MIDNIGHT_VIOLET(
        storageValue = "midnight_violet",
        displayName = "Midnight & Violet",
        darkBackground = Color(0xFF0D0A14),
        darkSurface = Color(0xFF161120),
        darkSurfaceVariant = Color(0xFF221A30),
        darkPrimary = Color(0xFFB388FF),
        darkOnPrimary = Color(0xFF1B004D),
        darkOnSurface = Color(0xFFF2EDFC),
        darkOnSurfaceMuted = Color(0xFF9E8DBF),
        darkOutline = Color(0xFF35284D),
        darkIconShadow = Color(0xFF261347),
        darkIconHighlight = Color(0xFFD1C4E9),
        lightBackground = Color(0xFFF6F3FB),
        lightSurface = Color(0xFFEDE7F6),
        lightSurfaceVariant = Color(0xFFE1D5F2),
        lightPrimary = Color(0xFF673AB7),
        lightOnPrimary = Color(0xFFF6F3FB),
        lightOnSurface = Color(0xFF210C4A),
        lightOnSurfaceMuted = Color(0xFF6A5393),
        lightOutline = Color(0xFFCDBCED),
        lightIconShadow = Color(0xFF512DA8),
        lightIconHighlight = Color(0xFFE4D9F7)
    ),
    MINT_TEAL(
        storageValue = "mint_teal",
        displayName = "Mint & Emerald",
        darkBackground = Color(0xFF07120F),
        darkSurface = Color(0xFF0F1F1B),
        darkSurfaceVariant = Color(0xFF172E28),
        darkPrimary = Color(0xFF64FFDA),
        darkOnPrimary = Color(0xFF003328),
        darkOnSurface = Color(0xFFE0F2F1),
        darkOnSurfaceMuted = Color(0xFF75A69B),
        darkOutline = Color(0xFF22453D),
        darkIconShadow = Color(0xFF004D40),
        darkIconHighlight = Color(0xFFA7FFEB),
        lightBackground = Color(0xFFF0F7F5),
        lightSurface = Color(0xFFE0F2F1),
        lightSurfaceVariant = Color(0xFFCCE6E3),
        lightPrimary = Color(0xFF00796B),
        lightOnPrimary = Color(0xFFF0F7F5),
        lightOnSurface = Color(0xFF002520),
        lightOnSurfaceMuted = Color(0xFF3F6E66),
        lightOutline = Color(0xFFB2DFDB),
        lightIconShadow = Color(0xFF004D40),
        lightIconHighlight = Color(0xFFB9F6CA)
    ),
    CRIMSON_GOLD(
        storageValue = "crimson_gold",
        displayName = "Crimson & Gold",
        darkBackground = Color(0xFF14080A),
        darkSurface = Color(0xFF210D10),
        darkSurfaceVariant = Color(0xFF30151A),
        darkPrimary = Color(0xFFFF5252),
        darkOnPrimary = Color(0xFF3D0002),
        darkOnSurface = Color(0xFFFDE8E8),
        darkOnSurfaceMuted = Color(0xFFC48587),
        darkOutline = Color(0xFF4D2024),
        darkIconShadow = Color(0xFF3D0C11),
        darkIconHighlight = Color(0xFFFF8A80),
        lightBackground = Color(0xFFFCF3F3),
        lightSurface = Color(0xFFF8E3E3),
        lightSurfaceVariant = Color(0xFFF2D1D1),
        lightPrimary = Color(0xFFC62828),
        lightOnPrimary = Color(0xFFFCF3F3),
        lightOnSurface = Color(0xFF380808),
        lightOnSurfaceMuted = Color(0xFF8B4D4F),
        lightOutline = Color(0xFFE5B3B3),
        lightIconShadow = Color(0xFF8E0000),
        lightIconHighlight = Color(0xFFFFCDD2)
    ),
    CUSTOM(
        storageValue = "custom",
        displayName = "Custom Theme",
        darkBackground = Color(0xFF0F1117),
        darkSurface = Color(0xFF171B24),
        darkSurfaceVariant = Color(0xFF202634),
        darkPrimary = Color(0xFF7C4DFF),
        darkOnPrimary = Color(0xFF120038),
        darkOnSurface = Color(0xFFF0EDFF),
        darkOnSurfaceMuted = Color(0xFF9086B8),
        darkOutline = Color(0xFF312A4A),
        darkIconShadow = Color(0xFF221545),
        darkIconHighlight = Color(0xFFD1C4FF),
        lightBackground = Color(0xFFF5F3FA),
        lightSurface = Color(0xFFECE7F7),
        lightSurfaceVariant = Color(0xFFDFD7F2),
        lightPrimary = Color(0xFF512DA8),
        lightOnPrimary = Color(0xFFF5F3FA),
        lightOnSurface = Color(0xFF1A0A3A),
        lightOnSurfaceMuted = Color(0xFF655294),
        lightOutline = Color(0xFFC9BCE8),
        lightIconShadow = Color(0xFF311B92),
        lightIconHighlight = Color(0xFFEDE7F6)
    );

    fun iconShadow(
        darkTheme: Boolean,
        customSecondary: Color? = null
    ): Color {
        if (this == CUSTOM && customSecondary != null) {
            return customSecondary
        }
        return if (darkTheme) darkIconShadow else lightIconShadow
    }

    fun iconHighlight(
        darkTheme: Boolean,
        customPrimary: Color? = null
    ): Color {
        if (this == CUSTOM && customPrimary != null) {
            return customPrimary
        }
        return if (darkTheme) darkIconHighlight else lightIconHighlight
    }

    fun previewAccent(
        darkTheme: Boolean,
        customPrimary: Color? = null
    ): Color {
        if (this == CUSTOM && customPrimary != null) {
            return customPrimary
        }
        return if (darkTheme) darkPrimary else lightPrimary
    }

    fun previewBase(
        darkTheme: Boolean,
        customSecondary: Color? = null
    ): Color {
        if (this == CUSTOM && customSecondary != null) {
            return customSecondary
        }
        return if (darkTheme) darkSurfaceVariant else lightSurfaceVariant
    }

    companion object {
        fun fromStorage(value: String?): DuotonePalette {
            return entries.firstOrNull { it.storageValue == value } ?: SLATE_ICE
        }
    }
}
