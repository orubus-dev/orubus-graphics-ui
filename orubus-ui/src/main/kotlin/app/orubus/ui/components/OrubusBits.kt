package app.orubus.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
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
import app.orubus.ui.tokens.OrubusShape
import app.orubus.ui.tokens.OrubusSpace
import app.orubus.ui.tokens.OrubusType
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------
//  Chip
// ---------------------------------------------------------------------------

/** Vibrant pill chip. Selected = filled with the accent, spring squash. */
@Composable
fun OrubusChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color? = null
) {
    val look = LocalOrubus.current
    val fill = if (selected) (accent ?: look.accent) else Color.Transparent
    val chipShape = RoundedCornerShape(OrubusShape.radiusPill)
    val ics = remember { MutableInteractionSource() }
    Box(
        modifier
            .pressScale(ics, scaleDown = 0.94f)
            .clickable(interactionSource = ics, indication = null, onClick = onClick)
            .background(fill, chipShape)
            .border(
                width = if (selected) OrubusBrutal.borderWidth else 1.5.dp,
                color = if (selected) Color.Black else look.ink.copy(alpha = 0.45f),
                shape = chipShape
            )
            .padding(horizontal = OrubusSpace.l, vertical = 9.dp)
    ) {
        Text(
            label,
            style = OrubusType.caption,
            color = if (selected) fill.onVibrant() else look.ink.copy(alpha = 0.85f)
        )
    }
}

// ---------------------------------------------------------------------------
//  Switch
// ---------------------------------------------------------------------------

/**
 * Orubus switch — spring-driven thumb, liquid glass track, ink border for
 * the brutalist character.
 */
@Composable
fun OrubusSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color? = null
) {
    val look = LocalOrubus.current
    val accentColor = accent ?: look.accent
    val trackShape = RoundedCornerShape(OrubusShape.radiusPill)
    val thumbX by animateDpAsState(
        targetValue = if (checked) 24.dp else 2.dp,
        animationSpec = OrubusMotion.snappy(),
        label = "orubus-switch-thumb"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) accentColor else look.ink.copy(alpha = 0.30f),
        animationSpec = OrubusMotion.snappy(),
        label = "orubus-switch-color"
    )
    val ics = remember { MutableInteractionSource() }
    Box(
        modifier
            .width(52.dp)
            .height(30.dp)
            .pressScale(ics, scaleDown = 0.93f)
            .clickable(interactionSource = ics, indication = null) { onCheckedChange(!checked) }
            .liquidGlass(trackShape, GlassStyle.Crisp)
            .border(
                width = if (look.style == OrubusStyle.Brutalist) OrubusBrutal.borderWidth else 1.5.dp,
                color = if (look.dark) look.ink.copy(alpha = 0.35f) else look.ink.copy(alpha = 0.8f),
                shape = trackShape
            )
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .offset(x = thumbX)
                .size(24.dp)
                .background(thumbColor, CircleShape)
                .border(1.5.dp, Color.Black.copy(alpha = 0.55f), CircleShape)
        )
    }
}

// ---------------------------------------------------------------------------
//  Tab row
// ---------------------------------------------------------------------------

/**
 * Sliding-pill tab row. The indicator glides between tabs on
 * [OrubusMotion.bouncy] — the signature navigation feel.
 */
