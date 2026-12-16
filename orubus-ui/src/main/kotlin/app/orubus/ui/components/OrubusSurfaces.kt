package app.orubus.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.IntOffset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import app.orubus.ui.LocalOrubus
import app.orubus.ui.OrubusStyle
import app.orubus.ui.glass.GlassStyle
import app.orubus.ui.glass.liquidGlass
import app.orubus.ui.motion.OrubusMotion
import app.orubus.ui.motion.pressScale
import app.orubus.ui.onVibrant
import app.orubus.ui.tokens.OrubusBrutal
import app.orubus.ui.tokens.OrubusColor
import app.orubus.ui.tokens.OrubusShape
import app.orubus.ui.tokens.OrubusSpace
import app.orubus.ui.tokens.OrubusType
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------
//  Card
// ---------------------------------------------------------------------------

enum class OrubusCardStyle { Glass, Brutal, Material }

/**
 * The Orubus card. Glass panels refract the backdrop; brutal cards carry
 * ink, hard shadows and vibrant fills; material cards stay flat M3.
 */
@Composable
fun OrubusCard(
    modifier: Modifier = Modifier,
    style: OrubusCardStyle? = null,
    shape: Shape = RoundedCornerShape(OrubusShape.radiusCard),
    glassStyle: GlassStyle = GlassStyle.Frosted,
    accent: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val look = LocalOrubus.current
    val resolved = style ?: when (look.style) {
        OrubusStyle.LiquidGlass -> OrubusCardStyle.Glass
        OrubusStyle.Brutalist -> OrubusCardStyle.Brutal
        OrubusStyle.Material -> OrubusCardStyle.Material
    }
    val is = remember { MutableInteractionSource() }

    val press = if (onClick != null) {
        Modifier
            .pressScale(is)
            .clickable(interactionSource = is, indication = null, onClick = onClick)
    } else Modifier

    when (resolved) {
        OrubusCardStyle.Glass -> Column(
            modifier
                .then(press)
                .liquidGlass(shape, glassStyle)
                .padding(OrubusSpace.xxl),
            content = content
        )

        OrubusCardStyle.Brutal -> Column(
            modifier
                .then(press)
                .drawBehind {
                    translate(OrubusBrutal.shadowDepth.toPx(), OrubusBrutal.shadowDepth.toPx() * 0.85f) {
                        drawRoundRect(
                            color = Color.Black,
                            cornerRadius = CornerRadius(OrubusShape.radiusCard.toPx())
                        )
                    }
                }
                .background(accent ?: look.surface, shape)
                .border(OrubusBrutal.borderWidth, Color.Black, shape)
                .padding(OrubusSpace.xxl),
            content = content
        )

        OrubusCardStyle.Material -> Surface(
            modifier = modifier.then(press),
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Column(Modifier.padding(OrubusSpace.xxl), content = content)
        }
    }
}

// ---------------------------------------------------------------------------
//  Bottom sheet
// ---------------------------------------------------------------------------

/**
 * Liquid glass bottom sheet. Must live inside [app.orubus.ui.glass.OrubusGlassRoot]'s
 * `overlay` lambda so the glass can sample the app behind it.
 */
@Composable
fun OrubusGlassSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    glassStyle: GlassStyle = GlassStyle.Deep,
    content: @Composable ColumnScope.() -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(OrubusMotion.gentle()) { it } + fadeIn(OrubusMotion.gentle()),
        exit = slideOutVertically(OrubusMotion.gentle()) { it } + fadeOut(OrubusMotion.gentle()),
        modifier = modifier.fillMaxSize()
    ) {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = 0.35f))
                    .clickable(onClick = onDismiss, indication = null, interactionSource = remember { MutableInteractionSource() })
            )
            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .liquidGlass(
                        RoundedCornerShape(topStart = OrubusShape.radiusSheet, topEnd = OrubusShape.radiusSheet),
                        glassStyle
                    )
                    .padding(OrubusSpace.xxl),
                content = content
            )
        }
    }
}

