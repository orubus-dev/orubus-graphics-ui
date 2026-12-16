package app.orubus.ui.views

import android.view.View
import androidx.dynamicanimation.animation.DynamicAnimation
import androidx.dynamicanimation.animation.SpringAnimation
import androidx.dynamicanimation.animation.SpringForce

/**
 * Orubus Motion for the View world — the same spring vocabulary as the
 * Compose layer ([app.orubus.ui.motion.OrubusMotion]), expressed through
 * `androidx.dynamicanimation`.
 */
object OrubusViewsMotion {

    // damping ratios
    const val DAMPING_BOUNCY = 0.52f
    const val DAMPING_SNAPPY = 0.86f
    const val DAMPING_GENTLE = 0.95f
    const val DAMPING_OVERSHOOT = 0.38f

    // stiffnesses
    const val STIFFNESS_BOUNCY = 380f
    const val STIFFNESS_SNAPPY = 500f
    const val STIFFNESS_GENTLE = 260f
    const val STIFFNESS_OVERSHOOT = 420f
    const val STIFFNESS_PRESS = 900f

    /** Buttons, cards, tab pills — a lively settle. */
    fun bouncy(): SpringForce = SpringForce()
        .setDampingRatio(DAMPING_BOUNCY)
        .setStiffness(STIFFNESS_BOUNCY)

    /** Switches, toggles — decisive, minimal overshoot. */
    fun snappy(): SpringForce = SpringForce()
        .setDampingRatio(DAMPING_SNAPPY)
        .setStiffness(STIFFNESS_SNAPPY)

    /** Sheets, scrims — smooth and unhurried. */
    fun gentle(): SpringForce = SpringForce()
        .setDampingRatio(DAMPING_GENTLE)
        .setStiffness(STIFFNESS_GENTLE)

    /** Menus and hero entrances — visible overshoot, used sparingly. */
    fun overshoot(): SpringForce = SpringForce()
        .setDampingRatio(DAMPING_OVERSHOOT)
        .setStiffness(STIFFNESS_OVERSHOOT)

    /** Fast press attack so the touch feels immediate. */
    fun press(): SpringForce = SpringForce()
        .setDampingRatio(0.9f)
        .setStiffness(STIFFNESS_PRESS)

    /**
     * Spring squash on touch. Non-consuming — pair with an OnClickListener
     * so clicks keep working.
     */
    fun View.orubusPress(scaleDown: Float = 0.96f): View {
        val sx = SpringAnimation(this, DynamicAnimation.SCALE_X, 1f).setSpring(press())
        val sy = SpringAnimation(this, DynamicAnimation.SCALE_Y, 1f).setSpring(press())
        setOnTouchListener { _, event ->
            when (event.actionMasked) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    sx.animateToFinalPosition(scaleDown)
                    sy.animateToFinalPosition(scaleDown)
                }
                android.view.MotionEvent.ACTION_UP,
                android.view.MotionEvent.ACTION_CANCEL -> {
                    sx.animateToFinalPosition(1f)
                    sy.animateToFinalPosition(1f)
                }
            }
            false
        }
        return this
    }

    /** Spring a float property to a target. Fire-and-forget. */
    fun View.springTo(
        property: DynamicAnimation.ViewProperty,
        target: Float,
        force: SpringForce = bouncy()
    ) {
        SpringAnimation(this, property, target).setSpring(force).start()
    }
}
