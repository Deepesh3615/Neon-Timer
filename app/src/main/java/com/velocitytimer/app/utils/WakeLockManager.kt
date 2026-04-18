package com.velocitytimer.app.utils

import android.content.Context
import android.os.PowerManager
import java.lang.ref.WeakReference

/**
 * Thin wrapper around Android [PowerManager.WakeLock].
 * Replaces the browser Wake Lock API used in the original web app.
 *
 * Usage:
 *   val wl = WakeLockManager(context)
 *   wl.acquire()   // keep screen on
 *   wl.release()   // allow screen to dim
 */
class WakeLockManager(context: Context) {

    private val pm = context.applicationContext
        .getSystemService(Context.POWER_SERVICE) as PowerManager

    private val wakeLock: PowerManager.WakeLock = pm.newWakeLock(
        PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ON_AFTER_RELEASE,
        "VelocityTimer:TimerWakeLock"
    ).apply { setReferenceCounted(false) }

    fun acquire() {
        if (!wakeLock.isHeld) wakeLock.acquire(10 * 60 * 1000L /* 10 min max */)
    }

    fun release() {
        if (wakeLock.isHeld) wakeLock.release()
    }

    fun setEnabled(enabled: Boolean) = if (enabled) acquire() else release()
}
