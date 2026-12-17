package app.orubus.ui.views

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.AttributeSet
import android.view.View
import android.view.ViewTreeObserver
import android.widget.FrameLayout
import androidx.annotation.RequiresApi
import app.orubus.shaders.AGSL_LIQUID_GLASS
import app.orubus.shaders.LiquidGlassUniforms
import kotlin.math.max
import kotlin.math.min

/**
 * ═══════════════════════════════════════════════════════════════════════════
 *  GlassFrameLayout — liquid glass for the View world.
 *
 *  A FrameLayout whose background is TRUE liquid glass: it captures the
 *  window's decor view into a small bitmap (the scale-down IS the blur),
 *  then renders the region behind itself through the AGSL liquid-glass
 *  program — edge refraction, chromatic fringe, specular rim, flowing
 *  wobble, sheen.
 *
 *  Tiers:
 *    • API 33+ — decor capture → BitmapShader → AGSL liquid glass.
 *    • API 31+ — decor capture → upscaled bilinear (blur) + drawn frost.
 *    • below   — drawn frost scrim (classic look, zero capture).
 *
 *  Usage:
 *      <app.orubus.ui.views.GlassFrameLayout
 *          android:layout_width="match_parent"
 *          android:layout_height="wrap_content"
 *          app:orubusBlurRadius="22dp" app:orubusCornerRadius="24dp">
 *          ...your panel content...
 *      </app.orubus.ui.views.GlassFrameLayout>
 *
 *  The engine re-captures whenever any view in the window invalidates, so
 *  content BEHIND the glass stays live.
 * ═══════════════════════════════════════════════════════════════════════════
 */
class GlassFrameLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    // ---- material knobs (xml attrs or programmatic) ----
    var blurRadiusDp: Float = 22f
    var cornerRadiusDp: Float = 24f
    var edgeWidthDp: Float = 16f
    var distortDp: Float = 7f
    var flowDp: Float = 1.6f
    var specular: Float = 1f
    var saturation: Float = 1.12f

    /** 0 = auto frost by night mode. */
    var tintArgb: Int = 0

    /** Decor-capture downscale — also the blur strength. Smaller = blurrier. */
    var captureScale: Float = 0.16f

    private val densityPx = resources.displayMetrics.density
    private val epochNanos = System.nanoTime()

    private var decorView: View? = null
    private var decorDirty = true
    private var capturing = false
    private var backdropBitmap: Bitmap? = null
    private var backdropCanvas: Canvas? = null
    private var backdropShader33: BitmapShader? = null

    private val preDrawListener = ViewTreeObserver.OnPreDrawListener {
        if (decorDirty && !capturing && isShown && width > 0 && height > 0) {
            captureDecor()
        }
        true
    }

    private val cornerPx: Float get() = cornerRadiusDp * densityPx
    private val roundRect = RectF()
    private val clipPath = Path()

    init {
        context.obtainStyledAttributes(attrs, R.styleable.OrubusGlassView).apply {
            try {
                blurRadiusDp = getDimension(R.styleable.OrubusGlassView_orubusBlurRadius, blurRadiusDp) / densityPx
                cornerRadiusDp = getDimension(R.styleable.OrubusGlassView_orubusCornerRadius, cornerRadiusDp) / densityPx
                edgeWidthDp = getDimension(R.styleable.OrubusGlassView_orubusEdgeWidth, edgeWidthDp) / densityPx
                distortDp = getDimension(R.styleable.OrubusGlassView_orubusDistort, distortDp) / densityPx
                flowDp = getDimension(R.styleable.OrubusGlassView_orubusFlow, flowDp) / densityPx
                specular = getFloat(R.styleable.OrubusGlassView_orubusSpec, specular)
                val tint = getColor(R.styleable.OrubusGlassView_orubusTint, 0)
                if (tint != 0) tintArgb = tint
            } finally {
                recycle()
            }
        }
        setWillNotDraw(false)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        decorView = rootView
        decorView?.viewTreeObserver?.addOnPreDrawListener(preDrawListener)
        decorDirty = true
    }

    override fun onDetachedFromWindow() {
        decorView?.viewTreeObserver?.removeOnPreDrawListener(preDrawListener)
        decorView = null
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        decorDirty = true
    }

    // ------------------------------------------------------------------
    //  backdrop capture
    // ------------------------------------------------------------------

    private fun captureDecor() {
        val decor = decorView ?: return
        val dw = decor.width
        val dh = decor.height
        if (dw <= 0 || dh <= 0) return
        val bw = max(1, (dw * captureScale).toInt())
        val bh = max(1, (dh * captureScale).toInt())
        val bmp = backdropBitmap?.takeIf { it.width == bw && it.height == bh }
            ?: Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888).also {
                backdropBitmap = it
                if (Build.VERSION.SDK_INT >= 33) {
                    backdropShader33 = BitmapShader(it, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
                }
            }
        val canvas = backdropCanvas ?: Canvas(bmp).also { backdropCanvas = it }

        capturing = true
        try {
            bmp.eraseColor(Color.TRANSPARENT)
            canvas.save()
            canvas.scale(captureScale, captureScale)
            decor.draw(canvas)
            canvas.restore()
            decorDirty = false
        } catch (_: Throwable) {
            // a capture must never kill the frame
        } finally {
            capturing = false
        }
    }

    // ------------------------------------------------------------------
    //  drawing
    // ------------------------------------------------------------------

    override fun onDraw(canvas: Canvas) {
        // During a decor capture we contribute nothing — this is what makes
        // the backdrop the TRUE content behind us, and kills recursion.
        if (capturing) return
        if (width <= 0 || height <= 0) return

        val tint = resolvedTint()
        when {
            Build.VERSION.SDK_INT >= 33 && backdropBitmap != null -> drawGlassAgsl(canvas, tint)
            Build.VERSION.SDK_INT >= 31 && backdropBitmap != null -> drawGlassCapture(canvas, tint)
            else -> drawFrostFallback(canvas, tint)
        }
        super.onDraw(canvas)
    }

    @RequiresApi(33)
    private fun drawGlassAgsl(canvas: Canvas, tint: Int) {
        val bmp = backdropBitmap ?: return
        val shader33 = backdropShader33 ?: BitmapShader(bmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            .also { backdropShader33 = it }
        val matrix = Matrix()
        matrix.setScale(1f / captureScale, 1f / captureScale)
        shader33.setLocalMatrix(matrix)

        val loc = IntArray(2)
        getLocationInWindow(loc)
        val panelX = loc[0].toFloat()
        val panelY = loc[1].toFloat()

        val rs = RuntimeShader(AGSL_LIQUID_GLASS)
        // uLayerSize describes the BACKDROP space (decor pixels) — the space
        // `layerPos` lives in after uFragOffset is applied.
        val decorW = decorView?.width ?: (bmp.width / captureScale).toInt()
        val decorH = decorView?.height ?: (bmp.height / captureScale).toInt()
        rs.setFloatUniform(LiquidGlassUniforms.LAYER_SIZE, decorW.toFloat(), decorH.toFloat())
        rs.setFloatUniform(LiquidGlassUniforms.FRAG_OFFSET, panelX, panelY)
        // Views path: fragments arrive panel-local, so uFragOffset carries the
        // panel origin and uPanelPos must MATCH it — the shader then derives
        // panel-local geometry as (layerPos - uPanelPos) = fragCoord exactly.
        rs.setFloatUniform(LiquidGlassUniforms.PANEL_POS, panelX, panelY)
        rs.setFloatUniform(LiquidGlassUniforms.PANEL_SIZE, width.toFloat(), height.toFloat())
        rs.setFloatUniform(LiquidGlassUniforms.CORNER_RADIUS, cornerPx)
        rs.setFloatUniform(LiquidGlassUniforms.EDGE_WIDTH, edgeWidthDp * densityPx)
        rs.setFloatUniform(LiquidGlassUniforms.DISTORT, distortDp * densityPx)
        rs.setFloatUniform(LiquidGlassUniforms.DISPERSION, 0.45f)
        rs.setFloatUniform(LiquidGlassUniforms.DEPTH, 0.20f)
        rs.setFloatUniform(LiquidGlassUniforms.FLOW, flowDp * densityPx)
        rs.setFloatUniform(LiquidGlassUniforms.SPEC, specular)
        rs.setFloatUniform(LiquidGlassUniforms.SAT, saturation)
        rs.setFloatUniform(LiquidGlassUniforms.TIME, timeSeconds())
        rs.setColorUniform(LiquidGlassUniforms.TINT, tint)
        rs.setInputShader(LiquidGlassUniforms.BACKDROP, shader33)

        val paint = Paint().apply { this.shader = rs }
        canvas.save()
        clipRounded(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        drawHairline(canvas)
        canvas.restore()
    }

    private fun drawGlassCapture(canvas: Canvas, tint: Int) {
        val bmp = backdropBitmap ?: return
        val shader = BitmapShader(bmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        val matrix = Matrix()
        // Map this panel's region of the window into the small bitmap, then
        // let bilinear upscale act as the blur.
        val loc = IntArray(2)
        getLocationInWindow(loc)
        // want bitmapTexel(p) = (panelOrigin + p) * captureScale
        // => matrix maps x -> x/captureScale - panelOrigin
        matrix.setScale(1f / captureScale, 1f / captureScale)
        matrix.postTranslate(-loc[0].toFloat(), -loc[1].toFloat())
        shader.setLocalMatrix(matrix)

        canvas.save()
        clipRounded(canvas)
        val paint = Paint().apply { this.shader = shader }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        // frost wash on top
        val frostTop = if (isNightMode()) 0.14f else 0.52f
        val frostBottom = if (isNightMode()) 0.05f else 0.36f
        val frost = Paint().apply {
            this.shader = android.graphics.LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                ColorUtils.alphaColor(frostTop, Color.WHITE),
                ColorUtils.alphaColor(frostBottom, Color.WHITE),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), frost)
        drawHairline(canvas)
        canvas.restore()
    }

    private fun drawFrostFallback(canvas: Canvas, tint: Int) {
        val frostTop = if (isNightMode()) 0.16f else 0.55f
        val frostBottom = if (isNightMode()) 0.06f else 0.38f
        val frost = Paint().apply {
            this.shader = android.graphics.LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                ColorUtils.alphaColor(frostTop, Color.WHITE),
                ColorUtils.alphaColor(frostBottom, Color.WHITE),
                Shader.TileMode.CLAMP
            )
        }
        canvas.save()
        clipRounded(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), frost)
        if (tint != 0 && Color.alpha(tint) > 0) {
            val tintPaint = Paint().apply { color = tint }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), tintPaint)
        }
        drawHairline(canvas)
        canvas.restore()
    }

    // ------------------------------------------------------------------
    //  helpers
    // ------------------------------------------------------------------

    private fun clipRounded(canvas: Canvas) {
        roundRect.set(0f, 0f, width.toFloat(), height.toFloat())
        clipPath.reset()
        clipPath.addRoundRect(roundRect, cornerPx, cornerPx, Path.Direction.CW)
        canvas.clipPath(clipPath)
    }

    private fun drawHairline(canvas: Canvas) {
        val alphaTop = if (isNightMode()) 60 else 220
        val alphaBottom = if (isNightMode()) 14 else 80
        val p = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = densityPx * 0.8f
            isAntiAlias = true
            this.shader = android.graphics.LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                ColorUtils.alphaColor(alphaTop / 255f, Color.WHITE),
                ColorUtils.alphaColor(alphaBottom / 255f, Color.WHITE),
                Shader.TileMode.CLAMP
            )
        }
        val inset = p.strokeWidth / 2f
        roundRect.set(inset, inset, width - inset, height - inset)
        val path = Path()
        path.addRoundRect(roundRect, max(0f, cornerPx - inset), max(0f, cornerPx - inset), Path.Direction.CW)
        canvas.drawPath(path, p)
    }

    private fun resolvedTint(): Int {
        if (tintArgb != 0) return tintArgb
        return if (isNightMode()) ColorUtils.alphaColor(0.07f, Color.WHITE)
        else ColorUtils.alphaColor(0.40f, Color.WHITE)
    }

    private fun isNightMode(): Boolean =
        (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES

    private fun timeSeconds(): Float = (System.nanoTime() - epochNanos) / 1_000_000_000f

    /** Invalidates the backdrop cache — call after external content changes. */
    fun invalidateBackdrop() {
        decorDirty = true
    }

    private object ColorUtils {
        fun alphaColor(alpha: Float, base: Int): Int =
            Color.argb((alpha.coerceIn(0f, 1f) * 255f).toInt(), Color.red(base), Color.green(base), Color.blue(base))
    }
}
