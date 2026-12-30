package com.hhst.youtubelite.player.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Zero-overhead sleep timer controller.
 * Runs a single cancellable coroutine only while a timer is active.
 */
class SleepTimerController(
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
    private val onExpire: () -> Unit,
) {
    sealed class Mode {
        data object Off : Mode()
        data class Minutes(val minutes: Int) : Mode()
        data object EndOfVideo : Mode()
    }

    private val _mode = MutableStateFlow<Mode>(Mode.Off)
    val mode: StateFlow<Mode> = _mode.asStateFlow()

    private val _remainingMs = MutableStateFlow<Long?>(null)
    val remainingMs: StateFlow<Long?> = _remainingMs.asStateFlow()

    private var timerJob: Job? = null

    fun setMinutes(minutes: Int) {
        if (minutes <= 0) {
            cancel()
            return
        }
        cancel()
        _mode.value = Mode.Minutes(minutes)
        var leftMs = minutes * 60_000L
        _remainingMs.value = leftMs
        timerJob = scope.launch {
            while (leftMs > 0L) {
                val step = minOf(1_000L, leftMs)
                delay(step)
                leftMs -= step
                _remainingMs.value = leftMs
            }
            cancel()
            onExpire()
        }
    }

    fun setEndOfVideo() {
        cancel()
        _mode.value = Mode.EndOfVideo
        _remainingMs.value = null
    }

    /** Called by the playback engine when the current video finishes. Returns true if playback should stop. */
    fun consumeEndOfVideo(): Boolean {
        if (_mode.value == Mode.EndOfVideo) {
            cancel()
            onExpire()
            return true
        }
        return false
    }

    fun cancel() {
        timerJob?.cancel()
        timerJob = null
        _mode.value = Mode.Off
        _remainingMs.value = null
    }

    companion object {
        val PRESET_MINUTES = listOf(15, 30, 45, 60)

        @Volatile
        var active: SleepTimerController? = null
    }
}
