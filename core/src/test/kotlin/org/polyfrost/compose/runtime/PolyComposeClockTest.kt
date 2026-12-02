package org.polyfrost.compose.runtime

import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.snapshots.Snapshot
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class PolyComposeClockTest {
    @Test
    fun failingCompositionDoesNotStopOthers() {
        val clock = PolyComposeClock()
        val tick = mutableIntStateOf(0)
        var healthySeen = -1
        val healthy = PolyComposeRuntime(clock)
        val broken = PolyComposeRuntime(clock)
        healthy.setContent {
            val v = tick.intValue
            SideEffect { healthySeen = v }
        }
        broken.setContent {
            check(tick.intValue != 1) { "boom" }
        }

        for (i in 1..3) {
            Snapshot.withMutableSnapshot { tick.intValue = i }
            clock.frame()
            assertEquals(i, healthySeen)
        }

        healthy.dispose()
        broken.dispose()
    }
}
