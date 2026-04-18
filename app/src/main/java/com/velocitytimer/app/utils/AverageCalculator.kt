package com.velocitytimer.app.utils

import com.velocitytimer.app.data.model.Solve

/**
 * WCA-compliant average calculator.
 * ao5 / ao12        — trim 1 best + 1 worst
 * ao25 / ao50 / ao100 — trim 5 % best + 5 % worst (min 1 each end)
 * DNF counts as the worst time; two or more DNFs → null (no result)
 */
object AverageCalculator {

    fun averageOf(solves: List<Solve>, n: Int): Long? {
        if (solves.size < n) return null
        val times  = solves.takeLast(n).map { it.effectiveTimeMs }
        val sorted = times.sorted()
        val trim   = if (n <= 12) 1 else maxOf(1, (n * 0.05).toInt())
        val middle = sorted.drop(trim).dropLast(trim)
        if (middle.any { it == Long.MAX_VALUE }) return null   // ≥1 DNF in middle → DNF avg
        return middle.sum() / middle.size
    }

    fun bestTime(solves: List<Solve>): Long? =
        solves.map { it.effectiveTimeMs }
              .filter { it != Long.MAX_VALUE }
              .minOrNull()

    fun sessionMean(solves: List<Solve>): Long? {
        val valid = solves.map { it.effectiveTimeMs }.filter { it != Long.MAX_VALUE }
        return if (valid.isEmpty()) null else valid.sum() / valid.size
    }
}