// ---------------------------------------------------------------------------
//  Glass menu (iOS-style in-window popover)
// ---------------------------------------------------------------------------

/** State holder for an anchored [OrubusGlassMenu]. */
class OrubusMenuState {
    var open by mutableStateOf(false)
        private set
    internal var anchorPos by mutableStateOf(IntOffset.Zero)
    internal var anchorSize by mutableStateOf(IntSize.Zero)

    /** Anchor the menu to these coordinates (call from the trigger). */
    fun show(coordinates: LayoutCoordinates) {
        val pos = coordinates.positionInRoot()
        anchorPos = IntOffset(pos.x.roundToInt(), pos.y.roundToInt())
        anchorSize = coordinates.size
        open = true
    }

    fun dismiss() {
        open = false
    }
}

@Composable
fun rememberMenuState(): OrubusMenuState = remember { OrubusMenuState() }

/**
 * iOS-style anchored popover with real liquid glass. Render inside the
 * `overlay` lambda of [app.orubus.ui.glass.OrubusGlassRoot]; trigger with
 * [OrubusMenuState.show] from your anchor's `onGloballyPositioned` +
 * click handler.
 *
 * Appears below the anchor, right-aligned to it, popping out of the anchor
 * corner with [OrubusMotion.overshoot] springs.
 */
@Composable
fun BoxScope.OrubusGlassMenu(
    state: OrubusMenuState,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 230.dp,
    offset: DpOffset = DpOffset(0.dp, 6.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val density = LocalDensity.current
    val menuShape = RoundedCornerShape(OrubusShape.radiusRow)
    AnimatedVisibility(
        visible = state.open,
        enter = scaleIn(
            initialScale = 0.55f,
            transformOrigin = TransformOrigin(1f, 0f),
            animationSpec = OrubusMotion.overshoot()
        ) + fadeIn(OrubusMotion.quick()),
        exit = scaleOut(targetScale = 0.9f) + fadeOut(OrubusMotion.quick()),
        modifier = Modifier.fillMaxSize()
    ) {
        val x = with(density) {
            state.anchorPos.x + state.anchorSize.width - width.roundToPx() + offset.x.roundToPx()
        }
        val y = with(density) {
            state.anchorPos.y + state.anchorSize.height + offset.y.roundToPx()
        }
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .matchParentSize()
                    .clickable(
                        onClick = onDismiss,
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    )
            )
            Column(
                modifier
                    .offset { IntOffset(x, y) }
                    .width(width)
                    .liquidGlass(menuShape, GlassStyle.Frosted)
                    .padding(OrubusSpace.s),
                content = content
            )
        }
    }
}

/** One row of an [OrubusGlassMenu]. */
@Composable
fun OrubusMenuItem(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    danger: Boolean = false,
    trailing: String? = null
) {
    val look = LocalOrubus.current
    val is = remember { MutableInteractionSource() }
    val pressed by is.collectIsPressedAsState()
    val rowShape = RoundedCornerShape(OrubusShape.radiusChip)
    val bg = when {
        danger -> OrubusColor.RED.copy(alpha = if (pressed) 0.30f else 0.14f)
        pressed -> Color.White.copy(alpha = 0.14f)
        else -> Color.Transparent
    }
    Row(
        modifier
            .fillMaxWidth()
            .pressScale(is, scaleDown = 0.97f)
            .clickable(interactionSource = is, indication = null, onClick = onClick)
            .background(bg, rowShape)
            .padding(horizontal = OrubusSpace.m, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) { icon() }
            Spacer(Modifier.width(OrubusSpace.m))
        }
        Text(
            label,
            style = OrubusType.label,
            color = if (danger) OrubusColor.RED else look.ink,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            Text(trailing, style = OrubusType.caption, color = look.ink.copy(alpha = 0.55f))
        }
    }
}
