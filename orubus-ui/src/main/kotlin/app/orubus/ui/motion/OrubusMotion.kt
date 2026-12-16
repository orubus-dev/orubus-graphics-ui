package app.orubus.ui.motion

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * ═══════════════════════════════════════════════════════════════════════════
 *  Orubus Motion — the physics layer of the language.
 *
 *  Nothing in Orubus UI moves on a straight line. Every interactive surface
 *  is driven by springs — real momentum with overshoot where personality is
 *  wanted and calm where it is not. The presets are the vocabulary; use
 *  them, do not invent new curves per screen.
 *
 *    • [bouncy]     — buttons, chips, tab indicators. A little joy.
 *    • [snappy]     — switches, selections, state flips. Lands hard, no wobble.
 *    • [gentle]     — fades, progress, sheets in flight. Barely there.
 *    • [overshoot]  — menus and celebratory entrances. Full character.
 * ═══════════════════════════════════════════════════════════════════════════
 */
object OrubusMotion {

    // ---- spring presets ---------------------------------------------------

    /** Buttons, cards, tab pills — a lively settle. */
    fun <T> bouncy(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow)

    /** Switches, chips, toggles — decisive, minimal overshoot. */
    fun <T> snappy(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMedium)

    /** Sheets, scrims, progress — smooth and unhurried. */
    fun <T> gentle(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.95f, stiffness = Spring.StiffnessLow)

    /** Menus and hero entrances — visible overshoot, used sparingly. */
    fun <T> overshoot(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.38f, stiffness = 420f)

    /** Press squash — fast attack so the touch feels immediate. */
    fun <T> press(): AnimationSpec<T> =
        spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessHigh)

    // ---- durations (for the few non-spring moments) ------------------------

    const val QUICK: Int = 120
    const val BASE: Int = 220
    const val SLOW: Int = 340

    /** The house easing for non-spring fades — Material's emphasized curve. */
    val easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    fun <T> quick(): FiniteAnimationSpec<T> = tween(QUICK, easing = easing)
    fun <T> base(): FiniteAnimationSpec<T> = tween(BASE, easing = easing)
    fun <T> slow(): FiniteAnimationSpec<T> = tween(SLOW, easing = easing)
}
