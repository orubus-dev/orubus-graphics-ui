package app.orubus.ui.views

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class FlowClockTest {
    @Test fun visibilityCannotRestartAPausedView() {
        val clock = FlowClock()
        clock.frame(0, 1f)
        clock.frame(1_000_000_000, 1f)
        clock.paused = true
        clock.visible = false
        clock.visible = true
        assertFalse(clock.running)
        assertEquals(1f, clock.frame(3_000_000_000, 1f), 0f)
        clock.paused = false
        assertEquals(1f, clock.frame(4_000_000_000, 1f), 0f)
        assertEquals(3f, clock.frame(5_000_000_000, 2f), 0f)
    }

    @Test fun stationaryFramesDoNotAccumulateTime() {
        val clock = FlowClock()
        clock.frame(0, 0f)
        assertEquals(0f, clock.frame(9_000_000_000, 1f), 0f)
    }
}
