package app.orubus.ui.views

/** Advance only between active frames. Visibility never overrides an explicit pause. */
internal class FlowClock {
    private var previous: Long? = null
    private var seconds = 0.0
    var paused = false
        set(value) {
            field = value
            if (value) previous = null
        }
    var visible = true
        set(value) {
            field = value
            if (!value) previous = null
        }
    val running get() = visible && !paused

    fun frame(now: Long, speed: Float): Float {
        if (running && speed != 0f) {
            previous?.let { seconds += (now - it) * speed.toDouble() / 1_000_000_000.0 }
            previous = now
        } else {
            previous = null
        }
        return seconds.toFloat()
    }
}
