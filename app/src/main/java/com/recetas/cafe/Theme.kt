/*
 * Colores, tipografía y curva de animación de la app.
 */
package com.recetas.cafe

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

/** Colores de la app. Las pantallas los toman de [LocalPalette] en vez de escribirlos directo. */
data class Palette(
    // Fondo, tarjetas, texto principal y secundario, líneas y color de acento.
    val bg: Color,
    val surf: Color,
    val ink: Color,
    val ink2: Color,
    val line: Color,
    val acc: Color,
    // Dibujo de la taza: contorno, vidrio, plato y vapor.
    val cup: Color,
    val glass: Color,
    val saucer: Color,
    val steam: Color,
    // La franja superior es igual en modo claro y oscuro.
    val band: Color = Color(0xFF2B1B13),
    val bandInk: Color = Color(0xFFF4E8D8),
    val bandInk2: Color = Color(0xFFCDB9A3),
    val bandLine: Color = Color(0xFF6B5242),
)

/** Modo claro. Si cambia `bg`, cambia también `crema` en res/values/themes.xml. */
private val Light = Palette(
    bg = Color(0xFFF6EFE6), surf = Color(0xFFFFFAF3), ink = Color(0xFF2B1B13), ink2 = Color(0xFF6E5646),
    line = Color(0xFFE4D6C4), acc = Color(0xFFA8611F), cup = Color(0xFF8C7867),
    glass = Color.White.copy(alpha = .55f), saucer = Color(0xFFE8DCCD), steam = Color(0xFFB9A796),
)

/** Modo oscuro. Si cambia `bg`, cambia también `crema` en res/values-night/colors.xml. */
private val Dark = Palette(
    bg = Color(0xFF17100B), surf = Color(0xFF22170F), ink = Color(0xFFF1E5D6), ink2 = Color(0xFFBBA893),
    line = Color(0xFF3A2A1E), acc = Color(0xFFDC9C58), cup = Color(0xFFB9A692),
    glass = Color.White.copy(alpha = .05f), saucer = Color(0xFF2E2016), steam = Color(0xFF7D6A5A),
)

/** Colores del modo actual, disponibles en cualquier pantalla. */
val LocalPalette = staticCompositionLocalOf { Light }

/** Cormorant Garamond, para títulos y números: da aire de menú impreso. Un mismo archivo trae todos los grosores. */
val Display = FontFamily(
    Font(R.font.cormorant_garamond, FontWeight.Medium),
    Font(R.font.cormorant_garamond, FontWeight.SemiBold),
    Font(R.font.cormorant_garamond, FontWeight.Bold),
)

/** Curva de casi todas las animaciones: parte rápido y frena con suavidad. */
val Gentle = CubicBezierEasing(.22f, .8f, .24f, 1f)

/** Aplica los colores claros u oscuros según el tema del teléfono. */
@Composable
fun CafeTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val p = if (dark) Dark else Light
    val scheme = if (dark) {
        darkColorScheme(primary = p.acc, background = p.bg, surface = p.surf, onSurface = p.ink, onBackground = p.ink)
    } else {
        lightColorScheme(primary = p.acc, background = p.bg, surface = p.surf, onSurface = p.ink, onBackground = p.ink)
    }
    CompositionLocalProvider(LocalPalette provides p) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
