package com.velocitytimer.app.utils

object TimeFormatter {

    /**
     * Formats a raw millisecond value into a Stackmat-style display string.
     *   0–59 s  →  "9.87"
     *  60+ s   →  "1:02.34"
     *  null    →  "--.--"
     */
    fun format(ms: Long?): String {
        if (ms == null || ms < 0L) return "--.--"
        val totalCs  = ms / 10L
        val cs       = totalCs % 100L
        val totalSec = totalCs / 100L
        val sec      = totalSec % 60L
        val min      = totalSec / 60L
        val csStr    = cs.toString().padStart(2, '0')
        return if (min > 0L) {
            val secStr = sec.toString().padStart(2, '0')
            "$min:$secStr.$csStr"
        } else {
            "$sec.$csStr"
        }
    }
}
