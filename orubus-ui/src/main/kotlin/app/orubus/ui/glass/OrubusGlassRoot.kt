package app.orubus.ui.glass

import android.os.Build

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import kotlin.math.roundToInt

/**
 * ═══════════════════════════════════════════════════════════════════════════
 *  OrubusGlassRoot — the glass engine of a window.
 *
 *  Place it at the top of your screen composition, above everything that
 *  glass panels should refract:
 *
 *      OrubusGlassRoot {
 *          FlowingBackground()          // what glass samples
 *          AppContent()                 // normal UI
 *          GlassMenuHost(state)         // overlays stay in-window → real glass
 *      }
 *
 *  Every frame the root records its content into a GraphicsLayer; each
 *  [Modifier.liquidGlass] panel then re-draws the recorded backdrop under
 *  itself, blurred and refracted by the AGSL liquid-glass program. Panels
 *  inside a root get TRUE glass; panels outside one gracefully degrade to a
 *  hand-drawn scrim.
 *
 *  `overlay` renders above `content` in the same window — menus, sheets and
 *  popovers must live here so their glass can see the app behind them
 *  (separate Popup windows would be invisible to the engine).
 * ═══════════════════════════════════════════════════════════════════════════
 */
@Composable
fun OrubusGlassRoot(
    modifier: Modifier = Modifier,
    captureScale: Float = 0.35f,
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    val layer: GraphicsLayer = rememberGraphicsLayer()
    val state = remember(layer) { GlassState(layer) }

    // The engine needs RenderEffect (31+). Below that, panels take the
    // drawn-frost tier and the root skips the two-pass record entirely.
    val engineOn = Build.VERSION.SDK_INT >= 31
    val scale = captureScale.coerceIn(0.15f, 1f)
    state.captureScale = scale

    // The shared glass clock — every panel flows in lockstep.
    LaunchedEffect(state) {
        while (true) {
            withFrameNanos { nanos ->
                state.time = (nanos % 3_600_000_000_000L) / 1_000_000_000f
            }
        }
    }

    CompositionLocalProvider(LocalGlassState provides if (engineOn) state else null) {
        Box(
            modifier
                .onGloballyPositioned { state.rootCoordinates = it }
                .drawWithCache {
                    onDrawWithContent {
                        if (engineOn) {
                            // Pass 1: record the backdrop (panels stand down so
                            // the layer holds only what is BEHIND glass). The
                            // capture runs at [scale] of the real pixels — the
                            // blur melts the detail, the GPU keeps the change.
                            state.recording = true
                            val scope = this
                            layer.record(
                                scope,
                                scope.layoutDirection,
                                IntSizeSize(scope.size.width * scale, scope.size.height * scale)
                            ) {
                                scale(scale, scale, pivot = Offset.Zero) {
                                    scope.drawContent()
                                }
                            }
                            state.recording = false
                        }
                        // Pass 2: draw for real — panels now refract pass 1.
                        drawContent()
                    }
                }
        ) {
            content()
            overlay()
        }
    }
}

private fun IntSizeSize(w: Float, h: Float): androidx.compose.ui.unit.IntSize =
    androidx.compose.ui.unit.IntSize(w.roundToInt(), h.roundToInt())
