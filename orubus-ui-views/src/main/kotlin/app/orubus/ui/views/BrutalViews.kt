package app.orubus.ui.views

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.util.AttributeSet
import android.widget.Button
import android.widget.FrameLayout
import androidx.dynamicanimation.animation.DynamicAnimation
import androidx.dynamicanimation.animation.SpringAnimation

/**
 * ═══════════════════════════════════════════════════════════════════════════
 *  The Neo-Brutalist layer for the View world: heavy ink borders, hard
 *  offset shadows that collapse on press, vibrant fills, loud type.
 *  Motion runs on [OrubusViewsMotion] springs.
 * ═══════════════════════════════════════════════════════════════════════════
 */
object Brutal {
    const val BORDER_DP: Float = 2f
    const val SHADOW_DP: Float = 5f
    val INK = Color.rgb(20, 20, 20)
    val PAPER = Color.rgb(251, 245, 234)
    val RED = Color.rgb(255, 77, 77)
    val YOLK = Color.rgb(255, 210, 63)
    val VIOLET = Color.rgb(123, 92, 255)
    val TEAL = Color.rgb(34, 196, 174)
    val PINK = Color.rgb(255, 122, 198)
    val SKY = Color.rgb(75, 158, 255)
    val LIME = Color.rgb(62, 212, 126)
    val TANG = Color.rgb(255, 159, 28)

    /** Readable text on a vibrant fill. */
    fun on(fill: Int): Int =
        if ((Color.red(fill) * 2126 + Color.green(fill) * 7152 + Color.blue(fill) * 722) / 10000 > 128) INK
        else Color.WHITE

    internal fun brutalBackground(fill: Int, radiusPx: Float, shadowPx: Float, borderPx: Float): LayerDrawable {
        val shadow = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusPx
            setColor(INK)
        }
        val body = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusPx
            setColor(fill)
            setStroke(borderPx.toInt(), INK)
        }
        val ld = LayerDrawable(arrayOf(shadow, body))
        // body is inset by the shadow depth on right+bottom → ink peeks out
        ld.setLayerInset(1, 0, 0, shadowPx.toInt(), shadowPx.toInt())
        return ld
    }
}

/**
 * Brutal button — ink border, hard shadow collapsing on press, spring
 * squash via [OrubusViewsMotion]. Non-consuming touch: pair with an
 * OnClickListener as usual.
 */
class BrutalButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : Button(context, attrs) {

    var fill: Int = Brutal.VIOLET
        set(value) {
            field = value
            restyle()
        }

    private val densityPx = resources.displayMetrics.density
    private val radiusPx = 10f * densityPx
    private val shadowPx = Brutal.SHADOW_DP * densityPx
    private val borderPx = Brutal.BORDER_DP * densityPx

    private val scaleX = SpringAnimation(this, DynamicAnimation.SCALE_X, 1f)
        .setSpring(OrubusViewsMotion.press())
    private val scaleY = SpringAnimation(this, DynamicAnimation.SCALE_Y, 1f)
        .setSpring(OrubusViewsMotion.press())
    private val sink = SpringAnimation(this, DynamicAnimation.TRANSLATION_Y, 0f)
        .setSpring(OrubusViewsMotion.press())

    init {
        restyle()
        textSize = 15f
        setTypeface(typeface, Typeface.BOLD)
        isAllCaps = false
        setPadding(
            (22 * densityPx).toInt(), (14 * densityPx).toInt(),
            (22 * densityPx).toInt(), (14 * densityPx).toInt()
        )
        setOnTouchListener { _, event ->
            when (event.actionMasked) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    scaleX.animateToFinalPosition(0.97f)
                    scaleY.animateToFinalPosition(0.97f)
                    sink.animateToFinalPosition(shadowPx * 0.7f)
                }
                android.view.MotionEvent.ACTION_UP,
                android.view.MotionEvent.ACTION_CANCEL -> {
                    scaleX.animateToFinalPosition(1f)
                    scaleY.animateToFinalPosition(1f)
                    sink.animateToFinalPosition(0f)
                }
            }
            false
        }
    }

    private fun restyle() {
        background = Brutal.brutalBackground(fill, radiusPx, shadowPx, borderPx)
        setTextColor(Brutal.on(fill))
    }
}

/**
 * Brutal card container — the same ink-and-shadow language around arbitrary
 * content.
 */
class BrutalCardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    var fill: Int = Brutal.PAPER
        set(value) {
            field = value
            restyle()
        }

    var shadowDepthDp: Float = Brutal.SHADOW_DP
        set(value) {
            field = value
            restyle()
        }

    private val densityPx = resources.displayMetrics.density
    private val radiusPx = 12f * densityPx

    init {
        restyle()
        clipToPadding = false
        clipChildren = false
        val pad = (20 * densityPx).toInt()
        setPadding(pad, pad, pad, pad)
    }

    private fun restyle() {
        background = Brutal.brutalBackground(
            fill, radiusPx, shadowDepthDp * densityPx, Brutal.BORDER_DP * densityPx
        )
    }
}
