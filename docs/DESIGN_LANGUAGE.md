# Orubus UI — Design Language

> The constitution of the Orubus look. Every screen in every Orubus app is
> judged against this document.

## 1. What Orubus UI is

Orubus UI blends three traditions into one coherent language:

| Pillar | Borrowed from | What it contributes |
|---|---|---|
| **Material honesty** | Material Design 3 | color roles, touch states, accessibility, component semantics, type rhythm |
| **Bold ink** | Neo-Brutalism | heavy borders, hard offset shadows, vibrant fills, loud type, visible structure |
| **Liquid air** | Glassmorphism | real backdrop blur, edge refraction, specular rims, flowing light |

None of the three wins. The blend is the brand: a Material 3 skeleton
wearing a Neo-Brutalist body and breathing Liquid Glass air.

## 2. The three styles

An app picks its default style at the root and may switch at runtime
(settings → appearance):

- **Material** — pure M3 surfaces. Orubus tokens color and type it.
- **LiquidGlass** — the signature. Glass chrome over flowing surfaces.
- **Brutalist** — ink and vibrancy for utility-first, loud experiences.

Components accept an explicit style to override the theme (`style =
OrubusButtonStyle.Brutal`); otherwise they follow the theme style.

## 3. Tokens

### Color

| Token | Value | Role |
|---|---|---|
| `Paper` | `#FBF5EA` | light canvas — warm cream |
| `PaperAlt` | `#F2E9DA` | wells, inputs |
| `Ink` | `#141414` | borders, headings, hard shadows |
| `InkSoft` | `#3A3A3A` | secondary text on light |
| `Night` | `#0E0E12` | dark canvas |
| `NightPaper` | `#1B1B22` | dark surfaces |

Vibrant set (fills, accents, indicators): `RED #FF4D4D`, `YOLK #FFD23F`,
`VIOLET #7B5CFF` (default accent), `TEAL #22C4AE`, `PINK #FF7AC6`,
`SKY #4B9EFF`, `LIME #3ED47E`, `TANG #FF9F1C`.

Text on any vibrant fill resolves by luminance (`onVibrant`) — ink on light
fills, white on dark ones. No exceptions.

### Shape

Glass breathes in large radii; brutalism keeps a tight corner.

`sheet 28` · `panel 24` · `card 20` · `row 16` · `chip 14` · `brutal 10` ·
`pill 100`

### Type

Brutalist weight, Material rhythm. Platform font only — no custom families
until the language earns one.

`display 34/Black` · `title 22/Bold` · `heading 17/Bold` ·
`body 15/Medium` · `label 14/SemiBold` · `caption 12/SemiBold`

### Brutalist constants

Border `2dp` (heavy `3dp`) · hard-shadow depth `5dp` (soft `3dp`) ·
hard shadows are **black, unblurred, offset down-right** — one depth per
screen.

### Glass constants

Blur `22dp` default (Crisp `14`, Deep `34`) · bevel width `16dp` ·
refraction depth `7dp` · flow `1.6dp` · specular `1.0` · saturation
`1.12` · house frost: white `7%` (dark) / `42%` (light).

## 4. Motion

Motion is **spring physics, always**. Easing curves exist only for fades.

| Preset | damping | stiffness | Used for |
|---|---|---|---|
| `bouncy` | 0.52 | 380 | buttons, cards, tab pills — a lively settle |
| `snappy` | 0.86 | 500 | switches, chips, toggles — lands hard |
| `gentle` | 0.95 | 260 | sheets, scrims, progress — unhurried |
| `overshoot` | 0.38 | 420 | menus, hero entrances — visible character, sparingly |
| `press` | 0.90 | 900 | press squash — fast attack |

Press interaction: scale `0.94–0.97` down, hard shadows collapse to `0`,
glass gets an accent wash. Release: spring back — never a fade.

Entrances: staggered `40ms/item`, rise `26dp`, scale `0.94 → 1`, fade —
on `bouncy`.

The glass clock is shared: every panel's wobble and sheen sweep in
lockstep, one frame loop per window.

## 5. The glass doctrine

1. **Glass is air, not paint.** Glass marks *depth*: overlays, chrome,
   heroes. A flat list of rows is not glass.
2. **Never suffocate a screen.** At most one full-height glass surface per
   view (sheet or hero panel), plus small chrome (buttons, chips, menus).
3. **Content first.** Text on glass keeps contrast: the shader lifts
   saturation and the frost sits behind, never over, glyphs.
4. **Flow, don't flicker.** The wobble is slow (sub-2px) and shared. Sheen
   sweeps every ~18s. Anything faster is a demo, not a product.
5. **Degrade with dignity.** Below Android 13 the drawn frost keeps the
   silhouette and highlight language — the app never looks broken, just
   calmer.

## 6. The brutal doctrine

1. Brutalism is **emphasis**. The one action you must not miss gets ink.
2. **One shadow depth per screen.** Stacked depths read as noise.
3. Vibrant fills are **structural**, not decorative: each color maps to a
   meaning (destructive = RED, success = LIME, brand = VIOLET) and keeps it.
4. Borders and shadows are the same ink. No drop-shadow + border + outline
   sandwiches.
5. Loud type is allowed exactly one voice per view — the display line.

## 7. Composition rules

- Spacing on the 4dp grid: `4 8 12 16 20 24 32`.
- Screens are `Paper`/`Night` canvas → **flow** or **flat**; sections are
  cards; chrome floats on glass.
- Overlays (menus, sheets, popovers) render **inside the window** (`overlay`
  lambda of `OrubusGlassRoot`) so glass can sample them. Popups in separate
  windows are forbidden — their glass would be blind.
- Dark and light are equally first-class; the frost, the vibrancy set and
  the ink resolve per theme, never hardcoded.
- Brand: the Orubus mark sits at the top of the system surface; footer
  `made by orubus` on shipped surfaces. That is the whole signature — no
  banners, no badges.

## 8. Version support

| API tier | Compose | Views |
|---|---|---|
| 33+ | AGSL liquid glass | AGSL liquid glass |
| 31–32 | blur + frost | capture blur + frost |
| 26–30 | drawn frost | drawn frost |
| 24–25 | — | drawn frost |

minSdk of the Compose module is 26 (exwa's floor), Views is 24 (Orubus AI's
floor).
