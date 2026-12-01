package com.tvunboxed.receiver

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

data class PlaybackState(
    val playing: Boolean = false,
    val type: String = "none",
    val title: String = "",
    val url: String = "",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val volume: Float = 1f,
    val image: ImageBitmap? = null,
    val error: String? = null,
)

class PlayerController(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val http = OkHttpClient()
    private var imageJob: Job? = null

    val player: ExoPlayer = ExoPlayer.Builder(appContext).build().apply {
        addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) = publish()
            override fun onPlaybackStateChanged(playbackState: Int) = publish()
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                _state.value = _state.value.copy(playing = false, error = error.message ?: "Playback error")
            }
        })
    }

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state

    fun play(url: String, type: String, title: String, positionMs: Long = 0L) {
        _state.value = _state.value.copy(error = null, title = title, url = url, type = type)
        if (type == "image") {
            playImage(url, title)
        } else {
            playMedia(url, title, positionMs)
        }
    }

    private fun playMedia(url: String, title: String, positionMs: Long) {
        imageJob?.cancel()
        _state.value = _state.value.copy(image = null, type = if (_state.value.type == "audio") "audio" else "video", title = title, url = url)
        player.stop()
        player.clearMediaItems()
        player.setMediaItem(MediaItem.fromUri(Uri.parse(url)))
        player.prepare()
        if (positionMs > 0) player.seekTo(positionMs)
        player.playWhenReady = true
        publish()
    }

    private fun playImage(url: String, title: String) {
        player.stop()
        player.clearMediaItems()
        imageJob?.cancel()
        imageJob = scope.launch {
            val bmp = withContext(Dispatchers.IO) {
                runCatching {
                    http.newCall(Request.Builder().url(url).build()).execute().use { res ->
                        if (!res.isSuccessful) error("HTTP ${res.code}")
                        val bytes = res.body?.bytes() ?: error("Empty image")
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                    }
                }.getOrNull()
            }
            _state.value = _state.value.copy(
                playing = bmp != null,
                type = "image",
                title = title,
                url = url,
                image = bmp,
                positionMs = 0L,
                durationMs = 0L,
                error = if (bmp == null) "Failed to load image" else null,
            )
        }
    }

    fun pause() {
        if (_state.value.type == "image") return
        player.pause()
        publish()
    }

    fun resume() {
        if (_state.value.type == "image") return
        player.play()
        publish()
    }

    fun stop() {
        imageJob?.cancel()
        player.stop()
        player.clearMediaItems()
        _state.value = PlaybackState(volume = player.volume)
    }

    fun seek(positionMs: Long) {
        if (_state.value.type == "image") return
        player.seekTo(positionMs.coerceAtLeast(0L))
        publish()
    }

    fun setVolume(volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        player.volume = v
        _state.value = _state.value.copy(volume = v)
    }

    fun publish() {
        val s = _state.value
        if (s.type == "image") return
        val dur = player.duration.let { if (it < 0) 0L else it }
        _state.value = s.copy(
            playing = player.isPlaying,
            positionMs = player.currentPosition.coerceAtLeast(0L),
            durationMs = dur,
            volume = player.volume,
            error = s.error,
        )
    }

    fun release() {
        imageJob?.cancel()
        player.release()
    }
}
