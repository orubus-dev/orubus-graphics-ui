package app.orubus.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import app.orubus.ui.tokens.OrubusColor

/**
 * The visual style an app is running. Set once at the root (or from a
 * settings screen — it is fully hot-swappable).
 */
enum class OrubusStyle {
    /** Pure Material 3 surfaces, Orubus tokens on color & type only. */
    Material,

    /** Liquid Glass everywhere it is allowed — the signature look. */
    LiquidGlass,

    /** Neo-Brutalist ink: borders, hard shadows, vibrant fills. */
    Brutalist
}

/**
 * Everything a component needs to render in the language: which style is
 * active, whether the canvas is dark, and the resolved palette.
 */
@Immutable
data class OrubusLook(
    val style: OrubusStyle,
    val dark: Boolean,
    val canvas: Color,
    val surface: Color,
    val ink: Color,
    val onInk: Color,
    val accent: Color,
    val onAccent: Color
) {
    companion object {
        val Default = OrubusLook(
            style = OrubusStyle.LiquidGlass,
            dark = true,
            canvas = OrubusColor.Night,
            surface = OrubusColor.NightPaper,
            ink = Color.White,
            onInk = OrubusColor.Night,
            accent = OrubusColor.PRIMARY,
            onAccent = Color.White
        )
    }
}

val LocalOrubus = staticCompositionLocalOf { OrubusLook.Default }

private fun schemeOf(dark: Boolean, accent: Color): ColorScheme {
    return if (dark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = OrubusColor.TEAL,
            tertiary = OrubusColor.PINK,
            background = OrubusColor.Night,
            onBackground = Color(0xFFF2EFF7),
            surface = OrubusColor.NightPaper,
            onSurface = Color(0xFFF2EFF7),
            surfaceVariant = Color(0xFF26262E),
            onSurfaceVariant = Color(0xFFB9B7C4),
            outline = Color(0xFF3C3C46),
            error = OrubusColor.RED
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = OrubusColor.TEAL,
            tertiary = OrubusColor.PINK,
            background = OrubusColor.Paper,
            onBackground = OrubusColor.Ink,
            surface = Color.White,
            onSurface = OrubusColor.Ink,
            surfaceVariant = OrubusColor.PaperAlt,
            onSurfaceVariant = OrubusColor.InkSoft,
            outline = OrubusColor.Ink.copy(alpha = 0.35f),
            error = OrubusColor.RED
        )
    }
}

/**
 * The Orubus UI theme. Wraps Material 3 with the house tokens and publishes
 * [OrubusLook] through [LocalOrubus]. Every Orubus component reads this —
 * change the style here and the whole app re-skins in one recomposition.
 */
@Composable
fun OrubusTheme(
    style: OrubusStyle = OrubusStyle.LiquidGlass,
    darkTheme: Boolean = isSystemInDarkTheme(),
    accent: Color = OrubusColor.PRIMARY,
    content: @Composable () -> Unit
) {
    val scheme = schemeOf(darkTheme, accent)
    val look = if (darkTheme) {
        OrubusLook(
            style = style,
            dark = true,
            canvas = scheme.background,
            surface = scheme.surface,
            ink = Color.White,
            onInk = OrubusColor.Night,
            accent = accent,
            onAccent = Color.White
        )
    } else {
        OrubusLook(
            style = style,
            dark = false,
            canvas = scheme.background,
            surface = scheme.surface,
            ink = OrubusColor.Ink,
            onInk = Color.White,
            accent = accent,
            onAccent = Color.White
        )
    }
    CompositionLocalProvider(LocalOrubus provides look) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

/** Readable text color on any vibrant fill. */
fun Color.onVibrant(): Color =
    if (this.luminance() > 0.5f) OrubusColor.Ink else Color.White

private fun Color.luminance(): Float =
    0.2126f * red + 0.7152f * green + 0.0722f * blue
