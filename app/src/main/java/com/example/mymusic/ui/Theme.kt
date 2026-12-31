package com.example.mymusic.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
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
import com.example.mymusic.normalizeThemeId

data class Palette(
    val id: String,
    val name: String,
    val dark: Boolean,
    val primary: Color,
    val background: Color,
    val surface: Color,
)

val DarkPalettes = listOf(
    Palette("charcoal", "Charcoal", true, AppColors.DarkTurquoisePrimary, Color(0xFF1C1C1E), Color(0xFF2A2A2D)),
    Palette("amoled", "AMOLED Black", true, AppColors.DarkTurquoisePrimary, Color(0xFF000000), Color(0xFF121215)),
    Palette("midnight_blue", "Midnight Blue", true, AppColors.DarkTurquoisePrimary, Color(0xFF0B1324), Color(0xFF16223B)),
    Palette("deep_purple", "Deep Purple", true, AppColors.DarkTurquoisePrimary, Color(0xFF140D22), Color(0xFF211736)),
    Palette("forest", "Forest", true, AppColors.DarkTurquoisePrimary, Color(0xFF0B1912), Color(0xFF142A1F)),
)

val LightPalettes = listOf(
    Palette("pure_white", "Pure White", false, AppColors.LightTurquoisePrimary, Color(0xFFFFFFFF), Color(0xFFF4F5F8)),
    Palette("cream", "Cream", false, AppColors.LightTurquoisePrimary, Color(0xFFFAF5EB), Color(0xFFFFFFFF)),
    Palette("sky_blue", "Sky Blue", false, AppColors.LightTurquoisePrimary, Color(0xFFEDF6FF), Color(0xFFFFFFFF)),
    Palette("mint", "Mint", false, AppColors.LightTurquoisePrimary, Color(0xFFECF9F3), Color(0xFFFFFFFF)),
    Palette("rose", "Rose", false, AppColors.LightTurquoisePrimary, Color(0xFFFDF0F4), Color(0xFFFFFFFF)),
)

val Palettes: List<Palette> = DarkPalettes + LightPalettes

fun resolvePalette(themeId: String?): Palette {
    val canonical = normalizeThemeId(themeId)
    return Palettes.firstOrNull { it.id == canonical } ?: DarkPalettes.first()
}

private fun buildScheme(p: Palette): ColorScheme {
    if (p.id == "charcoal") return DarkColorScheme
    if (p.id == "pure_white") return LightColorScheme
    return if (p.dark) {
        darkColorScheme(
            primary = AppColors.DarkTurquoisePrimary,
            onPrimary = AppColors.DarkTurquoiseOnPrimary,
            primaryContainer = AppColors.DarkTurquoiseContainer,
            onPrimaryContainer = AppColors.DarkTurquoiseSoft,
            secondary = AppColors.DarkTurquoisePrimary,
            onSecondary = AppColors.DarkTurquoiseOnPrimary,
            secondaryContainer = p.surface,
            onSecondaryContainer = AppColors.DarkTextPrimary,
            tertiary = AppColors.DarkTurquoiseSoft,
            onTertiary = AppColors.DarkTurquoiseOnPrimary,
            tertiaryContainer = p.surface,
            onTertiaryContainer = AppColors.DarkTextPrimary,
            background = p.background,
            onBackground = AppColors.DarkTextPrimary,
            surface = p.background,
            onSurface = AppColors.DarkTextPrimary,
            surfaceVariant = lerp(p.surface, Color.White, 0.06f),
            onSurfaceVariant = AppColors.DarkTextSecondary,
            surfaceContainerLowest = p.background,
            surfaceContainerLow = lerp(p.background, p.surface, 0.5f),
            surfaceContainer = p.surface,
            surfaceContainerHigh = lerp(p.surface, Color.White, 0.08f),
            surfaceContainerHighest = lerp(p.surface, Color.White, 0.14f),
            surfaceTint = Color.Transparent,
            outline = AppColors.DarkOutline,
            outlineVariant = AppColors.DarkOutlineVariant,
            error = AppColors.DarkError,
            onError = Color.Black,
        )
    } else {
        val high = lerp(p.surface, p.background, 0.45f)
        val highest = lerp(p.surface, p.background, 0.80f)
        lightColorScheme(
            primary = AppColors.LightTurquoisePrimary,
            onPrimary = AppColors.LightTurquoiseOnPrimary,
            primaryContainer = AppColors.LightTurquoiseContainer,
            onPrimaryContainer = AppColors.LightOnTurquoiseContainer,
            secondary = AppColors.LightTurquoisePrimary,
            onSecondary = AppColors.LightTurquoiseOnPrimary,
            secondaryContainer = p.surface,
            onSecondaryContainer = AppColors.LightTextPrimary,
            tertiary = AppColors.LightTurquoisePrimary,
            onTertiary = AppColors.LightTurquoiseOnPrimary,
            tertiaryContainer = p.surface,
            onTertiaryContainer = AppColors.LightTextPrimary,
            background = p.background,
            onBackground = AppColors.LightTextPrimary,
            surface = p.background,
            onSurface = AppColors.LightTextPrimary,
            surfaceVariant = highest,
            onSurfaceVariant = AppColors.LightTextSecondary,
            surfaceContainerLowest = p.surface,
            surfaceContainerLow = p.surface,
            surfaceContainer = p.surface,
            surfaceContainerHigh = high,
            surfaceContainerHighest = highest,
            surfaceTint = Color.Transparent,
            outline = AppColors.LightOutline,
            outlineVariant = AppColors.LightOutlineVariant,
            error = AppColors.LightError,
            onError = Color.White,
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun isDarkPalette(settings: Settings): Boolean = resolvePalette(settings.themeId).dark

/** Overlay tint alpha over custom background images so foreground text stays readable in both dark and light themes. */
fun customBackgroundOverlayColor(settings: Settings): Color {
    val pal = resolvePalette(settings.themeId)
    return if (pal.dark) {
        Color.Black.copy(alpha = settings.dim.coerceIn(Dimens.MinBackdropDim, Dimens.MaxBackdropDim))
    } else {
        // Map dim [0.20..0.85] -> [0.68..0.92] light wash so dark ink remains high contrast over any photo
        val washAlpha = (0.58f + settings.dim * 0.40f).coerceIn(0.65f, 0.92f)
        pal.background.copy(alpha = washAlpha)
    }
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
    val pal = resolvePalette(settings.themeId)
    MaterialTheme(
        colorScheme = buildScheme(pal),
        typography = MyMusicTypography,
        shapes = MyMusicShapes,
        content = content,
    )
}
