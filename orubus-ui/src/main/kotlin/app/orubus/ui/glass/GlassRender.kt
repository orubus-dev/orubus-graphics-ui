package app.orubus.ui.glass

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.toArgb
import app.orubus.shaders.AGSL_FLOW
import app.orubus.shaders.AGSL_LIQUID_GLASS
import app.orubus.shaders.FlowUniforms
import app.orubus.shaders.LiquidGlassUniforms

/**
 * The RenderEffect pipeline (API 33+).
 *
 * Full glass = backdrop blur chained into the AGSL liquid-glass program:
 *
 *     layer ──▶ blur ──▶ AGSL liquid glass ──▶ panel
 *
 * The AGSL stage does edge refraction, chromatic fringing, specular rim,
 * inner shadow, flowing wobble, travelling sheen and grain.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal object GlassRender {

    /**
     * Whether this device can still compile and run the AGSL program.
     * Set once, never reset: the first failure (a wedged GPU stack, a
     * driver that refuses the program) degrades EVERY panel to the drawn
     * frost tier instead of crashing the frame loop — the app keeps
     * working, the look simply loses its refraction.
     */
    @Volatile
    var agslAvailable: Boolean = true
        private set

    /** Build the full liquid-glass [RenderEffect] for one panel, or null
     *  when the device's shader stack is out of service (frost fallback). */
    fun liquidGlassEffectOrNull(
        layerSize: IntSize,
        panelPos: Offset,
        panelSize: Size,
        cornerRadiusPx: Float,
        blurPx: Float,
        edgeWidthPx: Float,
        distortPx: Float,
        dispersion: Float,
        depth: Float,
        flowPx: Float,
        spec: Float,
        sat: Float,
        time: Float,
        tint: Int
    ): RenderEffect? {
        if (!agslAvailable) return null
        return runCatching {
            liquidGlassEffect(
                layerSize, panelPos, panelSize, cornerRadiusPx, blurPx,
                edgeWidthPx, distortPx, dispersion, depth, flowPx, spec, sat, time, tint
            )
        }.onFailure { e ->
            agslAvailable = false
            android.util.Log.w("orubus-glass", "AGSL unavailable — frost fallback", e)
        }.getOrNull()
    }

    /** The raw builder — AGSL compile happens here, guarded by the caller. */
    private fun liquidGlassEffect(
        layerSize: IntSize,
        panelPos: Offset,
        panelSize: Size,
        cornerRadiusPx: Float,
        blurPx: Float,
        edgeWidthPx: Float,
        distortPx: Float,
        dispersion: Float,
        depth: Float,
        flowPx: Float,
        spec: Float,
        sat: Float,
        time: Float,
        tint: Int
    ): RenderEffect {
        val shader = RuntimeShader(AGSL_LIQUID_GLASS)
        shader.setFloatUniform(LiquidGlassUniforms.LAYER_SIZE, layerSize.width.toFloat(), layerSize.height.toFloat())
        // Compose path: fragments already arrive in layer space.
        shader.setFloatUniform(LiquidGlassUniforms.FRAG_OFFSET, 0f, 0f)
        shader.setFloatUniform(LiquidGlassUniforms.PANEL_POS, panelPos.x, panelPos.y)
        shader.setFloatUniform(LiquidGlassUniforms.PANEL_SIZE, panelSize.width, panelSize.height)
        shader.setFloatUniform(LiquidGlassUniforms.CORNER_RADIUS, cornerRadiusPx)
        shader.setFloatUniform(LiquidGlassUniforms.EDGE_WIDTH, edgeWidthPx)
        shader.setFloatUniform(LiquidGlassUniforms.DISTORT, distortPx)
        shader.setFloatUniform(LiquidGlassUniforms.DISPERSION, dispersion)
        shader.setFloatUniform(LiquidGlassUniforms.DEPTH, depth)
        shader.setFloatUniform(LiquidGlassUniforms.FLOW, flowPx)
        shader.setFloatUniform(LiquidGlassUniforms.SPEC, spec)
        shader.setFloatUniform(LiquidGlassUniforms.SAT, sat)
        shader.setFloatUniform(LiquidGlassUniforms.TIME, time)
        shader.setColorUniform(LiquidGlassUniforms.TINT, tint)

        val blur = RenderEffect.createBlurEffect(blurPx, blurPx, android.graphics.Shader.TileMode.CLAMP)
        // chain: inner blur feeds the outer runtime shader as uBackdrop
        val shaderEffect = RenderEffect.createRuntimeShaderEffect(shader, LiquidGlassUniforms.BACKDROP)
        return RenderEffect.createChainEffect(shaderEffect, blur)
    }

    /** Blur-only backdrop for the API 31–32 path (no AGSL below 33). */
    fun blurOnlyEffectOrNull(blurPx: Float): RenderEffect? {
        if (!agslAvailable) return null
        return runCatching {
            RenderEffect.createBlurEffect(blurPx, blurPx, android.graphics.Shader.TileMode.CLAMP)
        }.onFailure { e ->
            agslAvailable = false
            android.util.Log.w("orubus-glass", "RenderEffect blur unavailable — frost fallback", e)
        }.getOrNull()
    }

    /** Reusable AGSL flow program for material-flow surfaces. */
    fun flowShader(): RuntimeShader = RuntimeShader(AGSL_FLOW)

    fun applyFlowUniforms(
        shader: RuntimeShader,
        size: Size,
        time: Float,
        colors: List<Int>
    ) {
        shader.setFloatUniform(FlowUniforms.RESOLUTION, size.width, size.height)
        shader.setFloatUniform(FlowUniforms.TIME, time)
        val a = colors.getOrElse(0) { 0xFF7B5CFF.toInt() }
        val b = colors.getOrElse(1) { 0xFF22C4AE.toInt() }
        val c = colors.getOrElse(2) { 0xFFFFD23F.toInt() }
        shader.setColorUniform(FlowUniforms.COLOR_A, a)
        shader.setColorUniform(FlowUniforms.COLOR_B, b)
        shader.setColorUniform(FlowUniforms.COLOR_C, c)
    }
}
