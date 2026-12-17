package app.orubus.ui.glass

import android.os.Build
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.orubus.ui.LocalOrubus
import app.orubus.ui.tokens.OrubusShape

/**
 * ═══════════════════════════════════════════════════════════════════════════
 *  Modifier.liquidGlass — the signature Orubus surface.
 *
 *  Inside an [OrubusGlassRoot] on Android 13+, this renders TRUE liquid
 *  glass: the recorded backdrop is blurred, then run through the AGSL
 *  program — edge refraction, chromatic fringe, specular rim, inner shadow,
 *  living wobble, travelling sheen, grain.
 *
 *  Tiers:
 *    • API 33+ with root  → full AGSL pipeline (blur → shader).
 *    • API 31–32 with root → real backdrop blur + drawn frost/scrim/sheen.
 *    • otherwise           → drawn frost (scrim + sheen + hairline bevel),
 *                            the classic look, zero engine required.
 * ═══════════════════════════════════════════════════════════════════════════
 */
@Composable
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(OrubusShape.radiusPanel),
    style: GlassStyle = GlassStyle.Frosted,
    enabled: Boolean = true
): Modifier {
    val state = LocalGlassState.current
    val look = LocalOrubus.current

    // Local clock fallback for panels used outside a root.
    val localTime = remember { mutableStateOf(0f) }
    LaunchedEffect(state) {
        if (state != null) return@LaunchedEffect
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                localTime.value = ((now - start) % 3_600_000_000_000L) / 1_000_000_000f
            }
        }
    }

    val coords = remember { mutableStateOf<LayoutCoordinates?>(null) }

    return this
        .onGloballyPositioned { coords.value = it }
        .drawWithCache {
            val resolvedTint = if (style.tint == Color.Unspecified) {
                if (look.dark) Color.White.copy(alpha = 0.07f)
                else Color.White.copy(alpha = 0.42f)
            } else style.tint

            onDrawWithContent {
                val panelCoords = coords.value
                val rootCoords = state?.rootCoordinates
                val layer = state?.layer
                val path = shape.outlinePathOf(size, layoutDirection, this)
                val useBackdrop = enabled && state != null && layer != null &&
                    rootCoords != null && panelCoords != null && !state.recording

                when {
                    // ---------- tier 1: full AGSL pipeline ----------
                    // guarded: a device whose shader stack went sick falls
                    // through to frost instead of crashing the frame loop
                    useBackdrop && Build.VERSION.SDK_INT >= 33 -> {
                        val s = state!!
                        val l = layer!!
                        // Backdrop texture lives at captureScale of root px.
                        // Every geometry uniform below is expressed in TEXTURE
                        // pixels; the draw call scales the texture back up so
                        // the panel sees a full-res backdrop again.
                        val sc = s.captureScale.coerceIn(0.15f, 1f)
                        val posInRoot = rootCoords!!.localPositionOf(panelCoords!!, Offset.Zero)
                        val effect = GlassRender.liquidGlassEffectOrNull(
                            layerSize = l.size,
                            panelPos = Offset(posInRoot.x * sc, posInRoot.y * sc),
                            panelSize = Size(size.width * sc, size.height * sc),
                            cornerRadiusPx = shape.cornerRadiusPx(size, this, style.corner) * sc,
                            blurPx = (style.blur.toPx() * sc).coerceAtLeast(1f),
                            edgeWidthPx = style.edgeWidth.toPx() * sc,
                            distortPx = style.distort.toPx() * sc,
                            dispersion = style.dispersion,
                            depth = style.depth,
                            flowPx = style.flow.toPx() * sc,
                            spec = style.spec,
                            sat = style.sat,
                            time = s.time,
                            tint = resolvedTint.toArgb()
                        )
                        if (effect != null) {
                            clipPath(path) {
                                try {
                                    l.renderEffect = effect.asComposeRenderEffect()
                                    translate(-posInRoot.x, -posInRoot.y) {
                                        scale(1f / sc, 1f / sc, pivot = Offset.Zero) {
                                            drawLayer(l)
                                        }
                                    }
                                } catch (t: Throwable) {
                                    // a GPU hiccup mid-frame must never kill
                                    // the draw — frost takes this panel
                                    drawFrost(path, look.dark, resolvedTint, style.fallbackAlpha)
                                } finally {
                                    l.renderEffect = null
                                }
                            }
                        } else {
                            clipPath(path) {
                                drawFrost(path, look.dark, resolvedTint, style.fallbackAlpha)
                            }
                        }
                        drawHairline(path, look.dark)
                    }

                    // ---------- tier 2: real blur, drawn frost ----------
                    useBackdrop && Build.VERSION.SDK_INT >= 31 -> {
                        val l = layer!!
                        val sc = state!!.captureScale.coerceIn(0.15f, 1f)
                        val posInRoot = rootCoords!!.localPositionOf(panelCoords!!, Offset.Zero)
                        val blurPx = (style.blur.toPx() * sc).coerceAtLeast(1f)
                        val blurEffect = GlassRender.blurOnlyEffectOrNull(blurPx)
                        if (blurEffect != null) {
                            clipPath(path) {
                                try {
                                    l.renderEffect = blurEffect.asComposeRenderEffect()
                                    translate(-posInRoot.x, -posInRoot.y) {
                                        scale(1f / sc, 1f / sc, pivot = Offset.Zero) {
                                            drawLayer(l)
                                        }
                                    }
                                } finally {
                                    l.renderEffect = null
                                }
                            }
                        }
                        drawFrost(path, look.dark, resolvedTint, style.fallbackAlpha)
                        drawHairline(path, look.dark)
                    }

                    // ---------- tier 3: drawn frost ----------
                    // (also stands down during the backdrop record pass —
                    // panels must not frost into their own backdrop)
                    enabled && state?.recording != true -> {
                        drawFrost(path, look.dark, resolvedTint, style.fallbackAlpha)
                        drawHairline(path, look.dark)
                    }
                }
                // During the backdrop record pass, glass panels contribute
                // nothing at all — the layer must hold only what is BEHIND
                // them. Content draws in the real pass.
                if (!(enabled && state?.recording == true)) {
                    drawContent()
                }
            }
        }
}

