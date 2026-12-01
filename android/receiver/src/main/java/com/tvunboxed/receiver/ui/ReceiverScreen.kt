package com.tvunboxed.receiver.ui

import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.ui.PlayerView
import com.tvunboxed.receiver.ReceiverViewModel
import kotlinx.coroutines.delay

@Composable
fun ReceiverApp(vm: ReceiverViewModel) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val playback by vm.player.state.collectAsStateWithLifecycle()

    LaunchedEffect(playback.playing, playback.type) {
        while (playback.playing && playback.type != "image") {
            vm.player.publish()
            delay(1000)
        }
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF101418)) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().background(Color(0xFF18222D)).padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("TVunboxed Receiver", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(ui.statusLine, fontSize = 16.sp, color = Color(0xFFB7C4D0))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("IP ${ui.ip}", fontSize = 20.sp, color = Color(0xFF7FD1AE))
                        Text("Port ${ui.port}", fontSize = 16.sp, color = Color(0xFFB7C4D0))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.Black), contentAlignment = Alignment.Center) {
                    when {
                        playback.type == "image" && playback.image != null -> {
                            Image(
                                bitmap = playback.image!!,
                                contentDescription = playback.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit,
                            )
                        }
                        playback.type == "video" || playback.type == "audio" -> {
                            AndroidView(
                                factory = { ctx ->
                                    PlayerView(ctx).apply {
                                        player = vm.player.player
                                        useController = true
                                        layoutParams = ViewGroup.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxSize(),
                                update = { it.player = vm.player.player },
                            )
                            if (playback.type == "audio") {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Audio playing", fontSize = 28.sp, color = Color.White)
                                }
                            }
                        }
                        else -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Ready for media", fontSize = 32.sp, color = Color.White)
                                Text("Send video, image, or audio from TVunboxed on your phone.", fontSize = 18.sp, color = Color(0xFFB7C4D0))
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().background(Color(0xFF18222D)).padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        if (playback.title.isNotBlank()) playback.title else playback.type,
                        fontSize = 16.sp,
                        color = Color.White,
                        modifier = Modifier.weight(1f),
                    )
                    val pos = playback.positionMs / 1000
                    val dur = playback.durationMs / 1000
                    Text(
                        if (playback.type == "image") "image" else "${pos}s / ${dur}s",
                        fontSize = 16.sp,
                        color = Color(0xFFB7C4D0),
                    )
                }
                playback.error?.let {
                    Text(it, color = Color(0xFFFF8A80), modifier = Modifier.fillMaxWidth().background(Color(0xFF2A1515)).padding(12.dp))
                }
            }
        }
    }
}
