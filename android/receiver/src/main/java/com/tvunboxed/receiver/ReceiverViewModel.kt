package com.tvunboxed.receiver

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.StateFlow

data class ReceiverUiState(
    val ip: String = "unknown",
    val port: Int = 8765,
    val running: Boolean = false,
    val statusLine: String = "Starting receiver...",
)

class ReceiverViewModel(app: Application) : AndroidViewModel(app) {
    val player: PlayerController
        get() = ReceiverRuntime.player
    val ui: StateFlow<ReceiverUiState>
        get() = ReceiverRuntime.ui

    init {
        ReceiverRuntime.ensureStarted(app)
    }

    fun refreshIp() = ReceiverRuntime.refreshIp()
}
