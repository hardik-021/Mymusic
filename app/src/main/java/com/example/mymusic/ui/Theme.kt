package com.example.mymusic.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.mymusic.Settings

data class Palette(
    val id: String,
    val name: String,
    val dark: Boolean,
    val primary: Color,
    val background: Color,
    val surface: Color,
)

val Palettes = listOf(
    Palette("system", "Dark", true, AppColors.DarkTurquoisePrimary, AppColors.DarkBackground, AppColors.DarkCard),
    Palette("light", "Light", false, AppColors.LightTurquoisePrimary, AppColors.LightBackground, AppColors.LightCard),
    Palette("midnight", "Midnight", true, AppColors.MidnightPrimary, AppColors.MidnightBackground, AppColors.MidnightSurface),
    Palette("ocean", "Ocean", true, AppColors.OceanPrimary, AppColors.OceanBackground, AppColors.OceanSurface),
    Palette("sunset", "Sunset", true, AppColors.SunsetPrimary, AppColors.SunsetBackground, AppColors.SunsetSurface),
    Palette("forest", "Lagoon", true, AppColors.LagoonPrimary, AppColors.LagoonBackground, AppColors.LagoonSurface),
    Palette("grape", "Grape", true, AppColors.GrapePrimary, AppColors.GrapeBackground, AppColors.GrapeSurface),
    Palette("rose", "Rose", true, AppColors.RosePrimary, AppColors.RoseBackground, AppColors.RoseSurface),
    Palette("mono", "Mono", true, AppColors.MonoPrimary, AppColors.MonoBackground, AppColors.MonoSurface),
    Palette("paper", "Paper", false, AppColors.PaperPrimary, AppColors.PaperBackground, AppColors.PaperSurface),
)

private fun buildScheme(p: Palette, forceDark: Boolean): ColorScheme {
    if (p.id == "system" || p.id == "dark") return DarkColorScheme
    if (p.id == "light") return if (forceDark) DarkColorScheme else LightColorScheme
    return if (p.dark || forceDark) {
        val bg = if (!p.dark && forceDark) AppColors.DarkBackground else p.background
        val card = if (!p.dark && forceDark) AppColors.DarkCard else p.surface
        darkColorScheme(
            primary = p.primary,
            onPrimary = AppColors.Scrim,
            primaryContainer = lerp(card, p.primary, 0.25f),
            onPrimaryContainer = AppColors.OnOverlay,
            secondary = p.primary,
            onSecondary = AppColors.Scrim,
            secondaryContainer = card,
            onSecondaryContainer = AppColors.LegacyDarkOnSurface,
            tertiary = p.primary,
            onTertiary = AppColors.Scrim,
            tertiaryContainer = card,
            onTertiaryContainer = AppColors.LegacyDarkOnSurface,
            background = bg,
            onBackground = AppColors.LegacyDarkOnSurface,
            surface = bg,
            onSurface = AppColors.LegacyDarkOnSurface,
            surfaceVariant = card,
            onSurfaceVariant = AppColors.LegacyDarkOnVariant,
            surfaceContainerLowest = bg,
            surfaceContainerLow = bg,
            surfaceContainer = card,
            surfaceContainerHigh = lerp(card, AppColors.OnOverlay, 0.08f),
            surfaceContainerHighest = lerp(card, AppColors.OnOverlay, 0.14f),
            surfaceTint = Color.Transparent,
            outline = AppColors.OnOverlay.copy(alpha = 0.20f),
            outlineVariant = AppColors.OnOverlay.copy(alpha = 0.12f),
        )
    } else {
        lightColorScheme(
            primary = p.primary,
            onPrimary = AppColors.OnOverlay,
            primaryContainer = lerp(p.surface, p.primary, 0.18f),
            onPrimaryContainer = AppColors.LegacyLightOnSurface,
            secondary = p.primary,
            onSecondary = AppColors.OnOverlay,
            secondaryContainer = p.surface,
            onSecondaryContainer = AppColors.LegacyLightOnSurface,
            tertiary = p.primary,
            onTertiary = AppColors.OnOverlay,
            tertiaryContainer = p.surface,
            onTertiaryContainer = AppColors.LegacyLightOnSurface,
            background = p.background,
            onBackground = AppColors.LegacyLightOnSurface,
            surface = p.background,
            onSurface = AppColors.LegacyLightOnSurface,
            surfaceVariant = AppColors.LegacyLightVariant,
            onSurfaceVariant = AppColors.LegacyLightOnVariant,
            surfaceContainerLowest = p.surface,
            surfaceContainerLow = p.surface,
            surfaceContainer = p.surface,
            surfaceContainerHigh = lerp(p.surface, AppColors.Scrim, 0.04f),
            surfaceContainerHighest = AppColors.LegacyLightVariant,
            surfaceTint = Color.Transparent,
            outline = AppColors.Scrim.copy(alpha = 0.18f),
            outlineVariant = AppColors.Scrim.copy(alpha = 0.10f),
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun isDarkPalette(settings: Settings): Boolean {
    if (settings.appBg == "image") return true
    if (settings.themeId == "auto") return isSystemInDarkTheme()
    val pal = Palettes.firstOrNull { it.id == settings.themeId }
    return pal?.dark ?: true
}

@Composable
fun SystemBarsEffect(darkBackground: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        val applyBars = {
            val window = view.context.findActivity()?.window
            if (window != null) {
                if (Build.VERSION.SDK_INT >= 29) {
                    window.isNavigationBarContrastEnforced = false
                }
                val ctrl = WindowCompat.getInsetsController(window, view)
                ctrl.isAppearanceLightStatusBars = !darkBackground
                ctrl.isAppearanceLightNavigationBars = !darkBackground
            }
        }
        DisposableEffect(view, darkBackground) {
            applyBars()
            onDispose { }
        }
        SideEffect { applyBars() }
    }
}

@Composable
fun MyMusicTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = MyMusicTypography,
        shapes = MyMusicShapes,
        content = content,
    )
}

@Composable
fun MyMusicTheme(settings: Settings, content: @Composable () -> Unit) {
    val sysDark = isSystemInDarkTheme()
    val forceDark = settings.appBg == "image"
    val scheme: ColorScheme = when (settings.themeId) {
        "auto" -> if (sysDark || forceDark) DarkColorScheme else LightColorScheme
        "dark", "system" -> DarkColorScheme
        "light" -> if (forceDark) DarkColorScheme else LightColorScheme
        else -> {
            val pal = Palettes.firstOrNull { it.id == settings.themeId }
            if (pal != null) buildScheme(pal, forceDark) else DarkColorScheme
        }
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = MyMusicTypography,
        shapes = MyMusicShapes,
        content = content,
    )
}