@Composable
fun OrubusTabRow(
    tabs: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color? = null
) {
    val look = LocalOrubus.current
    val density = LocalDensity.current
    val rowShape = RoundedCornerShape(OrubusShape.radiusRow)
    var rowWidthPx by remember { mutableStateOf(0) }
    val pillWidthPx = if (tabs.isEmpty()) 0f else rowWidthPx.toFloat() / tabs.size
    val pillXPx by animateFloatAsState(
        targetValue = pillWidthPx * selected,
        animationSpec = OrubusMotion.bouncy(),
        label = "orubus-tab-x"
    )
    val accentColor = accent ?: look.accent
    val pillShape = RoundedCornerShape(OrubusShape.radiusChip)

    Box(
        modifier
            .fillMaxWidth()
            .onSizeChanged { rowWidthPx = it.width }
            .clip(rowShape)
            .background(look.ink.copy(alpha = 0.08f), rowShape)
            .border(1.dp, look.ink.copy(alpha = 0.25f), rowShape)
            .height(44.dp)
    ) {
        if (rowWidthPx > 0 && tabs.isNotEmpty()) {
            val pillW = with(density) { (pillWidthPx - 8.dp.toPx()).coerceAtLeast(0f).toDp() }
            Box(
                Modifier
                    .offset { IntOffset(pillXPx.roundToInt() + 4.dp.toPx().roundToInt(), 4.dp.toPx().roundToInt()) }
                    .width(pillW)
                    .height(36.dp)
                    .background(
                        accentColor.copy(alpha = if (look.dark) 0.32f else 0.85f),
                        pillShape
                    )
                    .border(1.dp, look.ink.copy(alpha = 0.4f), pillShape)
            )
        }
        Row(Modifier.fillMaxSize()) {
            tabs.forEachIndexed { i, tab ->
                val tabIs = remember { MutableInteractionSource() }
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable(interactionSource = tabIs, indication = null) { onSelect(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        tab,
                        style = OrubusType.label,
                        color = if (i == selected) look.ink else look.ink.copy(alpha = 0.55f),
                        fontWeight = if (i == selected) FontWeight.Bold else FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
//  Progress
// ---------------------------------------------------------------------------

/**
 * Orubus progress. Segmented brutal bar by default; pass [brutal] = false
 * for the liquid glass bar.
 */
@Composable
fun OrubusProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    accent: Color? = null,
    brutal: Boolean = true,
    segments: Int = 12
) {
    val look = LocalOrubus.current
    val accentColor = accent ?: look.accent
    val clamped = progress.coerceIn(0f, 1f)

    if (brutal) {
        Row(
            modifier
                .fillMaxWidth()
                .height(18.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(3.dp)
        ) {
            val filled = (clamped * segments).roundToInt()
            repeat(segments) { i ->
                val on = i < filled
                val segShape = RoundedCornerShape(4.dp)
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (on) accentColor else Color.Transparent, segShape)
                        .border(1.5.dp, Color.Black, segShape)
                )
            }
        }
    } else {
        val trackShape = RoundedCornerShape(OrubusShape.radiusPill)
        var trackWidth by remember { mutableStateOf(0) }
        val density = LocalDensity.current
        val fillPx by animateDpAsState(
            targetValue = with(density) {
                (trackWidth * clamped).roundToInt().toDp()
            },
            animationSpec = OrubusMotion.gentle(),
            label = "orubus-progress-fill"
        )
        Box(
            modifier
                .fillMaxWidth()
                .height(10.dp)
                .onSizeChanged { trackWidth = it.width }
                .clip(trackShape)
                .liquidGlass(trackShape, GlassStyle.Crisp)
        ) {
            Box(
                Modifier
                    .width(fillPx)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            listOf(accentColor, accentColor.copy(alpha = 0.75f))
                        ),
                        trackShape
                    )
            )
        }
    }
}

// ---------------------------------------------------------------------------
//  Shimmer (flowing placeholder)
// ---------------------------------------------------------------------------

/** Flowing placeholder for loading states — a light band sweeping across. */
@Composable
fun OrubusShimmer(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(OrubusShape.radiusRow)
) {
    val look = LocalOrubus.current
    val transition = rememberInfiniteTransition(label = "orubus-shimmer")
    val shift by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(1400, easing = androidx.compose.animation.core.LinearEasing)),
        label = "orubus-shimmer-x"
    )
    Box(
        modifier
            .clip(shape)
            .background(look.ink.copy(alpha = 0.10f), shape)
            .drawWithCache {
                onDrawWithContent {
                    drawContent()
                    val w = size.width
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = if (look.dark) 0.10f else 0.45f),
                                Color.Transparent
                            ),
                            start = Offset(w * shift, size.height * -0.3f),
                            end = Offset(w * (shift + 0.7f), size.height * 1.3f)
                        )
                    )
                }
            }
    )
}

// ---------------------------------------------------------------------------
//  Text field
// ---------------------------------------------------------------------------

/** M3 outlined field wearing Orubus shapes and colors. */
@Composable
fun OrubusTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true
) {
    val look = LocalOrubus.current
    val fieldShape = RoundedCornerShape(OrubusShape.radiusRow)
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        label = if (label != null) {
            { Text(label, style = OrubusType.caption) }
        } else null,
        placeholder = if (placeholder != null) {
            { Text(placeholder, style = OrubusType.body, color = look.ink.copy(alpha = 0.45f)) }
        } else null,
        singleLine = singleLine,
        shape = fieldShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = look.accent,
            unfocusedBorderColor = look.ink.copy(alpha = 0.4f),
            focusedTextColor = look.ink,
            unfocusedTextColor = look.ink,
            cursorColor = look.accent
        ),
        textStyle = OrubusType.body
    )
}