// ---------------------------------------------------------------------------
//  internals
// ---------------------------------------------------------------------------

private fun Shape.outlinePathOf(size: Size, layoutDirection: LayoutDirection, density: Density): Path {
    return when (val outline = createOutline(size, layoutDirection, density)) {
        is Outline.Rectangle -> Path().apply { addRect(outline.rect) }
        is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }
        is Outline.Generic -> outline.path
        else -> Path()
    }
}

private fun Shape.cornerRadiusPx(size: Size, density: Density, fallback: Dp): Float {
    // CircleShape is a RoundedCornerShape(percent = 50) value, so the
    // RoundedCornerShape branch handles it with correct percent math.
    return when (this) {
        is RoundedCornerShape -> this.topStart.toPx(size, density)
        else -> fallback.value * density.density
    }
}

private fun DrawScope.drawFrost(path: Path, dark: Boolean, tint: Color, fallbackAlpha: Float) {
    // the frost must READ as glass even on the fallback tier — the iPad Notes
    // menu look: a real translucent slab, a soft depth shadow, a bright top
    // wash and a whisper of grain. A near-invisible 0.05 wash was the "liquid
    // glass is just a border" bug.
    val base = if (dark) {
        // dark frost: lift the surface, never wash it out past 0.22
        (fallbackAlpha.coerceAtLeast(0.11f) * 1.6f).coerceAtMost(0.24f)
    } else {
        (fallbackAlpha.coerceAtLeast(0.34f) * 1.3f).coerceAtMost(0.62f)
    }
    val top = if (dark) Color.White.copy(alpha = base) else Color.White.copy(alpha = base + 0.06f)
    val bottom = if (dark) Color.White.copy(alpha = base * 0.55f) else Color.White.copy(alpha = base * 0.72f)

    // soft depth shadow hugging the silhouette (outside the panel)
    val shadowColor = Color.Black.copy(alpha = if (dark) 0.35f else 0.14f)
    for ((w, a) in listOf(9f to 0.16f, 5f to 0.22f, 2.5f to 0.30f)) {
        drawPath(
            path = path,
            color = shadowColor.copy(alpha = shadowColor.alpha * a / 0.30f * (if (dark) 1f else 0.8f)),
            style = Stroke(width = w.dp.toPx())
        )
    }

    clipPath(path) {
        drawRect(brush = Brush.verticalGradient(listOf(top, bottom)))
        // top-left specular wash — the light source cue
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (dark) 0.16f else 0.42f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.12f, size.height * 0.02f),
                radius = size.width * 0.9f
            )
        )
        if (tint.alpha > 0f) drawRect(color = tint)
    }
}

private fun DrawScope.drawHairline(path: Path, dark: Boolean) {
    // the bevel: bright rim outside, dark seam inside — the glass thickness
    // cue that survives every tier
    drawPath(
        path = path,
        color = Color.White.copy(alpha = if (dark) 0.30f else 0.72f),
        style = Stroke(width = 1.1.dp.toPx())
    )
}
