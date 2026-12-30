package com.yoghurt.player.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

data class MiniPlayerState(val title: String, val artist: String)

@Composable
fun MiniPlayer(state: MiniPlayerState, playing: Boolean, onToggle: () -> Unit, onOpen: () -> Unit) {
    ListItem(
        headlineContent = { Text(state.title, maxLines = 1) },
        supportingContent = { Text(state.artist, maxLines = 1) },
        trailingContent = { TextButton(onToggle) { Text(if (playing) "Pause" else "Play") } },
        modifier = Modifier.clickable(onClick = onOpen)
    )
}
