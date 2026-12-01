package com.tvunboxed.receiver

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import java.net.Inet4Address
import java.net.NetworkInterface

object ReceiverRuntime {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var appContext: Context? = null
    private var server: ReceiverServer? = null

    lateinit var player: PlayerController
        private set

    private val _ui = MutableStateFlow(ReceiverUiState())
    val ui: StateFlow<ReceiverUiState> = _ui

    fun ensureStarted(context: Context) {
        val app = context.applicationContext
        if (appContext != null) {
            _ui.value = _ui.value.copy(ip = localIp())
            return
        }
        appContext = app
        player = PlayerController(app)
        _ui.value = ReceiverUiState(ip = localIp(), port = 8765, statusLine = "Starting receiver...")
        startServer()
    }

    private val api = object : ReceiverApi {
        override fun status(): JSONObject = runBlocking(Dispatchers.Main.immediate) {
            player.publish()
            val s = player.state.value
            JSONObject()
                .put("ok", true)
                .put("name", "TVunboxed Receiver")
                .put("version", BuildConfig.VERSION_NAME)
                .put("playing", s.playing)
                .put("type", s.type)
                .put("title", s.title)
                .put("url", s.url)
                .put("positionMs", s.positionMs)
                .put("durationMs", s.durationMs)
                .put("volume", s.volume.toDouble())
                .put("error", s.error ?: JSONObject.NULL)
        }

        override fun play(url: String, type: String, title: String, positionMs: Long): JSONObject =
            runBlocking(Dispatchers.Main.immediate) { player.play(url, type, title, positionMs); ok() }

        override fun pause(): JSONObject = runBlocking(Dispatchers.Main.immediate) { player.pause(); ok() }
        override fun resume(): JSONObject = runBlocking(Dispatchers.Main.immediate) { player.resume(); ok() }
        override fun stop(): JSONObject = runBlocking(Dispatchers.Main.immediate) { player.stop(); ok() }
        override fun seek(positionMs: Long): JSONObject = runBlocking(Dispatchers.Main.immediate) { player.seek(positionMs); ok() }
    }

    private fun startServer() {
        if (server != null) return
        val port = _ui.value.port
        scope.launch(Dispatchers.IO) {
            try {
                val srv = ReceiverServer(port, api)
                srv.start()
                server = srv
                val ip = localIp()
                _ui.value = _ui.value.copy(running = true, ip = ip, statusLine = "Receiver ready on $ip:$port")
            } catch (e: Exception) {
                _ui.value = _ui.value.copy(running = false, statusLine = "Server error: ${e.message}")
            }
        }
    }

    fun refreshIp() {
        _ui.value = _ui.value.copy(ip = localIp())
    }

    private fun ok() = JSONObject().put("ok", true)

    fun localIp(): String {
        return try {
            NetworkInterface.getNetworkInterfaces().toList().flatMap { it.inetAddresses.toList() }
                .firstOrNull { it is Inet4Address && !it.isLoopbackAddress }?.hostAddress ?: "unknown"
        } catch (_: Exception) {
            "unknown"
        }
    }
}
