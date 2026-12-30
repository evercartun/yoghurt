package com.yoghurt.player.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yoghurt.player.playback.engine.PlaybackController
import com.yoghurt.player.presentation.components.*
import com.yoghurt.player.presentation.theme.Spacing

@Composable
fun NowPlayingScreen(player: PlaybackController, onOpenQueue: () -> Unit) {
    val state by player.state.collectAsStateWithLifecycle()
    val song = state.current?.song ?: return MessageState("Now Playing", "Nothing is playing.")
    val openMenu = LocalSongMenu.current
    var drag by remember(song.id) { mutableStateOf<Float?>(null) }
    val position = drag ?: state.positionMs.toFloat()
    Column(Modifier.fillMaxSize().padding(Spacing.large), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Artwork(song, 240.dp) }
        Text(song.title, style = MaterialTheme.typography.titleLarge, maxLines = 2)
        Text(song.artist, maxLines = 1)
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Slider(
            value = position, onValueChange = { drag = it },
            onValueChangeFinished = { drag?.let { player.seekTo(it.toLong()) }; drag = null },
            valueRange = 0f..song.durationMs.coerceAtLeast(1).toFloat()
        )
        Text("${time(position.toLong())} / ${time(song.durationMs)}")
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
            TextButton(player::previous) { Text("Previous") }
            PrimaryButton(if (state.isPlaying) "Pause" else "Play", player::toggle)
            TextButton(player::next) { Text("Next") }
        }
        Row {
            TextButton(player::toggleShuffle) { Text(if (state.shuffle) "Shuffle: on" else "Shuffle: off") }
            TextButton(player::cycleRepeat) { Text("Repeat: ${state.repeat.name.lowercase()}") }
        }
        Row {
            TextButton(player::stop) { Text("Stop") }
            TextButton(onOpenQueue) { Text("Queue") }
            TextButton({ openMenu(song) }) { Text("Favourite / add") }
        }
    }
}

@Composable
fun QueueScreen(player: PlaybackController) {
    val state by player.state.collectAsStateWithLifecycle()
    if (state.queue.isEmpty()) return MessageState("Queue", "The queue is empty.")
    LazyColumn {
        items(state.queue, key = { it.index }) { item ->
            ListItem(
                headlineContent = { Text(item.song.title, maxLines = 1) },
                supportingContent = { Text(item.song.artist, maxLines = 1) },
                trailingContent = { if (item.index == state.current?.index) Text("▶") },
                modifier = Modifier.clickable { player.jumpTo(item.index) }
            )
        }
    }
}
