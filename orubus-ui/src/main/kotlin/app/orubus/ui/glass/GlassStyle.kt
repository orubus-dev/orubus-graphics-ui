package app.orubus.ui.glass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.orubus.ui.tokens.OrubusShape

/**
 * The material recipe of a liquid glass panel.
 *
 * @param blur      backdrop blur radius — the frost depth.
 * @param edgeWidth width of the refracting bevel band at the rim.
 * @param distort   how far the backdrop is pulled outward at the rim (lens depth).
 * @param flow      amplitude of the living wobble across the surface.
 * @param spec      specular/rim-light intensity scale (1 = house default).
 * @param sat       backdrop saturation lift — glass reads "cleaner" than air.
 * @param tint      material tint over the backdrop; [Color.Unspecified] picks
 *                  the theme-appropriate house frost.
 * @param corner    corner radius fed to the shader when the shape itself does
 *                  not encode one (e.g. custom outline paths).
 */
@Immutable
data class GlassStyle(
    val blur: Dp = 22.dp,
    val edgeWidth: Dp = 16.dp,
    val distort: Dp = 7.dp,
    val flow: Dp = 1.6.dp,
    val spec: Float = 1f,
    val sat: Float = 1.12f,
    val tint: Color = Color.Unspecified,
    val corner: Dp = OrubusShape.radiusPanel,
    val fallbackAlpha: Float = 0.14f
) {
    companion object {
        /** Thin optical glass — buttons, chips, small wells. */
        val Crisp = GlassStyle(
            blur = 14.dp,
            edgeWidth = 10.dp,
            distort = 4.5.dp,
            flow = 1.dp,
            corner = OrubusShape.radiusRow
        )

        /** The house default — cards, panels, sheets. */
        val Frosted = GlassStyle()

        /** Thick display glass — hero surfaces and overlays. */
        val Deep = GlassStyle(
            blur = 34.dp,
            edgeWidth = 22.dp,
            distort = 10.dp,
            flow = 2.dp,
            corner = OrubusShape.radiusSheet
        )
    }
}
