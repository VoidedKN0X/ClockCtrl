package com.vknxworks.clockctrl

import android.content.Context
import com.vknxworks.clockctrl.data.Alarm
import com.vknxworks.clockctrl.data.lock.LockVault
import com.vknxworks.clockctrl.data.settings.SettingsRepository
import com.vknxworks.clockctrl.ui.lock.AppLock
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext

/** Manual dependency container; one per process, created once the phone is unlocked. */
class AppContainer(val context: Context) {
    /** Background work that outlives a screen. A failure there must never close the app. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main + CoroutineExceptionHandler { _, _ -> })

    val settings = SettingsRepository(context, appScope)

    /** Which tab to open (from a notification or another app). */
    val openTab = MutableStateFlow<Int?>(null)

    /** A new alarm another app asked for, to finish in the editor. */
    val newAlarm = MutableStateFlow<Alarm?>(null)

    /** The app lock's PIN and fingerprint key (the shared Ctrl series lock). */
    val vault = LockVault(context, "clockctrl")

    suspend fun enableLock(pin: String) {
        AppLock.markUnlocked()
        withContext(Dispatchers.Default) { vault.setUp(pin) }
    }

    /** After the PIN was confirmed. Nothing is sealed with the lock here. Throws, still on, when it can't or the app locked. */
    fun disableLock() = vault.turnOff()

    /**
     * The key behind the PIN can't be used any more and the fingerprint doesn't open the lock either. Unlike "Forgot
     * PIN?" everything stays: nothing here is encrypted with that key. The old lock stays until [pin] is saved, so cut
     * off before that, this can be done again.
     */
    suspend fun replaceLostLock(pin: String): Unit = withContext(Dispatchers.Default) { vault.setUp(pin) }

    /**
     * "Forgot PIN?": the PIN can't be recovered. Your alarms keep ringing (a reset must never make you oversleep);
     * ClockCtrl's app settings are reset and the lock turned off.
     * False: something couldn't be deleted or saved, and the lock stays on; it can be done again.
     */
    suspend fun forgetEverything(): Boolean {
        // The lock last; when that can't be saved it stays on.
        try {
            settings.safe.wipe()
            vault.disable()
        } catch (_: java.io.IOException) {
            return false
        }
        AppLock.markUnlocked()
        return true
    }

    fun onLocked() {
        vault.close()
    }

    fun onUnlocked() {
        AppLock.markUnlocked()
    }

    init {
        AppLock.onLocked = { onLocked() }
    }
}

val Context.container: AppContainer
    get() = (applicationContext as ClockCtrlApp).container
