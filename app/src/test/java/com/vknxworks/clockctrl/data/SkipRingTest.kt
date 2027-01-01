package com.vknxworks.clockctrl.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

/** "Skip this alarm" on a notice skips the ring the notice was shown for, and never a later one. */
class SkipRingTest {
    private val evening = ZonedDateTime.of(2026, 12, 23, 22, 0, 0, 0, ZoneId.of("Europe/Brussels"))
    private val daily = Alarm(id = 1, hour = 7, minute = 0, days = setOf(1, 2, 3, 4, 5, 6, 7))
    private val ring = daily.next(evening)!!
    private val ringMs = ring.toInstant().toEpochMilli()

    @Test
    fun `the ring it was shown for is skipped, the day after rings`() {
        val before = ring.minusMinutes(30)
        assertEquals(ring.plusDays(1), daily.skipped(ringMs, before)!!.next(before))
    }

    @Test
    fun `a second tap or a tap after the ring leaves tomorrow alone`() {
        val before = ring.minusMinutes(30)
        assertNull(daily.skipped(ringMs, before)!!.skipped(ringMs, before.plusSeconds(1)))
        assertNull(daily.skipped(ringMs, ring))
        assertNull(daily.skipped(ringMs, ring.plusMinutes(5)))
        // A notice without a ring time (from an older version) skips nothing.
        assertNull(daily.skipped(0L, before))
    }

    @Test
    fun `an alarm moved or switched off after the notice is left alone`() {
        val before = ring.minusMinutes(30)
        assertNull(daily.copy(hour = 8).skipped(ringMs, before))
        assertNull(daily.copy(enabled = false).skipped(ringMs, before))
    }

    @Test
    fun `a one-time alarm switches off, but not once it is set for another day`() {
        val once = Alarm(id = 2, hour = 7, minute = 0)
        assertFalse(once.skipped(ringMs, ring.minusMinutes(1))!!.enabled)
        // It rang and is snoozed (switched off), or was switched on again for the next day.
        assertNull(once.copy(enabled = false).skipped(ringMs, ring.minusMinutes(1)))
        assertNull(once.skipped(ringMs, ring.plusMinutes(1)))
    }

    @Test
    fun `from the app itself the next ring is meant, whichever that is`() {
        assertEquals(ring.plusDays(2), daily.skipped(now = ring)!!.next(ring))
    }

    @Test
    fun `switched on again, an alarm on a date that has passed rings the next time its hour comes`() {
        val once = Alarm(id = 3, hour = 7, minute = 0, enabled = false, date = "2026-12-24")
        assertEquals("2026-12-24", once.aheadDate(evening))
        assertNull(once.aheadDate(ring))
        assertEquals(ring.plusDays(1), once.copy(enabled = true, date = once.aheadDate(ring)).next(ring))
    }
}
