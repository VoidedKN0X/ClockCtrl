package com.vknxworks.clockctrl.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.vknxworks.clockctrl.MainActivity
import com.vknxworks.clockctrl.data.Alarm
import com.vknxworks.clockctrl.data.ClockData
import com.vknxworks.clockctrl.data.ClockStore
import com.vknxworks.clockctrl.data.Snooze
import com.vknxworks.clockctrl.data.Timer
import java.time.ZonedDateTime

/**
 * Sets every alarm with Android's alarm-clock API (shown in the status bar and on the lock screen, rings on time even
 * in battery saving), and timers as exact alarms. Called after every change, after a restart and when the time or
 * time zone changes.
 */
object Scheduler {
    private const val REQ_SNOOZE = 1_000_000
    private const val REQ_TIMER = 2_000_000
    private const val REQ_SUNRISE = 3_000_000
    private const val REQ_UPCOMING = 4_000_000

    private fun am(context: Context) = context.getSystemService(AlarmManager::class.java)

    /** Exact alarms are allowed (Android 13+ grants this to alarm clock apps). */
    fun canSchedule(context: Context): Boolean = runCatching { am(context)?.canScheduleExactAlarms() != false }.getOrDefault(true)

    private fun ringIntent(context: Context, action: String, id: Int, req: Int): PendingIntent = PendingIntent.getBroadcast(
        context, req,
        Intent(context, AlarmReceiver::class.java).setAction(action).putExtra(AlarmReceiver.EXTRA_ID, id),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun showAlarms(context: Context): PendingIntent = PendingIntent.getActivity(
        context, 0,
        Intent(context, MainActivity::class.java).setAction(MainActivity.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    /**
     * Sets everything again. [afterRestart]: the phone has just started, so Android has forgotten every alarm and
     * removed every notification; the "snoozed until" notifications are shown again too.
     */
    fun rescheduleAll(context: Context, afterRestart: Boolean = false) {
        val data = ClockStore.load(context)
        if (afterRestart) Upcoming.forgetShown(context)
        data.alarms.forEach { schedule(context, it) }
        rescheduleSnoozes(context, data, afterRestart)
        data.timers.forEach { scheduleTimer(context, it) }
        Notifications.updateTimers(context, data)
        Notifications.updateStopwatch(context, data.stopwatch)
    }

    private fun sunriseIntent(context: Context, id: Int): PendingIntent =
        ringIntent(context, AlarmReceiver.ACTION_SUNRISE, id, REQ_SUNRISE + id)

    private fun upcomingIntent(context: Context, id: Int): PendingIntent =
        ringIntent(context, AlarmReceiver.ACTION_UPCOMING, id, REQ_UPCOMING + id)

    fun schedule(context: Context, alarm: Alarm) {
        val pi = ringIntent(context, AlarmReceiver.ACTION_RING, alarm.id, alarm.id)
        val sunrise = sunriseIntent(context, alarm.id)
        val manager = am(context) ?: return
        val next = if (alarm.enabled) alarm.next() else null
        val upcoming = upcomingIntent(context, alarm.id)
        if (next == null) {
            manager.cancel(pi)
            manager.cancel(sunrise)
            manager.cancel(upcoming)
            Upcoming.sync(context, alarm.id, null)
            Sunrise.stop(context, alarm.id)
            return
        }
        val ringAt = next.toInstant().toEpochMilli()
        setClock(context, ringAt, pi)
        // The "upcoming alarm" notice: an ordinary trigger that doesn't wake the phone (a sleeping phone shows it
        // when it next wakes, which is when someone can read it).
        Upcoming.sync(context, alarm.id, ringAt)
        val noticeAt = UpcomingMath.noticeAt(ringAt, ClockStore.load(context).upcomingMinutes, System.currentTimeMillis())
        if (noticeAt != null && noticeAt <= System.currentTimeMillis()) {
            // Already that close to the ring (an alarm set for half an hour from now): the notice shows at once.
            manager.cancel(upcoming)
            Upcoming.begin(context, alarm.id)
        } else if (noticeAt != null) {
            runCatching { manager.setWindow(AlarmManager.RTC, noticeAt, 10 * 60_000L, upcoming) }
        } else {
            manager.cancel(upcoming)
            Upcoming.end(context, alarm.id)
        }
        // Sunrise: a second, exact trigger that many minutes before the ring (not an alarm clock of its own, so
        // the status bar and other apps still show the real alarm time).
        val preAt = SunriseMath.preAlarmAt(ringAt, alarm.sunriseMinutes, System.currentTimeMillis())
        if (preAt != null) {
            runCatching { manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, preAt, sunrise) }
                .onFailure { runCatching { manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, preAt, sunrise) } }
            Sunrise.stop(context, alarm.id)
        } else {
            manager.cancel(sunrise)
            // A sunrise already under way for this same ring carries on; any other one ends.
            Sunrise.stop(context, alarm.id, keepRingAt = if (alarm.sunriseMinutes > 0) ringAt else null)
        }
    }

    fun cancel(context: Context, alarmId: Int) {
        am(context)?.cancel(ringIntent(context, AlarmReceiver.ACTION_RING, alarmId, alarmId))
        am(context)?.cancel(snoozeIntent(context, alarmId))
        forgetSnooze(context, alarmId)
        am(context)?.cancel(sunriseIntent(context, alarmId))
        Sunrise.stop(context, alarmId)
        am(context)?.cancel(upcomingIntent(context, alarmId))
        Upcoming.sync(context, alarmId, null)
    }

    private fun snoozeIntent(context: Context, alarmId: Int): PendingIntent =
        ringIntent(context, AlarmReceiver.ACTION_RING, alarmId, REQ_SNOOZE + alarmId)

    /** Whether Android still holds the snooze of this alarm (it doesn't after a restart or a force stop). */
    private fun snoozeIsSet(context: Context, alarmId: Int): Boolean = PendingIntent.getBroadcast(
        context, REQ_SNOOZE + alarmId,
        Intent(context, AlarmReceiver::class.java).setAction(AlarmReceiver.ACTION_RING).putExtra(AlarmReceiver.EXTRA_ID, alarmId),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE,
    ) != null

    private fun forgetSnooze(context: Context, alarmId: Int) {
        if (ClockStore.load(context).snoozes.any { it.alarmId == alarmId }) {
            ClockStore.update(context) { d -> d.copy(snoozes = d.snoozes.filter { it.alarmId != alarmId }) }
        }
    }

    fun cancelSnooze(context: Context, alarmId: Int) {
        am(context)?.cancel(snoozeIntent(context, alarmId))
        forgetSnooze(context, alarmId)
    }

    /** Rings the alarm again in [minutes]. Returns when (epoch ms). Saved, so it survives a restart of the phone. */
    fun snooze(context: Context, alarmId: Int, minutes: Int, label: String = "", challenge: Int = 0): Long {
        val at = System.currentTimeMillis() + minutes * 60_000L
        ClockStore.update(context) { d -> d.copy(snoozes = d.snoozes.filter { it.alarmId != alarmId } + Snooze(alarmId, at, label, challenge)) }
        setClock(context, at, snoozeIntent(context, alarmId))
        return at
    }

    /**
     * Snoozed alarms after a restart or a clock change: set again for their time. One whose time passed while the
     * phone was off rings in a moment when it would still be ringing now (within the "ring for" time); an older one
     * is a missed alarm.
     */
    private fun rescheduleSnoozes(context: Context, data: ClockData, afterRestart: Boolean) {
        if (data.snoozes.isEmpty()) return
        val now = System.currentTimeMillis()
        val grace = data.ringMinutes.coerceIn(1, 60) * 60_000L
        for (s in data.snoozes) {
            val at = if (data.alarms.any { it.id == s.alarmId }) s.ringAt(now, grace) else null
            if (at == null) {
                forgetSnooze(context, s.alarmId)
                am(context)?.cancel(snoozeIntent(context, s.alarmId))
                if (data.alarms.any { it.id == s.alarmId }) Notifications.missed(context, s.label)
            } else {
                // Android no longer knows this snooze (a restart or a force stop took it, and its notification with
                // it): then the notification is shown again as well. Not otherwise, or one you swiped away would be
                // back each time the app is opened.
                val lost = afterRestart || !snoozeIsSet(context, s.alarmId)
                setClock(context, at, snoozeIntent(context, s.alarmId))
                if (lost && s.until > now) Notifications.snoozed(context, s.alarmId, s.label, s.until, s.challenge)
            }
        }
    }

    private fun setClock(context: Context, at: Long, pi: PendingIntent) {
        val manager = am(context) ?: return
        runCatching { manager.setAlarmClock(AlarmManager.AlarmClockInfo(at, showAlarms(context)), pi) }
            .onFailure {
                // Exact alarms turned off in Android's settings: the closest Android still allows.
                runCatching { manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi) }
            }
    }

