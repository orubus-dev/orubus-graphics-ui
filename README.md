<p align="center"><b>Orubus UI</b></p>
<h1 align="center">Orubus UI — the graphics library</h1>
<p align="center">
  <i>Material 3 semantics · Neo-Brutalist ink · Liquid Glass shaders</i><br/>
  Real blur. Real refraction. Real spring physics. One design language, every Orubus app.
</p>

---

Orubus UI is the house design language and the graphics library that renders it.

It is **one library with two faces**:

| Module | Made for | Real glass engine | Physics |
|---|---|---|---|
| `orubus-ui` | Jetpack Compose apps (exwa and everything new) | GraphicsLayer backdrop → RenderEffect blur → **AGSL liquid glass shader** | Compose springs |
| `orubus-ui-views` | View-toolkit apps (Orubus AI and anything classic) | Window decor capture → BitmapShader → **AGSL liquid glass shader** | `dynamicanimation` springs |
| `orubus-shaders` | both | the AGSL programs themselves (single source of truth) | — |

Every surface — glass panel, brutal button, tab pill, sheet, menu — is built
from the same tokens, the same springs and the same shader. That is the
language: **Liquid surfaces. Bold ink. Material honesty.**

## The liquid glass shader

`AGSL_LIQUID_GLASS` renders what a physical glass pane would do to the world
behind it, on Android 13 (AGSL) hardware:

- **Backdrop blur** — chained `RenderEffect` blur (Compose) or scaled decor
  capture (Views);
- **Edge refraction** — the backdrop is pulled outward at the rim like a thick
  bevel, with subtle **chromatic aberration** on the fringe;
- **Specular rim** — directional top-left light wrapping the true SDF of the
  panel, plus a bottom inner-shadow seam (the "thickness" cue);
- **Flowing wobble** — a slow animated ripple, strongest at the edges: the
  surface is alive;
- **Travelling sheen** — a diagonal light band sweeping every panel in
  lockstep;
- **Grain** — a whisper of dither that kills gradient banding.

`AGSL_FLOW` is the **material flow** surface: domain-warped fbm noise gliding
through three brand colors — backgrounds, heroes, busy states.

Graceful tiers — nothing crashes, everything still looks intentional:

| API | Compose module | Views module |
|---|---|---|
| 33+ (Android 13) | full AGSL pipeline | full AGSL pipeline |
| 31–32 | real backdrop blur + drawn frost | capture blur + drawn frost |
| 26–30 | drawn frost (scrim + sheen + hairline bevel) | drawn frost |
| 24–25 | — | drawn frost |

## Quickstart (JitPack)

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

```kotlin
// build.gradle.kts
dependencies {
    // Compose apps
    implementation("com.github.orubus-dev.orubus-graphics-ui:orubus-ui:v0.1.0")

    // View apps
    implementation("com.github.orubus-dev.orubus-graphics-ui:orubus-ui-views:v0.1.0")
}
```

## Usage — Compose

```kotlin
OrubusTheme(style = OrubusStyle.LiquidGlass, darkTheme = isSystemInDarkTheme()) {
    OrubusGlassRoot(
        overlay = {
            // in-window overlays keep real glass
            OrubusGlassMenu(menuState, onDismiss = { menuState.dismiss() }) {
                OrubusMenuItem("Duplicate", onClick = {})
                OrubusMenuItem("Delete", onClick = {}, danger = true)
            }
            OrubusGlassSheet(sheetVisible, onDismiss = { sheetVisible = false }) {
                Text("Bottom sheet", style = OrubusType.title)
            }
        }
    ) {
        // the living canvas glass refracts
        Box(Modifier.fillMaxSize().orubusFlow(OrubusFlow.VioletDawn))

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            OrubusButton("Get linking code", onClick = { /* */ }, busy = false)
            OrubusCard(Modifier.fillMaxWidth()) {
                Text("Glass card", style = OrubusType.title)
            }
            OrubusButton("Brutal", style = OrubusButtonStyle.Brutal, accent = OrubusColor.RED)
            OrubusTabRow(listOf("Chats", "Updates", "Calls"), tab, { tab = it })
        }
    }
}
```

Panels are one modifier:

```kotlin
Box(
    Modifier
        .liquidGlass(RoundedCornerShape(24.dp), GlassStyle.Deep)
        .padding(24.dp)
) { /* anything */ }
```

`GlassStyle` presets: `Crisp` (chips, small wells) · `Frosted` (cards, panels)
· `Deep` (sheets, heroes). Tunables: `blur`, `edgeWidth`, `distort`, `flow`,
`spec`, `sat`, `tint`.

## Usage — Views

```xml
<app.orubus.ui.views.FlowView
    android:layout_width="match_parent" android:layout_height="match_parent"
    app:orubusColorA="#7B5CFF" app:orubusColorB="#22C4AE" app:orubusColorC="#FFD23F" />

<app.orubus.ui.views.GlassFrameLayout
    android:layout_width="match_parent" android:layout_height="wrap_content"
    app:orubusBlurRadius="22dp" app:orubusCornerRadius="24dp">
    <!-- your panel content -->
</app.orubus.ui.views.GlassFrameLayout>
```

```kotlin
BrutalButton(context).apply { fill = Brutal.RED; text = "press me" }
myView.orubusPress(scaleDown = 0.96f)   // spring squash, non-consuming
```

## Components

`OrubusButton` (Glass / Brutal / Material + `busy` spinner state) ·
`OrubusFab` · `OrubusCard` · `OrubusGlassSheet` · `OrubusGlassMenu` +
`OrubusMenuItem` · `OrubusChip` · `OrubusSwitch` · `OrubusTabRow` ·
`OrubusTextField` · `OrubusProgress` (segmented brutal / liquid glass) ·
`OrubusShimmer` · Views: `GlassFrameLayout` · `FlowView` · `BrutalButton` ·
`BrutalCardView`.

## Motion

Nothing moves on a straight line. The vocabulary —
`OrubusMotion.bouncy() / snappy() / gentle() / overshoot() / press()` —
plus `Modifier.pressScale(interactionSource)` (spring squash) and
`Modifier.orubusEnter(index)` (staggered spring entrance). View apps get the
identical springs through `OrubusViewsMotion`.

## House rules

1. Glass is **air, not paint** — chrome, overlays and heroes. Never glass-on-glass-on-glass; a screen breathes, it does not suffocate.
2. Brutalism is **emphasis** — the action you must not miss. Ink borders, hard shadows, vibrant fills; never more than a few per screen.
3. Material 3 is the **skeleton** — states, a11y, color roles. Orubus tokens sit on top, never instead.
4. **Springs, always** — if it moves, it has momentum. No linear eases on interaction.
5. One hard-shadow depth (`5dp`), one ink (`#141414`), one paper (`#FBF5EA`).

Full spec: [docs/DESIGN_LANGUAGE.md](docs/DESIGN_LANGUAGE.md)

## Building

```
gradle :orubus-ui:assembleRelease :orubus-ui-views:assembleRelease :demo:assembleDebug
```

The `demo` module is the living styleguide — every component, all three
styles, both faces (Compose + Views), dark and light.

---

<p align="center">made by <b>orubus</b></p>
