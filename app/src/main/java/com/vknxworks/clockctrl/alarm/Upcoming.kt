package com.vknxworks.clockctrl.alarm

import android.content.Context
import com.vknxworks.clockctrl.data.ClockStore

/** When the "upcoming alarm" notice of an alarm shows. Plain arithmetic, so it can be tested. */
object UpcomingMath {
    /** The choices in Settings, in minutes (0: no notice). */
    val CHOICES = listOf(0, 30, 60, 120)

    /**
     * When to show the notice for a ring at [ringAt] (epoch ms): [minutes] before it, or right away when that moment
     * has passed already (an alarm set for half an hour from now). Null: no notice (turned off, or it has rung).
     */
    fun noticeAt(ringAt: Long, minutes: Int, now: Long): Long? {
        if (minutes <= 0 || now >= ringAt) return null
        return (ringAt - minutes * 60_000L).coerceAtLeast(now)
    }

    /** Whether the notice is due at [now]: within [minutes] before the ring (a minute of slack for an early trigger). */
    fun due(ringAt: Long, minutes: Int, now: Long): Boolean =
        minutes > 0 && now < ringAt && ringAt - now <= minutes * 60_000L + 60_000L
}

/**
 * A quiet notification some time before an alarm rings, with a button to skip that ring: for the morning you're
 * up before your alarm. It's set with an ordinary (not waking) trigger, so it costs no battery: a sleeping phone
 * shows it when it next wakes.
 */
object Upcoming {
    /** Which ring each alarm's notice was shown for, so one you swiped away doesn't come back. */
    private fun shown(context: Context) =
        context.applicationContext.createDeviceProtectedStorageContext().getSharedPreferences("upcoming_shown", Context.MODE_PRIVATE)

    /** The trigger fired: show the notice if that alarm still rings soon. */
    fun begin(context: Context, alarmId: Int) {
        val data = ClockStore.load(context)
        val alarm = data.alarms.firstOrNull { it.id == alarmId } ?: return
        if (!alarm.enabled) return
        val ringAt = alarm.next()?.toInstant()?.toEpochMilli() ?: return
        if (!UpcomingMath.due(ringAt, data.upcomingMinutes, System.currentTimeMillis())) return
        val prefs = shown(context)
        if (prefs.getLong(alarmId.toString(), 0L) == ringAt) return
        prefs.edit().putLong(alarmId.toString(), ringAt).apply()
        Notifications.upcoming(context, alarm, ringAt)
    }

    /** The alarm changed: a notice for another ring than [ringAt] (null: no ring at all) goes away. */
    fun sync(context: Context, alarmId: Int, ringAt: Long?) {
        val prefs = shown(context)
        val was = prefs.getLong(alarmId.toString(), 0L)
        if (was == 0L || was == ringAt) return
        prefs.edit().remove(alarmId.toString()).apply()
        Notifications.cancelUpcoming(context, alarmId)
    }

    /** The ring (or its sunrise) has started: the notice has done its work, and stays away for this ring. */
    fun end(context: Context, alarmId: Int) = Notifications.cancelUpcoming(context, alarmId)

    /** After a restart of the phone every notification is gone: they may show again. */
    fun forgetShown(context: Context) {
        shown(context).edit().clear().apply()
    }
}
