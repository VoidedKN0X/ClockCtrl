package com.vknxworks.clockctrl.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import java.nio.file.Files

class ClockStoreTest {
    @Test fun stoppingARingingTimerResetsIt() {
        val t = Timer(id = 3, label = "Tea", lengthMs = 180_000L, remainingMs = 0L, endAt = 0L, ringing = true)
        val s = t.stoppedAfterRinging()
        assertFalse(s.ringing)
        assertEquals(180_000L, s.remainingMs)
        assertEquals(0L, s.endAt)
        assertTrue(s.reset)
    }

    @Test fun stoppingLeavesATimerThatNoLongerRingsAlone() {
        // For example one that got +1 minute in the meantime: it must keep running.
        val running = Timer(id = 3, lengthMs = 180_000L, remainingMs = 60_000L, endAt = 5_000_000L, ringing = false)
        assertSame(running, running.stoppedAfterRinging())
    }

    @Test fun aSnoozeStillAheadRingsAtItsTime() {
        assertEquals(10_000L, Snooze(alarmId = 1, until = 10_000L).ringAt(now = 4_000L, graceMs = 600_000L))
    }

    @Test fun aSnoozeThatPassedWhileThePhoneWasOffRingsInAMoment() {
        // Due two minutes ago, alarms ring for ten: it would still be ringing, so it rings now.
        val now = 1_000_000L
        assertEquals(now + Snooze.OVERDUE_DELAY_MS, Snooze(1, now - 120_000L).ringAt(now, graceMs = 600_000L))
        assertEquals(now + Snooze.OVERDUE_DELAY_MS, Snooze(1, now).ringAt(now, graceMs = 600_000L))
        assertEquals(now + Snooze.OVERDUE_DELAY_MS, Snooze(1, now - 600_000L).ringAt(now, graceMs = 600_000L))
    }

    @Test fun aSnoozeOlderThanTheRingTimeIsMissed() {
        val now = 1_000_000L
        assertNull(Snooze(1, now - 600_001L).ringAt(now, graceMs = 600_000L))
    }

    @Test fun snoozesAreSavedAndOlderFilesHaveNone() {
        assertTrue(ClockStore.decode("""{"alarms":[{"id":1,"hour":7,"minute":30}],"nextId":2}""".toByteArray()).snoozes.isEmpty())
        val d = ClockStore.decode("""{"alarms":[{"id":1,"hour":7,"minute":30}],"snoozes":[{"alarmId":1,"until":1765843800000,"label":"Work","challenge":2}]}""".toByteArray())
        assertEquals(listOf(Snooze(1, 1765843800000L, "Work", 2)), d.snoozes)
    }

    @Test fun decodeReadsAValidFile() {
        val text = """{"alarms":[{"id":1,"hour":7,"minute":30}],"nextId":2,"someFutureField":true}"""
        val d = ClockStore.decode(text.toByteArray())
        assertEquals(1, d.alarms.size)
        assertEquals(7, d.alarms[0].hour)
        assertEquals(2, d.nextId)
    }

    @Test fun decodeRefusesADamagedFile() {
        for (bad in listOf("{\"alarms\":[{\"id\":1,", "not json", "{\"alarms\":\"x\"}")) {
            try {
                ClockStore.decode(bad.toByteArray())
                fail("decoded $bad")
            } catch (e: Exception) {
                // expected
            }
        }
    }

    private fun <T> inFolder(block: (File, File) -> T): T {
        val dir = Files.createTempDirectory("clock").toFile()
        return try { block(File(dir, "clock.json"), File(dir, "copy/clock.json")) } finally { dir.deleteRecursively() }
    }

    private val one = """{"alarms":[{"id":1,"hour":7,"minute":30}],"nextId":2}"""

    @Test fun aFirstStartIsNoTrouble() = inFolder { file, copy ->
        assertEquals(ClockData() to null, ClockStore.read(ClockStore.kept(file, copy)))
    }

    @Test fun oneDamagedFileLosesNoAlarm() = inFolder { file, copy ->
        file.writeText(one)
        // The file of an earlier version gets its second copy at the first start.
        assertEquals(null, ClockStore.read(ClockStore.kept(file, copy)).second)
        for (damage in listOf("", one.dropLast(9), "\u0000\u0000\u0000")) {
            file.writeText(damage)
            val (data, trouble) = ClockStore.read(ClockStore.kept(file, copy))
            assertEquals(ClockStore.Trouble.RESCUED, trouble)
            assertEquals(7, data.alarms.single().hour)
            // Healed: the next start has nothing to say, and what was damaged is kept.
            assertEquals(null, ClockStore.read(ClockStore.kept(file, copy)).second)
        }
        assertEquals(3, file.parentFile!!.listFiles()!!.count { ".unreadable-" in it.name })
    }

    @Test fun bothDamagedIsNotTheSameAsNoAlarms() = inFolder { file, copy ->
        file.writeText("damaged")
        copy.parentFile!!.mkdirs()
        copy.writeText("also")
        val kept = ClockStore.kept(file, copy)
        assertEquals(ClockData() to ClockStore.Trouble.UNREADABLE, ClockStore.read(kept))
        // Nothing is written over it; the next change puts it aside.
        assertEquals("damaged", file.readText())
        assertTrue(kept.write(one.toByteArray()))
        assertTrue(file.parentFile!!.listFiles()!!.filter { ".unreadable-" in it.name }.map { it.readText() }.toSet() == setOf("damaged", "also"))
        assertEquals(null, ClockStore.read(ClockStore.kept(file, copy)).second)
    }
}
