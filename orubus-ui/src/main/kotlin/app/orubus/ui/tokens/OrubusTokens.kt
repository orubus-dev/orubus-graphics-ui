package app.orubus.ui.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * ═══════════════════════════════════════════════════════════════════════════
 *  Orubus UI — design tokens.
 *
 *  Orubus UI is the house design language: Material 3 semantics carrying a
 *  body of Neo-Brutalist ink and a skin of Liquid Glass.
 *
 *    • Material 3 gives structure — color roles, states, accessibility.
 *    • Neo-Brutalism gives attitude — heavy ink borders, hard offset
 *      shadows, vibrant fills, loud type.
 *    • Glassmorphism gives air — real backdrop blur with refraction,
 *      specular rims and flowing light.
 * ═══════════════════════════════════════════════════════════════════════════
 */
object OrubusColor {

    // ---- canvases & ink ----
    val Paper = Color(0xFFFBF5EA)      // warm cream canvas (light theme)
    val PaperAlt = Color(0xFFF2E9DA)   // slightly deeper cream for wells
    val Ink = Color(0xFF141414)        // borders, headings, hard shadows
    val InkSoft = Color(0xFF3A3A3A)
    val Night = Color(0xFF0E0E12)      // dark canvas
    val NightPaper = Color(0xFF1B1B22) // dark surfaces

    // ---- the vibrant set (brutalist fills / accents) ----
    val RED = Color(0xFFFF4D4D)
    val YOLK = Color(0xFFFFD23F)
    val VIOLET = Color(0xFF7B5CFF)
    val TEAL = Color(0xFF22C4AE)
    val PINK = Color(0xFFFF7AC6)
    val SKY = Color(0xFF4B9EFF)
    val LIME = Color(0xFF3ED47E)
    val TANG = Color(0xFFFF9F1C)

    /** Default accent of the language. */
    val PRIMARY = VIOLET
}

/** Corner radii. Glass breathes in large radii; brutalism keeps a tight 10. */
object OrubusShape {
    val radiusSheet: Dp = 28.dp
    val radiusPanel: Dp = 24.dp
    val radiusCard: Dp = 20.dp
    val radiusRow: Dp = 16.dp
    val radiusChip: Dp = 14.dp
    val radiusBrutal: Dp = 10.dp
    val radiusPill: Dp = 100.dp
}

/** Spacing on a 4dp grid. */
object OrubusSpace {
    val xs: Dp = 4.dp
    val s: Dp = 8.dp
    val m: Dp = 12.dp
    val l: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp
}

/**
 * Type scale — brutalist in weight, material in rhythm. Bold everywhere;
 * display carries the attitude, caption stays tight and tracked.
 */
object OrubusType {
    val display = TextStyle(
        fontSize = 34.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = (-0.5).sp
    )
    val title = TextStyle(
        fontSize = 22.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp
    )
    val heading = TextStyle(
        fontSize = 17.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Bold
    )
    val body = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Medium
    )
    val label = TextStyle(
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold
    )
    val caption = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.4.sp
    )
}

/** Border widths & hard-shadow depths of the brutalist layer. */
object OrubusBrutal {
    val borderWidth: Dp = 2.dp
    val borderWidthHeavy: Dp = 3.dp
    val shadowDepth: Dp = 5.dp
    val shadowDepthSoft: Dp = 3.dp
}
