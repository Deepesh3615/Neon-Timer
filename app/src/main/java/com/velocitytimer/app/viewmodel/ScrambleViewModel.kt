package com.velocitytimer.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.velocitytimer.app.VelocityTimerApp
import com.velocitytimer.app.data.model.Solve
import com.velocitytimer.app.utils.AverageCalculator
import com.velocitytimer.app.utils.ScrambleGenerator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ScrambleUiState(
    val scramble:     String      = ScrambleGenerator.generate(),
    val solves:       List<Solve> = emptyList(),
    val lastMs:       Long?       = null,
    val bestMs:       Long?       = null,
    val ao5Ms:        Long?       = null,
    val ao12Ms:       Long?       = null,
    val ao25Ms:       Long?       = null,
    val ao50Ms:       Long?       = null,
    val ao100Ms:      Long?       = null,
    val meanMs:       Long?       = null,
    val totalSolves:  Int         = 0
)

class ScrambleViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as VelocityTimerApp).solveRepository

    // Mutable scramble — regenerated on demand
    private val _scramble = MutableStateFlow(ScrambleGenerator.generate())

    val uiState: StateFlow<ScrambleUiState> = combine(
        repo.getAllSolvesFlow(),
        _scramble
    ) { solves, scramble ->
        ScrambleUiState(
            scramble    = scramble,
            solves      = solves,
            lastMs      = solves.lastOrNull()?.effectiveTimeMs?.let { if (it == Long.MAX_VALUE) null else it },
            bestMs      = AverageCalculator.bestTime(solves),
            ao5Ms       = AverageCalculator.averageOf(solves, 5),
            ao12Ms      = AverageCalculator.averageOf(solves, 12),
            ao25Ms      = AverageCalculator.averageOf(solves, 25),
            ao50Ms      = AverageCalculator.averageOf(solves, 50),
            ao100Ms     = AverageCalculator.averageOf(solves, 100),
            meanMs      = AverageCalculator.sessionMean(solves),
            totalSolves = solves.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ScrambleUiState()
    )

    fun newScramble() {
        _scramble.value = ScrambleGenerator.generate()
    }

    fun clearSolves() {
        viewModelScope.launch { repo.clearAll() }
    }
}
