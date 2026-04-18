package com.velocitytimer.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Penalty { NONE, PLUS_2, DNF }

@Entity(tableName = "solves")
data class Solve(
    @PrimaryKey
    val id: String,
    val userId: String      = "local",
    val scramble: String,
    val timeMs: Long,
    val penalty: Penalty    = Penalty.NONE,
    val sessionName: String = "default",
    val createdAt: Long     = System.currentTimeMillis()
) {
    /** Effective time used in average calculations (DNF = Long.MAX_VALUE). */
    val effectiveTimeMs: Long
        get() = when (penalty) {
            Penalty.PLUS_2 -> timeMs + 2_000L
            Penalty.DNF    -> Long.MAX_VALUE
            Penalty.NONE   -> timeMs
        }
}
