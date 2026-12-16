package app.orubus.ui.glass

import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import app.orubus.ui.tokens.OrubusColor

/**
 * ═══════════════════════════════════════════════════════════════════════════
 *  Modifier.orubusFlow — the living material-flow surface.
 *
 *  An animated liquid gradient: domain-warped noise gliding through three
 *  brand colors, on the AGSL [AGSL_FLOW] program (API 33+). Below 33 it
 *  falls back to a slow breathing linear gradient — same palette, calmer
 *  body.
 *
 *      Box(Modifier.fillMaxSize().orubusFlow(OrubusFlow.VioletDawn))
 * ═══════════════════════════════════════════════════════════════════════════
 */
@Composable
fun Modifier.orubusFlow(
    colors: List<Color>,
    speed: Float = 1f,
    enabled: Boolean = true
): Modifier {
    if (!enabled) return this
    val safe = if (colors.size >= 3) colors else colors + listOf(
        OrubusColor.VIOLET, OrubusColor.TEAL, OrubusColor.YOLK
    )

    if (Build.VERSION.SDK_INT >= 33) {
        val time = remember { mutableStateOf(0f) }
        val shader = remember(safe) { GlassRender.flowShader() }
        LaunchedEffect(safe, speed) {
            val start = withFrameNanos { it }
            while (true) {
                withFrameNanos { now ->
                    time.value = ((now - start) / 1_000_000_000f) * speed
                }
            }
        }
        return this.drawBehind {
            GlassRender.applyFlowUniforms(shader, size, time.value, safe.map { it.toArgb() })
            drawIntoCanvas { canvas ->
                val p = android.graphics.Paint()
                p.shader = shader
                canvas.nativeCanvas.drawRect(
                    0f, 0f, size.width, size.height, p
                )
            }
        }
    } else {
        // Breathing gradient fallback.
        val shift = rememberInfiniteTransition(label = "orubus-flow-fallback").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(6000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "orubus-flow-fallback-x"
        )
        return this.drawBehind {
            val w = size.width
            val h = size.height
            val k = shift.value
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(safe[0], safe[2], safe[1]),
                    start = Offset(w * (0.2f + 0.6f * k), h * 0.1f),
                    end = Offset(w * (0.8f - 0.6f * k), h * 0.9f)
                )
            )
        }
    }
}

/** House flow palettes. */
object OrubusFlow {
    val VioletDawn = listOf(OrubusColor.VIOLET, OrubusColor.PINK, OrubusColor.YOLK)
    val Lagoon = listOf(OrubusColor.TEAL, OrubusColor.SKY, OrubusColor.VIOLET)
    val Citrus = listOf(OrubusColor.TANG, OrubusColor.RED, OrubusColor.YOLK)
    val Meadow = listOf(OrubusColor.LIME, OrubusColor.TEAL, OrubusColor.SKY)
    val Ink = listOf(Color(0xFF16161C), Color(0xFF23232E), Color(0xFF101018))
}
