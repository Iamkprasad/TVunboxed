package com.tvunboxed.app.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tvunboxed.app.MainViewModel
import com.tvunboxed.app.core.Capability

@Composable
fun MirrorScreen(vm: MainViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    var interval by remember { mutableFloatStateOf(1000f) }
    var touchback by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(false) }

    DisposableEffect(Unit) { onDispose { vm.stopFrameLoop() } }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionCard("TV screen on phone") {
            Text(
                "Endpoint: /remote/screencapture · ${state.capabilities.status(Capability.TV_SCREEN_CAPTURE)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val frame = state.tvFrame
            if (frame != null) {
                val bitmap = remember(frame) {
                    BitmapFactory.decodeByteArray(frame, 0, frame.size)?.asImageBitmap()
                }
                if (bitmap != null) {
                    Box(
                        Modifier.fillMaxWidth().heightIn(max = 420.dp)
                            .pointerInput(touchback) {
                                detectTapGestures { offset ->
                                    if (touchback) {
                                        vm.touchAt(
                                            offset.x / size.width * 1000f,
                                            offset.y / size.height * 1000f,
                                            mirror = true
                                        )
                                    }
                                }
                            }
                    ) {
                        Image(bitmap, contentDescription = "TV screen", contentScale = ContentScale.Fit)
                    }
                } else {
                    Text("Frame could not be decoded.", color = MaterialTheme.colorScheme.error)
                }
            } else {
                Text(
                    "No frame yet. On this firmware /remote/screencapture returns 404 — live TV view is unavailable.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.captureFrame() }) { Text("Refresh") }
                OutlinedButton(onClick = {
                    running = !running
                    if (running) vm.startFrameLoop() else vm.stopFrameLoop()
                }) { Text(if (running) "Stop live" else "Start live") }
                FilterChip(
                    selected = touchback,
                    onClick = { touchback = !touchback },
                    label = { Text(if (touchback) "Touchback on" else "Touchback off") }
                )
            }
            Slider(
                value = interval,
                onValueChange = { interval = it },
                valueRange = 300f..5000f,
                onValueChangeFinished = {
                    vm.setFrameInterval(interval.toLong())
                    if (running) vm.startFrameLoop()
                }
            )
            Text("Refresh every ${interval.toInt()} ms", style = MaterialTheme.typography.bodySmall)
        }

        SectionCard("Phone screen on TV") {
            Text(
                "Not available on this TV. Mirroring your phone needs a TV-side receiver app (MediaProjection + WebRTC); this control channel cannot push frames. Cast a link or a file instead — both are one tap away in Watch and Files.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "Receiver status: ${state.capabilities.status(Capability.OPTIONAL_RECEIVER)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        SectionCard("Camera & presentation") {
            Text(
                "Planned after TV view is verified on this TV. Nothing is enabled here yet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
