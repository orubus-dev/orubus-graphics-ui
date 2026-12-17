package app.orubus.shaders

/**
 * ═══════════════════════════════════════════════════════════════════════════
 *  Orubus UI — AGSL shader sources (Android Graphics Shading Language).
 *
 *  These are the raw shader programs shared by both frontends:
 *    • `orubus-ui`       (Jetpack Compose — GraphicsLayer + RenderEffect)
 *    • `orubus-ui-views` (View system — decor-capture + RuntimeShader)
 *
 *  All shaders are SkSL-compatible AGSL, requiring API 33 (Android 13) at
 *  runtime. The frontends gate on Build.VERSION.SDK_INT and degrade to
 *  hand-drawn approximation below 33, and to a plain scrim below 31.
 *
 *  Uniform naming is part of the library contract — keep in sync with
 *  [LiquidGlassUniforms] / [FlowUniforms].
 * ═══════════════════════════════════════════════════════════════════════════
 */
object OrubusShaders {

    /** Minimum API level that can execute these AGSL programs (Android 13). */
    const val AGSL_MIN_API: Int = 33

    /** Minimum API level with RenderEffect blur (Android 12). */
    const val RENDER_EFFECT_MIN_API: Int = 31
}

/** Uniform names for [OrubusShaders.LIQUID_GLASS]. */
object LiquidGlassUniforms {
    const val BACKDROP = "uBackdrop"
    const val LAYER_SIZE = "uLayerSize"
    const val FRAG_OFFSET = "uFragOffset"
    const val PANEL_POS = "uPanelPos"
    const val PANEL_SIZE = "uPanelSize"
    const val CORNER_RADIUS = "uCornerRadius"
    /** height of the refracting band measured inward from the rim (px). */
    const val EDGE_WIDTH = "uEdgeWidth"
    /** refraction amount — how far the lens pulls the backdrop at the rim (px). */
    const val DISTORT = "uDistort"
    /** chromatic dispersion strength along the refraction gradient (0..1). */
    const val DISPERSION = "uDispersion"
    /** lens depth — curves the refraction toward the panel center (0..1). */
    const val DEPTH = "uDepth"
    const val FLOW = "uFlow"
    const val SPEC = "uSpec"
    const val SAT = "uSat"
    const val TINT = "uTint"
    const val TIME = "uTime"
}

/** Uniform names for [OrubusShaders.FLOW]. */
object FlowUniforms {
    const val RESOLUTION = "uResolution"
    const val TIME = "uTime"
    const val COLOR_A = "uColorA"
    const val COLOR_B = "uColorB"
    const val COLOR_C = "uColorC"
}

/**
 * ═══════════════════════════════════════════════════════════════════════════
 *  LIQUID GLASS — the signature Orubus glass material.
 *
 *  Takes the (already blurred) backdrop of the window and renders a glass
 *  panel over it with:
 *    • edge refraction  — content is pulled inward near the rim like a thick
 *      glass bevel, with mild chromatic aberration on the fringe;
 *    • specular rim     — a directional top-left highlight that wraps the
 *      rounded-rect silhouette (computed from the true SDF of the panel);
 *    • inner shadow     — a soft dark seam along the bottom edge, the
 *      "thickness" cue;
 *    • flowing wobble   — a slow animated ripple that keeps the surface alive
 *      (the "liquid" in liquid glass), strongest near the edges;
 *    • travelling sheen — a diagonal light band sweeping the panel;
 *    • grain            — a whisper of dither to kill gradient banding.
 *
 *  Fragment coordinates arrive in one of two spaces, selected by
 *  [LiquidGlassUniforms.FRAG_OFFSET]:
 *    • Compose RenderEffect path — fragments are already in backdrop-layer
 *      pixel space, so uFragOffset stays (0, 0) and PANEL_POS locates the
 *      panel inside the layer;
 *    • View-system RuntimeShader path — fragments are panel-local, so
 *      uFragOffset carries the panel's top-left in backdrop (decor) pixels
 *      and PANEL_POS stays (0, 0).
 * ═══════════════════════════════════════════════════════════════════════════
 */
