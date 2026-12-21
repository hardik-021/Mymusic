package com.example.mymusic.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

object AppColors {
    // Turquoise brand accents
    val DarkTurquoisePrimary = Color(0xFF2EC4B6)
    val DarkTurquoiseOnPrimary = Color(0xFF00201D)
    val DarkTurquoiseContainer = Color(0xFF0F5F58)
    val DarkTurquoiseSoft = Color(0xFF7FE3DA)

    val LightTurquoisePrimary = Color(0xFF0E8F84)
    val LightTurquoiseOnPrimary = Color(0xFFFFFFFF)
    val LightTurquoiseContainer = Color(0xFFD5F2EF)
    val LightOnTurquoiseContainer = Color(0xFF00201D)

    // Clean Dark Minimal (Default)
    val DarkBackground = Color(0xFF1C1C1E)
    val DarkSurface = Color(0xFF1C1C1E)
    val DarkCard = Color(0xFF2A2A2D)
    val DarkCardElevated = Color(0xFF323236)
    val DarkCardHighest = Color(0xFF3A3A3E)
    val DarkTextPrimary = Color(0xFFFFFFFF)
    val DarkTextSecondary = Color(0x99FFFFFF) // 60% white
    val DarkOutline = Color(0x33FFFFFF)
    val DarkOutlineVariant = Color(0x1FFFFFFF)
    val DarkError = Color(0xFFCF6679)

    // Clean Light Minimal (Turquoise accent)
    val LightBackground = Color(0xFFF5F5F7)
    val LightSurface = Color(0xFFF5F5F7)
    val LightCard = Color(0xFFFFFFFF)
    val LightCardMuted = Color(0xFFE8E8ED)
    val LightCardElevated = Color(0xFFEFEFF2)
    val LightTextPrimary = Color(0xFF1C1C1E)
    val LightTextSecondary = Color(0xAD1C1C1E) // ~68% charcoal (>= 5.2:1 contrast on #F5F5F7 / #FFFFFF)
    val LightOutline = Color(0x331C1C1E)
    val LightOutlineVariant = Color(0x1A1C1C1E)
    val LightError = Color(0xFFB3261E)

    // Media & Overlay semantic colors
    val Scrim = Color.Black
    val OnOverlay = Color.White
    val WhiteButtonSurface = Color.White
    val WhiteButtonContent = Color(0xFF1C1C1E)
    val ScrubberPillBackground = Color.White
    val ScrubberPillContent = Color(0xFF1C1C1E)
    val LogoCircleBackground = Color(0xFFEAF7FF)
    val RecapGradientStart = Color(0xFF0E8F84)
    val RecapGradientEnd = Color(0xFF1E78FF)
    val GoldRank = Color(0xFFF5C451)
    val AlertBadgeRed = Color(0xFFEF4444)
    val SkinSwatchCyan = Color(0xFF2EC4B6)
    val SkinSwatchAmber = Color(0xFFFFB74D)
    val SkinSwatchPink = Color(0xFFFF6B9D)
    val VinylDisc = Color(0xFF111111)
    val VinylDiscRim = Color(0xFF262930)
    val VinylGroove = Color(0x0FFFFFFF)
    val VinylArm = Color(0xFFE2E8F0)
    val VinylPivot = Color(0xFFCBD5E1)
    val VinylPivotStroke = Color(0xFF334155)
    val VinylPivotCenter = Color(0xFF475569)
    val VinylStylus = Color(0xFFF8FAFC)
    val QrBackground = Color.White

    // Now Playing styles & Theme Picker
    val VinylGradient1 = Color(0xFF16325B)
    val VinylGradient2 = Color(0xFF354B7E)
    val VinylGradient3 = Color(0xFF8E86B2)
    val VinylGradient4 = Color(0xFF1C2331)
    val VinylGradient5 = Color(0xFF0B0E14)

    val RingGradient1 = Color(0xFF6E4F8F)
    val RingGradient2 = Color(0xFF5C759E)
    val RingGradient3 = Color(0xFFD48C7A)
    val RingGradient4 = Color(0xFF5C4966)

    val LightPlayerGradient1 = Color(0xFFDBEAFE)
    val LightPlayerGradient2 = Color(0xFFF0F9FF)
    val LightPlayerGradient3 = Color(0xFFF8FAFC)
    val LightPlayerText = Color(0xFF0F172A)

    val FavoriteHeart = Color(0xFFEF4444)

    // Part 2 dark glass Three-Dot Menu bottom sheet
    val GlassSheetTop = Color(0xF51E3A5F)
    val GlassSheetBottom = Color(0xFA152A45)
    val GlassTileSurface = Color(0x14FFFFFF)
    val GlassTileBorder = Color(0x14FFFFFF)

