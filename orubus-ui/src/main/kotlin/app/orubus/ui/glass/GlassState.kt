package app.orubus.ui.glass

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates

/**
 * Shared engine state for one window of glass. Created by [OrubusGlassRoot];
 * panels discovered through [LocalGlassState] sample the recorded backdrop.
 *
 * `time` is the shared animation clock (seconds, monotonic within the hour)
 * driving every glass flow, sheen and wobble in the window in lockstep.
 */
class GlassState internal constructor(
    internal val layer: GraphicsLayer
) {
    /** True while the backdrop layer is being re-recorded (two-pass draw). */
    internal var recording: Boolean = false

    internal var rootCoordinates: LayoutCoordinates? = null

    /**
     * The backdrop is recorded at this fraction of the root's pixel size —
     * the glass samples a small texture and the panel scales it back up
     * (blur hides the softness). Roughly a 90%+ cut in per-frame GPU work
     * versus full-resolution capture, which is what keeps mid-range GPUs
     * off the ANR dialog.
     */
    internal var captureScale: Float = 1f

    var time: Float by mutableStateOf(0f)
        internal set
}

/** Provided by [OrubusGlassRoot]. Outside a root, glass degrades to scrim. */
val LocalGlassState = staticCompositionLocalOf<GlassState?> { null }
