package com.vknxworks.clockctrl.alarm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpcomingMathTest {
    private val min = 60_000L
    private val ring = 1_800_000_000_000L

    @Test fun `the notice comes that many minutes before the ring`() {
        assertEquals(ring - 120 * min, UpcomingMath.noticeAt(ring, 120, ring - 8 * 60 * min))
    }

    @Test fun `an alarm that rings sooner than that gets its notice right away`() {
        val now = ring - 30 * min
        assertEquals(now, UpcomingMath.noticeAt(ring, 120, now))
    }

    @Test fun `no notice when turned off or once the alarm has rung`() {
        assertNull(UpcomingMath.noticeAt(ring, 0, ring - 10 * min))
        assertNull(UpcomingMath.noticeAt(ring, 120, ring))
        assertNull(UpcomingMath.noticeAt(ring, 120, ring + min))
    }

    @Test fun `due only inside the time before the ring`() {
        assertTrue(UpcomingMath.due(ring, 120, ring - 120 * min))
        assertTrue(UpcomingMath.due(ring, 120, ring - 1))
        // An early trigger of a few seconds still counts.
        assertTrue(UpcomingMath.due(ring, 120, ring - 120 * min - 30_000))
        // The ring moved a day ahead (skipped) since the trigger was set: nothing to show.
        assertFalse(UpcomingMath.due(ring + 24 * 60 * min, 120, ring - 120 * min))
        assertFalse(UpcomingMath.due(ring, 120, ring))
        assertFalse(UpcomingMath.due(ring, 0, ring - min))
    }
}
