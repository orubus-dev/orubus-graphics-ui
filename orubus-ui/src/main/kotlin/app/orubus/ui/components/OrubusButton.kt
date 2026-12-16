package app.orubus.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.orubus.ui.LocalOrubus
import app.orubus.ui.OrubusStyle
import app.orubus.ui.glass.GlassStyle
import app.orubus.ui.glass.liquidGlass
import app.orubus.ui.motion.OrubusMotion
import app.orubus.ui.motion.pressScale
import app.orubus.ui.tokens.OrubusBrutal
import app.orubus.ui.tokens.OrubusShape
import app.orubus.ui.tokens.OrubusSpace
import app.orubus.ui.tokens.OrubusType
import app.orubus.ui.onVibrant

/** Which face a component wears. `null` follows the theme style. */
enum class OrubusButtonStyle { Glass, Brutal, Material }

/**
 * ═══════════════════════════════════════════════════════════════════════════
 *  OrubusButton — one button, three faces.
 *
 *  Glass    — liquid glass pill with edge glow and spring squash.
 *  Brutal   — ink border, hard offset shadow that collapses on press.
 *  Material — stock M3 button wearing Orubus colors.
 *
 *  `busy` swaps the label for a spinner and locks the click — the standard
 *  "working…" state (instant, no layout shift).
 * ═══════════════════════════════════════════════════════════════════════════
 */
@Composable
fun OrubusButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: OrubusButtonStyle? = null,
    enabled: Boolean = true,
    busy: Boolean = false,
    accent: Color? = null,
    glassStyle: GlassStyle = GlassStyle.Crisp,
    shape: Shape = RoundedCornerShape(OrubusShape.radiusPill),
    contentPadding: PaddingValues = PaddingValues(horizontal = 22.dp, vertical = 15.dp)
) {
    val look = LocalOrubus.current
    val resolved = style ?: when (look.style) {
        OrubusStyle.LiquidGlass -> OrubusButtonStyle.Glass
        OrubusStyle.Brutalist -> OrubusButtonStyle.Brutal
        OrubusStyle.Material -> OrubusButtonStyle.Material
    }
    val accentColor = accent ?: look.accent

    when (resolved) {
        OrubusButtonStyle.Material -> {
            Button(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled && !busy,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                shape = shape,
                contentPadding = contentPadding
            ) {
                OrubusButtonInner(label, busy, MaterialTheme.colorScheme.onPrimary)
            }
        }

        OrubusButtonStyle.Glass -> {
            val ics = remember { MutableInteractionSource() }
            Box(
                modifier
                    .pressScale(ics)
                    .liquidGlass(shape, glassStyle, enabled = enabled || busy)
                    .clickable(
                        interactionSource = ics,
                        indication = null,
                        enabled = enabled && !busy,
                        onClick = onClick
                    )
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = if (enabled) 0.30f else 0.10f),
                                Color.Transparent
                            ),
                            center = Offset(0f, 0f),
                            radius = 700f
                        ),
                        shape = shape
                    )
                    .padding(contentPadding),
                contentAlignment = Alignment.Center
            ) {
                OrubusButtonInner(label, busy, look.ink)
            }
        }

        OrubusButtonStyle.Brutal -> {
            val ics = remember { MutableInteractionSource() }
            val pressed by ics.collectIsPressedAsState()
            val depth by animateDpAsState(
                targetValue = if (pressed) 0.dp else OrubusBrutal.shadowDepth,
                animationSpec = OrubusMotion.press(),
                label = "orubus-brutal-depth"
            )
            val brutalShape = RoundedCornerShape(OrubusShape.radiusBrutal)
            Box(
                modifier
                    .pressScale(ics, scaleDown = 0.97f)
                    .graphicsLayer {
                        translationY = (OrubusBrutal.shadowDepth.value - depth.value) * 0.6f * density
                    }
                    .clickable(
                        interactionSource = ics,
                        indication = null,
                        enabled = enabled && !busy,
                        onClick = onClick
                    )
                    .drawBehind {
                        translate(depth.toPx(), depth.toPx() * 0.9f) {
                            drawRoundRect(
                                color = Color.Black,
                                cornerRadius = CornerRadius(OrubusShape.radiusBrutal.toPx())
                            )
                        }
                    }
                    .background(accentColor, brutalShape)
                    .border(OrubusBrutal.borderWidth, Color.Black, brutalShape)
                    .padding(contentPadding),
                contentAlignment = Alignment.Center
            ) {
                OrubusButtonInner(label, busy, accentColor.onVibrant())
            }
        }
    }
}

@Composable
private fun OrubusButtonInner(label: String, busy: Boolean, color: Color) {
    if (busy) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.4.dp,
            color = color
        )
    } else {
        Text(
            label,
            style = OrubusType.label,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Floating glass action button — a circular [GlassStyle.Crisp] well with
 * spring squash on press.
 */
@Composable
fun OrubusFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = 56.dp,
    accent: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val look = LocalOrubus.current
    val ics = remember { MutableInteractionSource() }
    Box(
        modifier
            .size(size)
            .pressScale(ics)
            .liquidGlass(CircleShape, GlassStyle.Crisp, enabled = enabled)
            .background(
                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                    colors = listOf(
                        (accent ?: look.accent).copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(0f, 0f),
                    radius = size.value * 3f
                ),
                shape = CircleShape
            )
            .clickable(
                interactionSource = ics,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}