    fun scheduleTimer(context: Context, timer: Timer) {
        val pi = ringIntent(context, AlarmReceiver.ACTION_TIMER, timer.id, REQ_TIMER + timer.id)
        val manager = am(context) ?: return
        if (!timer.running) {
            manager.cancel(pi)
            return
        }
        runCatching { manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timer.endAt, pi) }
            .onFailure { runCatching { manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timer.endAt, pi) } }
    }

    /** Saves the alarm and sets it. */
    fun save(context: Context, alarm: Alarm) {
        ClockStore.update(context) { d ->
            val list = if (d.alarms.any { it.id == alarm.id }) d.alarms.map { if (it.id == alarm.id) alarm else it } else d.alarms + alarm
            // A changed alarm replaces any snooze that was pending (and an alarm that rings again is no longer snoozed).
            d.copy(alarms = list.sortedWith(compareBy({ it.hour }, { it.minute })), snoozes = d.snoozes.filter { it.alarmId != alarm.id })
        }
        am(context)?.cancel(snoozeIntent(context, alarm.id))
        schedule(context, alarm)
    }

    fun delete(context: Context, alarmId: Int) {
        cancel(context, alarmId)
        ClockStore.update(context) { d -> d.copy(alarms = d.alarms.filter { it.id != alarmId }) }
    }

    /** After an alarm rang: a one-time alarm switches off, a repeating one is set for its next day. */
    fun afterRing(context: Context, alarmId: Int) {
        val d = ClockStore.load(context)
        val a = d.alarms.firstOrNull { it.id == alarmId } ?: return
        val updated = if (a.repeating) a.copy(skipUntil = 0L) else a.copy(enabled = false, date = null)
        save(context, updated)
    }

    /** The next alarm that will ring, for the clock screen. */
    fun nextAlarm(data: ClockData): Pair<Alarm, ZonedDateTime>? =
        data.alarms.filter { it.enabled }.mapNotNull { a -> a.next()?.let { a to it } }.minByOrNull { it.second }
}
