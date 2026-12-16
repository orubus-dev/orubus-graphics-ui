package app.orubus.ui.demo

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import app.orubus.ui.OrubusStyle
import app.orubus.ui.OrubusTheme
import app.orubus.ui.components.OrubusButton
import app.orubus.ui.components.OrubusButtonStyle
import app.orubus.ui.components.OrubusCard
import app.orubus.ui.components.OrubusCardStyle
import app.orubus.ui.components.OrubusChip
import app.orubus.ui.components.OrubusGlassMenu
import app.orubus.ui.components.OrubusGlassSheet
import app.orubus.ui.components.OrubusMenuItem
import app.orubus.ui.components.OrubusProgress
import app.orubus.ui.components.OrubusSwitch
import app.orubus.ui.components.OrubusTabRow
import app.orubus.ui.components.OrubusTextField
import app.orubus.ui.components.rememberMenuState
import app.orubus.ui.glass.OrubusFlow
import app.orubus.ui.glass.OrubusGlassRoot
import app.orubus.ui.glass.orubusFlow
import app.orubus.ui.motion.orubusEnter
import app.orubus.ui.tokens.OrubusColor
import app.orubus.ui.tokens.OrubusShape
import app.orubus.ui.tokens.OrubusSpace
import app.orubus.ui.tokens.OrubusType

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val initialDark = isSystemInDarkTheme()
            var dark by remember { mutableStateOf(initialDark) }
            var style by remember { mutableStateOf(OrubusStyle.LiquidGlass) }
            OrubusTheme(style = style, darkTheme = dark) {
                Showcase(
                    dark = dark,
                    style = style,
                    onToggleDark = { dark = !dark },
                    onSelectStyle = { style = it },
                    onOpenViewsDemo = { startActivity(Intent(this, ViewsDemoActivity::class.java)) }
                )
            }
        }
    }
}