    // Optional theme palette accents & surfaces
    val MidnightPrimary = Color(0xFF8AB4F8)
    val MidnightBackground = Color(0xFF0F1115)
    val MidnightSurface = Color(0xFF181B22)
    val OceanPrimary = Color(0xFF4DD0E1)
    val OceanBackground = Color(0xFF08171D)
    val OceanSurface = Color(0xFF0F2530)
    val SunsetPrimary = Color(0xFFFF8A65)
    val SunsetBackground = Color(0xFF1A0F0C)
    val SunsetSurface = Color(0xFF2A1813)
    val LagoonPrimary = Color(0xFF2EC4B6)
    val LagoonBackground = Color(0xFF081A19)
    val LagoonSurface = Color(0xFF102A28)
    val GrapePrimary = Color(0xFFBA8CFF)
    val GrapeBackground = Color(0xFF140F1D)
    val GrapeSurface = Color(0xFF1E1730)
    val RosePrimary = Color(0xFFFF80AB)
    val RoseBackground = Color(0xFF1C0D13)
    val RoseSurface = Color(0xFF2B141E)
    val MonoPrimary = Color(0xFFEEEEEE)
    val MonoBackground = Color(0xFF000000)
    val MonoSurface = Color(0xFF121212)
    val PaperPrimary = Color(0xFF2E5BFF)
    val PaperBackground = Color(0xFFF7F7FA)
    val PaperSurface = Color(0xFFFFFFFF)

    // Legacy palette text/surface neutrals
    val LegacyDarkOnSurface = Color(0xFFECECEC)
    val LegacyDarkOnVariant = Color(0xFFB8B8C0)
    val LegacyLightOnSurface = Color(0xFF1B1B1F)
    val LegacyLightVariant = Color(0xFFE6E6EC)
    val LegacyLightOnVariant = Color(0xFF55555E)
}

val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = AppColors.DarkTurquoisePrimary,
    onPrimary = AppColors.DarkTurquoiseOnPrimary,
    primaryContainer = AppColors.DarkTurquoiseContainer,
    onPrimaryContainer = AppColors.DarkTurquoiseSoft,
    secondary = AppColors.DarkTurquoisePrimary,
    onSecondary = AppColors.DarkTurquoiseOnPrimary,
    secondaryContainer = AppColors.DarkCard,
    onSecondaryContainer = AppColors.DarkTextPrimary,
    tertiary = AppColors.DarkTurquoiseSoft,
    onTertiary = AppColors.DarkTurquoiseOnPrimary,
    tertiaryContainer = AppColors.DarkCard,
    onTertiaryContainer = AppColors.DarkTextPrimary,
    background = AppColors.DarkBackground,
    onBackground = AppColors.DarkTextPrimary,
    surface = AppColors.DarkSurface,
    onSurface = AppColors.DarkTextPrimary,
    surfaceVariant = AppColors.DarkCard,
    onSurfaceVariant = AppColors.DarkTextSecondary,
    surfaceContainerLowest = AppColors.DarkBackground,
    surfaceContainerLow = AppColors.DarkBackground,
    surfaceContainer = AppColors.DarkCard,
    surfaceContainerHigh = AppColors.DarkCardElevated,
    surfaceContainerHighest = AppColors.DarkCardHighest,
    surfaceTint = Color.Transparent,
    outline = AppColors.DarkOutline,
    outlineVariant = AppColors.DarkOutlineVariant,
    error = AppColors.DarkError,
    onError = Color.Black,
)

val LightColorScheme: ColorScheme = lightColorScheme(
    primary = AppColors.LightTurquoisePrimary,
    onPrimary = AppColors.LightTurquoiseOnPrimary,
    primaryContainer = AppColors.LightTurquoiseContainer,
    onPrimaryContainer = AppColors.LightOnTurquoiseContainer,
    secondary = AppColors.LightTurquoisePrimary,
    onSecondary = AppColors.LightTurquoiseOnPrimary,
    secondaryContainer = AppColors.LightCard,
    onSecondaryContainer = AppColors.LightTextPrimary,
    tertiary = AppColors.LightTurquoisePrimary,
    onTertiary = AppColors.LightTurquoiseOnPrimary,
    tertiaryContainer = AppColors.LightCard,
    onTertiaryContainer = AppColors.LightTextPrimary,
    background = AppColors.LightBackground,
    onBackground = AppColors.LightTextPrimary,
    surface = AppColors.LightSurface,
    onSurface = AppColors.LightTextPrimary,
    surfaceVariant = AppColors.LightCardMuted,
    onSurfaceVariant = AppColors.LightTextSecondary,
    surfaceContainerLowest = AppColors.LightCard,
    surfaceContainerLow = AppColors.LightCard,
    surfaceContainer = AppColors.LightCard,
    surfaceContainerHigh = AppColors.LightCardElevated,
    surfaceContainerHighest = AppColors.LightCardMuted,
    surfaceTint = Color.Transparent,
    outline = AppColors.LightOutline,
    outlineVariant = AppColors.LightOutlineVariant,
    error = AppColors.LightError,
    onError = Color.White,
)
