package app.orubus.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * ═══════════════════════════════════════════════════════════════════════════
 *  Press physics.
 *
 *  `Modifier.pressScale(interactionSource)` — spring-driven squash. Pair the
 *  returned interaction source with the clickable so touch state flows in.
 *
 *  `Modifier.orubusEnter(index)` — staggered spring entrance for lists and
 *  sections: rise, fade and breathe in with [OrubusMotion.bouncy].
 * ═══════════════════════════════════════════════════════════════════════════
 */

/** Spring-squash driven by the given interaction source. */
@Composable
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    scaleDown: Float = 0.96f
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) scaleDown else 1f,
        animationSpec = OrubusMotion.press(),
        label = "orubus-press-scale"
    )
    return this.scale(scale)
}

/**
 * Staggered spring entrance. `index` offsets the delay by 40ms per item —
 * pass the item position for lists, 0 for heroes.
 */
@Composable
fun Modifier.orubusEnter(
    index: Int = 0,
    fromY: Dp = 26.dp,
    startDelay: Long = 0
): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(startDelay + index * 40L)
        progress.animateTo(1f, OrubusMotion.bouncy())
    }
    val p = progress.value
    return this.graphicsLayer {
        alpha = p
        translationY = (1f - p) * fromY.toPx()
        val s = 0.94f + 0.06f * p
        scaleX = s
        scaleY = s
    }
}