@Composable
private fun Showcase(
    dark: Boolean,
    style: OrubusStyle,
    onToggleDark: () -> Unit,
    onSelectStyle: (OrubusStyle) -> Unit,
    onOpenViewsDemo: () -> Unit
) {
    val menuState = rememberMenuState()
    val menuAnchor = remember { mutableStateOf<LayoutCoordinates?>(null) }
    var sheetVisible by remember { mutableStateOf(false) }
    var sw by remember { mutableStateOf(true) }
    var tab by remember { mutableIntStateOf(0) }
    var chip by remember { mutableIntStateOf(0) }
    var field by remember { mutableStateOf("") }

    OrubusGlassRoot(
        overlay = {
            OrubusGlassMenu(state = menuState, onDismiss = { menuState.dismiss() }) {
                OrubusMenuItem("Duplicate", onClick = { menuState.dismiss() })
                OrubusMenuItem("Rename", onClick = { menuState.dismiss() })
                OrubusMenuItem("Archive", onClick = { menuState.dismiss() })
                OrubusMenuItem("Delete", onClick = { menuState.dismiss() }, danger = true)
            }
            OrubusGlassSheet(visible = sheetVisible, onDismiss = { sheetVisible = false }) {
                Text("Glass sheet", style = OrubusType.title)
                Spacer(Modifier.height(OrubusSpace.s))
                Text(
                    "Everything here refracts the flowing background behind it — real blur, real refraction, one spring away.",
                    style = OrubusType.body
                )
                Spacer(Modifier.height(OrubusSpace.xl))
                OrubusButton("Nice", onClick = { sheetVisible = false })
            }
        }
    ) {
        // the living canvas everything refracts
        Box(
            Modifier
                .fillMaxSize()
                .orubusFlow(if (dark) OrubusFlow.Ink else OrubusFlow.VioletDawn, speed = 0.85f)
        )

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = OrubusSpace.xl)
                .padding(bottom = OrubusSpace.xxxl)
        ) {
            Spacer(Modifier.height(OrubusSpace.xxl))

            // ---- hero ---------------------------------------------------
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(OrubusColor.VIOLET)
                ) {
                    Box(
                        Modifier
                            .size(20.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(OrubusColor.TEAL)
                    )
                }
                Spacer(Modifier.width(OrubusSpace.m))
                Column(Modifier.weight(1f)) {
                    Text("Orubus UI", style = OrubusType.display)
                    Text(
                        "Material 3 × Neo-Brutalism × Liquid Glass",
                        style = OrubusType.caption,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                }
                Box(
                    Modifier
                        .size(40.dp)
                        .onGloballyPositioned { menuAnchor.value = it }
                        .clip(RoundedCornerShape(OrubusShape.radiusRow))
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { menuAnchor.value?.let(menuState::show) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("⋯", style = OrubusType.title, color = Color.White)
                }
            }

            Spacer(Modifier.height(OrubusSpace.l))
            Row(horizontalArrangement = Arrangement.spacedBy(OrubusSpace.s)) {
                OrubusChip("Material", style == OrubusStyle.Material, { onSelectStyle(OrubusStyle.Material) })
                OrubusChip("Liquid Glass", style == OrubusStyle.LiquidGlass, { onSelectStyle(OrubusStyle.LiquidGlass) })
                OrubusChip("Brutalist", style == OrubusStyle.Brutalist, { onSelectStyle(OrubusStyle.Brutalist) })
            }
            Spacer(Modifier.height(OrubusSpace.s))
            Row(horizontalArrangement = Arrangement.spacedBy(OrubusSpace.s)) {
                OrubusChip(if (dark) "Go light" else "Go dark", true, onToggleDark, accent = OrubusColor.YOLK)
                OrubusChip("Views layer", false, onOpenViewsDemo, accent = OrubusColor.TEAL)
            }

            // ---- buttons ------------------------------------------------
            SectionTitle("Buttons")
            Column(Modifier.orubusEnter(0), verticalArrangement = Arrangement.spacedBy(OrubusSpace.m)) {
                OrubusButton("Liquid glass — get linking code", onClick = {}, modifier = Modifier.fillMaxWidth())
                OrubusButton("Busy state", onClick = {}, busy = true, modifier = Modifier.fillMaxWidth())
                OrubusButton("Brutalist press me", onClick = {}, style = OrubusButtonStyle.Brutal, accent = OrubusColor.RED, modifier = Modifier.fillMaxWidth())
                OrubusButton("Material", onClick = {}, style = OrubusButtonStyle.Material, modifier = Modifier.fillMaxWidth())
            }

            // ---- cards --------------------------------------------------
            SectionTitle("Cards")
            OrubusCard(Modifier.fillMaxWidth().orubusEnter(1)) {
                Text("Glass card", style = OrubusType.title)
                Spacer(Modifier.height(OrubusSpace.s))
                Text(
                    "Refraction at the rim, specular sweep across the top, and the wobble of a living surface — the backdrop is really blurred, really displaced.",
                    style = OrubusType.body
                )
            }
            Spacer(Modifier.height(OrubusSpace.m))
            OrubusCard(
                Modifier.fillMaxWidth().orubusEnter(2),
                style = OrubusCardStyle.Brutal,
                accent = OrubusColor.YOLK
            ) {
                Text("Brutal card", style = OrubusType.title, color = OrubusColor.Ink)
                Spacer(Modifier.height(OrubusSpace.s))
                Text(
                    "Two points of ink, five points of shadow, zero apologies. The shadow collapses when you press.",
                    style = OrubusType.body,
                    color = OrubusColor.Ink.copy(alpha = 0.8f)
                )
            }

            // ---- controls ----------------------------------------------
            SectionTitle("Controls")
            OrubusCard(Modifier.fillMaxWidth().orubusEnter(3)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Spring switch", style = OrubusType.label, modifier = Modifier.weight(1f))
                    OrubusSwitch(checked = sw, onCheckedChange = { sw = it })
                }
                Spacer(Modifier.height(OrubusSpace.l))
                OrubusTabRow(listOf("Chats", "Updates", "Calls"), tab, { tab = it })
                Spacer(Modifier.height(OrubusSpace.l))
                OrubusProgress(0.62f, brutal = true, accent = OrubusColor.TEAL)
                Spacer(Modifier.height(OrubusSpace.m))
                OrubusProgress(0.62f, brutal = false, accent = OrubusColor.VIOLET)
                Spacer(Modifier.height(OrubusSpace.l))
                OrubusTextField(field, { field = it }, modifier = Modifier.fillMaxWidth(), label = "Field", placeholder = "Type something…")
                Spacer(Modifier.height(OrubusSpace.l))
                Row(horizontalArrangement = Arrangement.spacedBy(OrubusSpace.s)) {
                    OrubusChip("React", chip == 0, { chip = 0 })
                    OrubusChip("Tailwind", chip == 1, { chip = 1 }, accent = OrubusColor.PINK)
                    OrubusChip("25+ more", chip == 2, { chip = 2 }, accent = OrubusColor.LIME)
                }
            }

            // ---- motion -------------------------------------------------
            SectionTitle("Motion")
            Row(
                Modifier.orubusEnter(2),
                horizontalArrangement = Arrangement.spacedBy(OrubusSpace.m)
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(84.dp)
                        .clip(RoundedCornerShape(OrubusShape.radiusCard))
                        .background(OrubusColor.PINK.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) { Text("bouncy", style = OrubusType.label, color = OrubusColor.Ink) }
                Box(
                    Modifier
                        .weight(1f)
                        .height(84.dp)
                        .clip(RoundedCornerShape(OrubusShape.radiusCard))
                        .background(OrubusColor.SKY.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) { Text("snappy", style = OrubusType.label, color = OrubusColor.Ink) }
                Box(
                    Modifier
                        .weight(1f)
                        .height(84.dp)
                        .clip(RoundedCornerShape(OrubusShape.radiusCard))
                        .background(OrubusColor.TANG.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) { Text("overshoot", style = OrubusType.label, color = OrubusColor.Ink) }
            }
            Spacer(Modifier.height(OrubusSpace.l))
            OrubusButton("Open glass sheet", onClick = { sheetVisible = true }, modifier = Modifier.fillMaxWidth())

            // ---- footer -------------------------------------------------
            Spacer(Modifier.height(OrubusSpace.xxxl))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(OrubusColor.TEAL)
                )
                Spacer(Modifier.width(OrubusSpace.s))
                Text("made by orubus", style = OrubusType.caption, color = Color.White.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = OrubusType.heading,
        color = Color.White,
        modifier = Modifier
            .padding(top = OrubusSpace.xxl, bottom = OrubusSpace.m)
    )
}
