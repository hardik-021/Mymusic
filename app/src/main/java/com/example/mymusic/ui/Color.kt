package com.example.mymusic.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

object AppColors {
    // Primary brand accent shared by Dark and Light themes
    val AccentGreen = Color(0xFF1F7A4D)

    // Clean Dark Minimal (Default)
    val DarkBackground = Color(0xFF1C1C1E)
    val DarkSurface = Color(0xFF1C1C1E)
    val DarkCard = Color(0xFF2A2A2D)
    val DarkCardElevated = Color(0xFF323236)
    val DarkCardHighest = Color(0xFF3A3A3E)
    val DarkPrimaryContainer = Color(0xFF164A30)
    val DarkTextPrimary = Color(0xFFFFFFFF)
    val DarkTextSecondary = Color(0x99FFFFFF) // 60% white
    val DarkOutline = Color(0x33FFFFFF)
    val DarkOutlineVariant = Color(0x1FFFFFFF)
    val DarkError = Color(0xFFCF6679)

    // Clean Light Minimal (Same #1F7A4D accent)
    val LightBackground = Color(0xFFF5F5F7)
    val LightSurface = Color(0xFFF5F5F7)
    val LightCard = Color(0xFFFFFFFF)
    val LightCardMuted = Color(0xFFE8E8ED)
    val LightCardElevated = Color(0xFFEFEFF2)
    val LightPrimaryContainer = Color(0xFFD8EFE2)
    val LightOnPrimaryContainer = Color(0xFF0B3520)
    val LightTextPrimary = Color(0xFF1C1C1E)
    val LightTextSecondary = Color(0xAD1C1C1E) // ~68% charcoal (>= 5.2:1 contrast on #F5F5F7 / #FFFFFF)
    val LightOutline = Color(0x331C1C1E)
    val LightOutlineVariant = Color(0x1A1C1C1E)
    val LightError = Color(0xFFB3261E)

    // Media & Overlay semantic colors
    val Scrim = Color.Black
    val OnOverlay = Color.White
    val VinylDisc = Color(0xFF111111)
    val VinylGroove = Color(0x0FFFFFFF)
    val VinylArm = Color(0xFFCCCCCC)
    val VinylPivot = Color(0xFF999999)
    val VinylStylus = Color(0xFFEEEEEE)
    val QrBackground = Color.White

    // Legacy palette accents & surfaces
    val MidnightPrimary = Color(0xFF8AB4F8)
    val MidnightBackground = Color(0xFF0F1115)
    val MidnightSurface = Color(0xFF181B22)
    val OceanPrimary = Color(0xFF4DD0E1)
    val OceanBackground = Color(0xFF08171D)
    val OceanSurface = Color(0xFF0F2530)
    val SunsetPrimary = Color(0xFFFF8A65)
    val SunsetBackground = Color(0xFF1A0F0C)
    val SunsetSurface = Color(0xFF2A1813)
    val ForestPrimary = Color(0xFF81C784)
    val ForestBackground = Color(0xFF0C150D)
    val ForestSurface = Color(0xFF16241A)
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
    primary = AppColors.AccentGreen,
    onPrimary = Color.White,
    primaryContainer = AppColors.DarkPrimaryContainer,
    onPrimaryContainer = Color.White,
    secondary = AppColors.AccentGreen,
    onSecondary = Color.White,
    secondaryContainer = AppColors.DarkCard,
    onSecondaryContainer = AppColors.DarkTextPrimary,
    tertiary = AppColors.AccentGreen,
    onTertiary = Color.White,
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
    primary = AppColors.AccentGreen,
    onPrimary = Color.White,
    primaryContainer = AppColors.LightPrimaryContainer,
    onPrimaryContainer = AppColors.LightOnPrimaryContainer,
    secondary = AppColors.AccentGreen,
    onSecondary = Color.White,
    secondaryContainer = AppColors.LightCard,
    onSecondaryContainer = AppColors.LightTextPrimary,
    tertiary = AppColors.AccentGreen,
    onTertiary = Color.White,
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