const val AGSL_LIQUID_GLASS: String = """
uniform shader uBackdrop;
uniform float2 uLayerSize;
uniform float2 uFragOffset;
uniform float2 uPanelPos;
uniform float2 uPanelSize;
uniform float  uCornerRadius;
uniform float  uEdgeWidth;
uniform float  uDistort;
uniform float  uDispersion;
uniform float  uDepth;
uniform float  uFlow;
uniform float  uSpec;
uniform float  uSat;
uniform float  uTime;
layout(color) uniform float4 uTint;

// Signed distance to a rounded rectangle centered at origin, half extents h.
float sdRRect(float2 p, float2 h, float r) {
    float2 q = abs(p) - (h - r);
    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;
}

// Outward normal of the rounded-rect SDF at p (unit length).
float2 gradSdRRect(float2 p, float2 h, float r) {
    float2 q = abs(p) - (h - r);
    float2 oq = max(q, float2(0.0));
    float l = length(oq);
    if (l > 0.0001) return sign(p) * oq / l;
    // interior straight region — axis-aligned normal
    if (q.x > q.y) return float2(sign(p.x), 0.0);
    return float2(0.0, sign(p.y));
}

// The circle map: 1 - sqrt(1 - x^2). Edge-band displacement curve —
// maximum at the rim, easing to zero at the band's inner boundary.
// This curve is what makes the bend read as thick glass instead of a smear.
float circleMap(float x) { return 1.0 - sqrt(1.0 - x * x); }

float4 main(float2 fragCoord) {
    // ---- geometry -------------------------------------------------------
    float2 layerPos = fragCoord + uFragOffset;   // position in backdrop space
    float2 p     = layerPos - uPanelPos;         // panel-local position
    float2 h     = uPanelSize * 0.5;
    float2 c     = p - h;                        // centered position

    float r   = min(uCornerRadius, min(h.x, h.y));
    float sdf = sdRRect(c, h, r);
    float n_in = -sdf;                           // px inside the silhouette
    float2 n  = gradSdRRect(c, h, r);            // outward normal

    // refraction band height: never wider than the smallest half-extent
    float rh = min(uEdgeWidth, min(h.x, h.y));
    // band position: 1.0 at the rim, 0.0 at the band's inner boundary
    float band = clamp(n_in / max(rh, 0.001), 0.0, 1.0);

    // ---- living wobble — subtle, rim-weighted so the interior stays stable
    float w1 = sin(p.y * 0.016 + uTime * 0.9) * cos(p.x * 0.012 - uTime * 0.7);
    float2 wob = float2(w1, -w1) * uFlow * (0.30 + 0.70 * band);

    // ---- sampling (refraction) ------------------------------------------
    float2 safeMax = max(uLayerSize - float2(1.0), float2(1.0));
    float2 sPos = layerPos - wob;
    float4 col;
    if (n_in >= rh) {
        // interior — clean sample, the lens only bends near the rim
        col = uBackdrop.eval(clamp(sPos, float2(0.0), safeMax));
    } else {
        // the lens: displacement follows the circle map, deepest at the rim
        float d = circleMap(1.0 - band) * min(uDistort, rh);
        // depth effect tips the gradient toward the panel center — a bulge
        float2 dir = normalize(n + uDepth * normalize(c + float2(0.0001)) + float2(0.0001));
        float2 base = clamp(sPos - dir * d, float2(0.0), safeMax);
        // chromatic dispersion — channels split along the bend direction,
        // strongest where the bend is deepest (the rim), gone at the boundary
        float2 off = dir * (d * uDispersion * 0.55);
        col.r = uBackdrop.eval(clamp(base - off, float2(0.0), safeMax)).r;
        col.g = uBackdrop.eval(clamp(base, float2(0.0), safeMax)).g;
        col.b = uBackdrop.eval(clamp(base + off, float2(0.0), safeMax)).b;
        col.a = 1.0;
    }

    // ---- clarity: saturation lift ----------------------------------------
    float lum = dot(col.rgb, float3(0.2126, 0.7152, 0.0722));
    col.rgb = mix(float3(lum), col.rgb, uSat);

    // ---- material tint -----------------------------------------------------
    col.rgb = mix(col.rgb, uTint.rgb, clamp(uTint.a, 0.0, 1.0));

    // ---- specular rim: light from the top-left, wrapped on the true SDF ----
    float facing = 0.5 + 0.5 * dot(n, normalize(float2(-0.7, -0.7)));
    float spec = pow(band, 2.0) * (0.30 + 0.70 * facing) * uSpec;
    col.rgb += float3(spec * 0.42);

    // bright hairline just inside the rim — the glass thickness cue
    float hair = exp(-pow((n_in - 1.6) * 1.1, 2.0)) * 0.16 * uSpec;
    col.rgb += float3(hair);

    // ---- inner shadow along the top seam (light enters from the top) ------
    float top = clamp((c.y + h.y) / max(rh, 0.001), 0.0, 1.0);
    col.rgb -= float3(pow(1.0 - top, 2.0) * 0.07 * uSpec);

    // ---- travelling sheen ---------------------------------------------------
    float diag = (p.x + p.y) / max(uPanelSize.x + uPanelSize.y, 1.0);
    float sheenPos = fract(uTime * 0.05);
    float sheen = exp(-pow((diag - sheenPos) * 12.0, 2.0)) * 0.045 * uSpec;
    col.rgb += float3(sheen);

    // ---- fine grain against banding ------------------------------------------
    float grain = fract(sin(dot(fragCoord, float2(12.9898, 78.233))) * 43758.5453);
    col.rgb += float3((grain - 0.5) * 0.010);

    return col;
}
"""

