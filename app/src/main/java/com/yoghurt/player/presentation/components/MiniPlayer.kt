package com.yoghurt.player.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yoghurt.player.R
import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.presentation.theme.*

@Composable
fun MiniPlayer(song: Song, playing: Boolean, onToggle: () -> Unit, onNext: () -> Unit, onOpen: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(LocalPalette.current.miniPlayer)
            .clickable(onClickLabel = "Open player", onClick = onOpen).heightIn(min = 62.dp).padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Artwork(song)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(song.title, color = Cream, style = body(14, 18, FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(song.artist, color = Sage, style = body(11, 15, FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        IconButton(onToggle) {
            YoIcon(if (playing) R.drawable.ic_pause else R.drawable.ic_play, if (playing) "Pause" else "Play", Peach, 21.dp)
        }
        IconButton(onNext) { YoIcon(R.drawable.ic_skip_forward, "Next track", Cream, 21.dp) }
    }
}
