package app.orubus.ui.demo

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import app.orubus.ui.views.Brutal
import app.orubus.ui.views.BrutalButton
import app.orubus.ui.views.BrutalCardView
import app.orubus.ui.views.FlowView
import app.orubus.ui.views.GlassFrameLayout

/**
 * The View-system face of Orubus UI — same language, classic tooling:
 * [FlowView] liquid background, [GlassFrameLayout] real glass panels,
 * [BrutalButton]/[BrutalCardView] ink-and-shadow widgets, all on
 * dynamicanimation springs.
 */
class ViewsDemoActivity : android.app.Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val density = resources.displayMetrics.density
        fun dp(v: Int): Int = (v * density).toInt()

        val root = FrameLayout(this)

        // living canvas behind everything
        val flow = FlowView(this)
        flow.colorA = Brutal.VIOLET
        flow.colorB = Brutal.TEAL
        flow.colorC = Brutal.YOLK
        root.addView(
            flow,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Color.TRANSPARENT)
        root.addView(
            scroll,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(40), dp(20), dp(40))
        }
        scroll.addView(
            column,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        fun title(text: String) {
            val tv = TextView(this).apply {
                this.text = text
                setTextColor(Color.WHITE)
                textSize = 24f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                setPadding(0, dp(28), 0, dp(12))
            }
            column.addView(tv)
        }

        title("Orubus UI — Views layer")

        // ---- glass panel with content -------------------------------
        val glass = GlassFrameLayout(this).apply {
            cornerRadiusDp = 20f
            blurRadiusDp = 24f
        }
        val glassColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        val glassText = TextView(this).apply {
            text = "Real glass, real tooling.\nThis panel samples the window behind itself — blur, refraction, specular rim, living wobble — with zero Compose in sight."
            setTextColor(Color.WHITE)
            textSize = 15f
            setPadding(0, dp(4), 0, dp(8))
        }
        glassColumn.addView(glassText)
        val glassButton = Button(this).apply {
            text = "tap — glass is just a container"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            gravity = Gravity.START
        }
        glassColumn.addView(glassButton)
        glass.addView(glassColumn)
        val glassLp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        glassLp.setMargins(0, 0, 0, dp(8))
        column.addView(glass, glassLp)

        // ---- brutal pieces ------------------------------------------
        val brutalCard = BrutalCardView(this).apply { fill = Brutal.YOLK }
        val brutalText = TextView(this).apply {
            text = "Brutal card — two points of ink, five points of shadow, zero apologies."
            setTextColor(Brutal.INK)
            textSize = 15f
        }
        brutalCard.addView(brutalText)
        column.addView(
            brutalCard,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        title("Brutal buttons")
        val btnRow = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        listOf(Brutal.RED, Brutal.TEAL, Brutal.PINK, Brutal.SKY).forEach { color ->
            val b = BrutalButton(this).apply {
                this.fill = color
                text = "press me"
            }
            val blp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            blp.setMargins(0, 0, 0, dp(10))
            btnRow.addView(b, blp)
        }
        column.addView(btnRow)

        val footer = TextView(this).apply {
            text = "made by orubus"
            setTextColor(Color.argb(180, 255, 255, 255))
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(0, dp(36), 0, 0)
        }
        column.addView(footer)

        setContentView(root)
    }
}
