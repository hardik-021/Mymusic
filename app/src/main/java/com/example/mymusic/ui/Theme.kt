package com.example.mymusic.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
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
    Palette("midnight", "Midnight", true, Color(0xFF8AB4F8), Color(0xFF0F1115), Color(0xFF181B22)),
    Palette("ocean", "Ocean", true, Color(0xFF4DD0E1), Color(0xFF08171D), Color(0xFF0F2530)),
    Palette("sunset", "Sunset", true, Color(0xFFFF8A65), Color(0xFF1A0F0C), Color(0xFF2A1813)),
    Palette("forest", "Forest", true, Color(0xFF81C784), Color(0xFF0C150D), Color(0xFF16241A)),
    Palette("grape", "Grape", true, Color(0xFFBA8CFF), Color(0xFF140F1D), Color(0xFF1E1730)),
    Palette("rose", "Rose", true, Color(0xFFFF80AB), Color(0xFF1C0D13), Color(0xFF2B141E)),
    Palette("mono", "Mono", true, Color(0xFFEEEEEE), Color(0xFF000000), Color(0xFF121212)),
    Palette("paper", "Paper", false, Color(0xFF2E5BFF), Color(0xFFF7F7FA), Color(0xFFFFFFFF)),
)

private fun buildScheme(p: Palette, forceDark: Boolean): ColorScheme =
    if (p.dark || forceDark) {
        darkColorScheme(
            primary = p.primary,
            onPrimary = Color.Black,
            secondary = p.primary,
            background = p.background,
            onBackground = Color(0xFFECECEC),
            surface = p.surface,
            onSurface = Color(0xFFECECEC),
            surfaceVariant = lerp(p.surface, Color.White, 0.10f),
            onSurfaceVariant = Color(0xFFB8B8C0),
        )
    } else {
        lightColorScheme(
            primary = p.primary,
            onPrimary = Color.White,
            secondary = p.primary,
            background = p.background,
            onBackground = Color(0xFF1B1B1F),
            surface = p.surface,
            onSurface = Color(0xFF1B1B1F),
            surfaceVariant = Color(0xFFE6E6EC),
            onSurfaceVariant = Color(0xFF55555E),
        )
    }

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun isDarkPalette(settings: Settings): Boolean {
    val sysDark = isSystemInDarkTheme()
    val pal = Palettes.firstOrNull { it.id == settings.themeId }
    return settings.appBg == "image" || (pal?.dark ?: sysDark)
}

@Composable
fun SystemBarsEffect(darkBackground: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            val ctrl = WindowCompat.getInsetsController(window, view)
            ctrl.isAppearanceLightStatusBars = !darkBackground
            ctrl.isAppearanceLightNavigationBars = !darkBackground
        }
    }
}

@Composable
fun MyMusicTheme(settings: Settings, content: @Composable () -> Unit) {
    val ctx = LocalContext.current
    val sysDark = isSystemInDarkTheme()
    val forceDark = settings.appBg == "image"
    val pal = Palettes.firstOrNull { it.id == settings.themeId }
    val scheme: ColorScheme = when {
        pal != null -> buildScheme(pal, forceDark)
        Build.VERSION.SDK_INT >= 31 ->
            if (sysDark || forceDark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        sysDark || forceDark -> darkColorScheme()
        else -> lightColorScheme()
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
