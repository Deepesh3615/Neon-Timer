package com.velocitytimer.app.viewmodel

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.velocitytimer.app.VelocityTimerApp
import com.velocitytimer.app.data.model.AppSettings
import com.velocitytimer.app.data.model.Solve
import com.velocitytimer.app.utils.HapticHelper
import com.velocitytimer.app.utils.ScrambleGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

// ── Timer state machine ───────────────────────────────────────
enum class TimerState {
    IDLE,         // no hands on pads
    ONE_HAND,     // exactly one pad held
    HOLDING,      // both pads held, countdown in progress
    READY,        // countdown elapsed — LEDs green, release to start
    RUNNING,      // timer counting
    STOPPED       // solve finished, showing result
}

data class TimerUiState(
    val timerState:  TimerState  = TimerState.IDLE,
    val displayMs:   Long        = 0L,
    val leftDown:    Boolean     = false,
    val rightDown:   Boolean     = false,
    val scramble:    String      = ScrambleGenerator.generate(),
    val lastSolveMs: Long?       = null,
    val settings:    AppSettings = AppSettings()
)

class TimerViewModel(application: Application) : AndroidViewModel(application) {

    private val app      = application as VelocityTimerApp
    private val solveRepo    = app.solveRepository
    private val settingsRepo = app.settingsRepository

    private val _ui = MutableStateFlow(TimerUiState())
    val uiState: StateFlow<TimerUiState> = _ui.asStateFlow()

    // High-resolution start timestamp using monotonic clock
    private var startNanos = 0L

    // Coroutine jobs
    private var timerJob: Job? = null   // ~120 fps display updater
    private var holdJob:  Job? = null   // hold-delay countdown

    // ── Lifecycle ─────────────────────────────────────────────
    init {
        viewModelScope.launch {
            settingsRepo.settingsFlow.collect { s ->
                _ui.update { it.copy(settings = s) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        holdJob?.cancel()
    }

    // ── Public pad events ────────────────────────────────────
    fun onLeftDown(down: Boolean) {
        _ui.update { it.copy(leftDown = down) }
        processPads()
    }

    fun onRightDown(down: Boolean) {
        _ui.update { it.copy(rightDown = down) }
        processPads()
    }

    // ── State machine ────────────────────────────────────────
    private fun processPads() {
        val s     = _ui.value
        val left  = s.leftDown
        val right = s.rightDown
        val both  = left && right
        val any   = left || right
        val cur   = s.timerState

        // ── RUNNING: any touch → STOP ────────────────────────
        if (cur == TimerState.RUNNING && any) {
            commitStop()
            return
        }

        // ── STOPPED: release all → IDLE ──────────────────────
        if (cur == TimerState.STOPPED) {
            if (!any) _ui.update { it.copy(timerState = TimerState.IDLE) }
            return
        }

        // ── Pre-start states ─────────────────────────────────
        if (cur in ARMABLE) {
            when {
                !any -> {
                    // Released everything
                    if (cur == TimerState.READY) {
                        // Both released after READY → GO!
                        launchTimer()
                    } else {
                        cancelHold()
                        _ui.update { it.copy(timerState = TimerState.IDLE) }
                    }
                }
                !both -> {
                    // Only one pad
                    cancelHold()
                    _ui.update { it.copy(timerState = TimerState.ONE_HAND) }
                }
                both && cur != TimerState.HOLDING && cur != TimerState.READY -> {
                    // Just pressed both → start hold countdown
                    cancelHold()
                    _ui.update { it.copy(timerState = TimerState.HOLDING) }
                    val holdMs = _ui.value.settings.holdMs.toLong()
                    holdJob = viewModelScope.launch {
                        delay(holdMs)
                        _ui.update { it.copy(timerState = TimerState.READY) }
                        if (_ui.value.settings.vibration) {
                            HapticHelper.ready(getApplication())
                        }
                    }
                }
                // both && already HOLDING or READY → no-op, wait for release
            }
        }
    }

    // ── Timer mechanics ──────────────────────────────────────
    private fun launchTimer() {
        startNanos = SystemClock.elapsedRealtimeNanos()
        _ui.update { it.copy(timerState = TimerState.RUNNING, displayMs = 0L) }

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            // Update display at ~120 fps for smooth live counter
            while (_ui.value.timerState == TimerState.RUNNING) {
                val elapsed = elapsedMs()
                _ui.update { it.copy(displayMs = elapsed) }
                delay(8L)
            }
        }
    }

    private fun commitStop() {
        val elapsed = elapsedMs()
        timerJob?.cancel()
        timerJob = null

        val scramble = _ui.value.scramble   // capture before state update
        _ui.update {
            it.copy(
                timerState  = TimerState.STOPPED,
                displayMs   = elapsed,
                lastSolveMs = elapsed,
                // Pre-generate next scramble so it's ready for the scramble screen
                scramble    = ScrambleGenerator.generate()
            )
        }

        // Persist solve
        viewModelScope.launch {
            solveRepo.addSolve(
                Solve(
                    id       = UUID.randomUUID().toString(),
                    scramble = scramble,
                    timeMs   = elapsed
                )
            )
        }

        // Haptic feedback
        if (_ui.value.settings.vibration) {
            HapticHelper.stop(getApplication())
        }
    }

    private fun cancelHold() {
        holdJob?.cancel()
        holdJob = null
    }

    private fun elapsedMs(): Long =
        (SystemClock.elapsedRealtimeNanos() - startNanos) / 1_000_000L

    companion object {
        private val ARMABLE = setOf(
            TimerState.IDLE,
            TimerState.ONE_HAND,
            TimerState.HOLDING,
            TimerState.READY
        )
    }
}
