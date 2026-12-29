package app.orubus.ui.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import android.util.AttributeSet
import android.view.View
import app.orubus.shaders.FlowUniforms
import app.orubus.shaders.AGSL_FLOW

/**
 * Material Flow background for the View world — the animated liquid
 * gradient of Orubus UI, on the AGSL flow program (API 33+), a static
 * diagonal gradient below.
 *
 *      <app.orubus.ui.views.FlowView
 *          android:layout_width="match_parent"
 *          android:layout_height="match_parent"
 *          app:orubusColorA="#7B5CFF" app:orubusColorB="#22C4AE"
 *          app:orubusColorC="#FFD23F" app:orubusSpeed="1.0" />
 */
class FlowView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var colorA: Int = 0xFF7B5CFF.toInt()
        set(value) {
            if (field == value) return
            field = value
            invalidate()
        }
    var colorB: Int = 0xFF22C4AE.toInt()
        set(value) {
            if (field == value) return
            field = value
            invalidate()
        }
    var colorC: Int = 0xFFFFD23F.toInt()
        set(value) {
            if (field == value) return
            field = value
            invalidate()
        }
    var speed: Float = 1f
        set(value) {
            if (field == value) return
            field = value
            invalidate()
        }

    private val clock = FlowClock()
    private var agslShader: RuntimeShader? = null
    private val fallbackPaint = Paint()
    private val flowPaint = Paint()

    init {
        context.obtainStyledAttributes(attrs, R.styleable.OrubusFlowView).apply {
            try {
                colorA = getColor(R.styleable.OrubusFlowView_orubusColorA, colorA)
                colorB = getColor(R.styleable.OrubusFlowView_orubusColorB, colorB)
                colorC = getColor(R.styleable.OrubusFlowView_orubusColorC, colorC)
                speed = getFloat(R.styleable.OrubusFlowView_orubusSpeed, speed)
            } finally {
                recycle()
            }
        }
        if (Build.VERSION.SDK_INT >= 33) agslShader = RuntimeShader(AGSL_FLOW)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0) return

        if (Build.VERSION.SDK_INT >= 33 && canvas.isHardwareAccelerated && agslShader != null) {
            val t = clock.frame(System.nanoTime(), speed)
            val shader = agslShader!!
            shader.setFloatUniform(FlowUniforms.RESOLUTION, width.toFloat(), height.toFloat())
            shader.setFloatUniform(FlowUniforms.TIME, t)
            shader.setColorUniform(FlowUniforms.COLOR_A, colorA)
            shader.setColorUniform(FlowUniforms.COLOR_B, colorB)
            shader.setColorUniform(FlowUniforms.COLOR_C, colorC)
            flowPaint.shader = shader
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), flowPaint)
            if (clock.running && isShown && speed != 0f) postInvalidateOnAnimation()
        } else {
            fallbackPaint.shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(colorA, colorC, colorB),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), fallbackPaint)
        }
    }

    /** Stop the flow (e.g. when the screen pauses) to save battery. */
    fun pauseFlow() {
        clock.paused = true
    }

    fun resumeFlow() {
        clock.paused = false
        postInvalidateOnAnimation()
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        clock.visible = visibility == VISIBLE
        if (clock.running) postInvalidateOnAnimation()
    }
}