/**
 * ═══════════════════════════════════════════════════════════════════════════
 *  MATERIAL FLOW — the animated liquid-gradient surface of Orubus UI.
 *
 *  Domain-warped fbm noise driven across three brand colors. Nothing here is
 *  a static bitmap: every frame the colors glide, fold into each other and
 *  drift. Used for hero backgrounds, busy states and brutal "energy" fills.
 *
 *  Renders opaque. Feed it [FlowUniforms.RESOLUTION] in canvas pixels and a
 *  monotonic [TIME] in seconds.
 * ═══════════════════════════════════════════════════════════════════════════
 */
const val AGSL_FLOW: String = """
uniform float2 uResolution;
uniform float  uTime;
layout(color) uniform float4 uColorA;
layout(color) uniform float4 uColorB;
layout(color) uniform float4 uColorC;

float hash21(float2 p) {
    p = fract(p * float2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float vnoise(float2 p) {
    float2 i = floor(p);
    float2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash21(i);
    float b = hash21(i + float2(1.0, 0.0));
    float c = hash21(i + float2(0.0, 1.0));
    float d = hash21(i + float2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float fbm4(float2 p) {
    float v = 0.0;
    float amp = 0.5;
    for (int i = 0; i < 4; i++) {
        v += amp * vnoise(p);
        p = p * 2.02 + float2(17.3, 9.1);
        amp *= 0.5;
    }
    return v;
}

float4 main(float2 fragCoord) {
    float2 uv = fragCoord / max(uResolution, float2(1.0, 1.0));
    float2 flow = float2(uv.x * 1.6, uv.y * 1.1);

    // two-domain warp: the liquid fold
    float w1 = fbm4(flow * 1.4 + float2(uTime * 0.110, -uTime * 0.073));
    float w2 = fbm4(flow * 1.9 - float2(uTime * 0.062, uTime * 0.088) + float2(w1 * 1.6, w1 * 1.6));

    float t    = 0.5 + 0.5 * w2;
    float4 col = mix(uColorA, uColorB, smoothstep(0.22, 0.78, t));
    col = mix(col, uColorC,
        smoothstep(0.52, 0.95,
            fbm4(flow * 0.9 + float2(-uTime * 0.048, uTime * 0.036) + float2(w2 * 1.2, w2 * 1.2))));

    // drifting highlight, faded toward the edges
    float sheen = fbm4(uv * 3.0 + float2(uTime * 0.02, uTime * 0.015)) * 0.10;
    float fade  = 1.0 - min(length(uv - float2(0.5, 0.5)) * 0.85, 1.0);
    col.rgb += float3(sheen * fade);

    return float4(col.rgb, 1.0);
}
"""
