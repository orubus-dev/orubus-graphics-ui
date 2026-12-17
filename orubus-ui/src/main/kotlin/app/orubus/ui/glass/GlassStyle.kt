package app.orubus.ui.glass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.orubus.ui.tokens.OrubusShape

/**
 * The material recipe of a liquid glass panel.
 *
 * @param blur       backdrop blur radius — the frost depth.
 * @param edgeWidth  width of the refracting band measured inward from the rim.
 * @param distort    how far the lens pulls the backdrop at the rim (px-scale).
 * @param flow       amplitude of the living wobble across the surface.
 * @param dispersion chromatic dispersion along the bend (0 = none, 1 = strong).
 * @param depth      lens depth — tips the refraction toward the panel center.
 * @param spec       specular/rim-light intensity scale (1 = house default).
 * @param sat        backdrop saturation lift — glass reads "cleaner" than air.
 * @param tint       material tint over the backdrop; [Color.Unspecified] picks
 *                   the theme-appropriate house frost.
 * @param corner     corner radius fed to the shader when the shape itself does
 *                   not encode one (e.g. custom outline paths).
 */
@Immutable
data class GlassStyle(
    val blur: Dp = 18.dp,
    val edgeWidth: Dp = 24.dp,
    val distort: Dp = 24.dp,
    val flow: Dp = 1.2.dp,
    val dispersion: Float = 0.45f,
    val depth: Float = 0.20f,
    val spec: Float = 1.15f,
    val sat: Float = 1.18f,
    val tint: Color = Color.Unspecified,
    val corner: Dp = OrubusShape.radiusPanel,
    val fallbackAlpha: Float = 0.14f
) {
    companion object {
        /** Thin optical glass — buttons, chips, small wells. */
        val Crisp = GlassStyle(
            blur = 12.dp,
            edgeWidth = 14.dp,
            distort = 16.dp,
            flow = 0.8.dp,
            dispersion = 0.35f,
            depth = 0.15f,
            corner = OrubusShape.radiusRow
        )

        /** The house default — cards, panels, sheets. */
        val Frosted = GlassStyle()

        /** Thick display glass — hero surfaces and overlays. */
        val Deep = GlassStyle(
            blur = 30.dp,
            edgeWidth = 30.dp,
            distort = 34.dp,
            flow = 1.8.dp,
            dispersion = 0.55f,
            depth = 0.25f,
            corner = OrubusShape.radiusSheet
        )
    }
}
