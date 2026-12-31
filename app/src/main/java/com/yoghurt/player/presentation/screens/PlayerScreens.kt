package com.yoghurt.player.presentation.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yoghurt.player.R
import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.domain.usecase.moved
import com.yoghurt.player.domain.usecase.waveBars
import com.yoghurt.player.playback.engine.*
import com.yoghurt.player.presentation.components.*
import com.yoghurt.player.presentation.theme.*
import kotlinx.coroutines.launch

/** Seek bar drawn as a waveform. Tap or drag to move. [progress] runs from 0 to 1. */
@Composable
private fun WaveSeekBar(songId: Long, progress: Float, onSeeking: (Float) -> Unit, onSeek: (Float) -> Unit) {
    val bars = remember(songId) { waveBars(songId) }
    val seeking by rememberUpdatedState(onSeeking)
    val seek by rememberUpdatedState(onSeek)
    Canvas(
        Modifier.fillMaxWidth().height(36.dp)
            .semantics {
                contentDescription = "Playback position"
                progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f)
                setProgress { seek(it.coerceIn(0f, 1f)); true }
            }
            .pointerInput(songId) { detectTapGestures { seek((it.x / size.width).coerceIn(0f, 1f)) } }
            .pointerInput(songId) {
                var at = 0f
                detectHorizontalDragGestures(
                    onDragStart = { at = (it.x / size.width).coerceIn(0f, 1f); seeking(at) },
                    onDragEnd = { seek(at) },
                    onDragCancel = { seek(at) }
                ) { change, _ -> at = (change.position.x / size.width).coerceIn(0f, 1f); seeking(at) }
            }
    ) {
        val step = size.width / bars.size
        bars.forEachIndexed { i, h ->
            val height = h.dp.toPx()
            drawRoundRect(
                if ((i + 0.5f) / bars.size <= progress) Peach else WaveIdle,
                topLeft = Offset(i * step, (size.height - height) / 2), size = Size(2.dp.toPx(), height),
                cornerRadius = CornerRadius(2.dp.toPx())
            )
        }
    }
}

@Composable
private fun OutputButton() {
    val context = LocalContext.current
    Row(
        Modifier.clickable { runCatching { context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS)) } }
            .heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        YoIcon(R.drawable.ic_headphones, null, Sage, 17.dp)
        Spacer(Modifier.width(7.dp))
        Text("This device", color = Sage, style = body(12, 16, FontWeight.SemiBold))
    }
}

@Composable
fun NowPlayingScreen(player: PlaybackController, onBack: () -> Unit, onOpenQueue: () -> Unit) {
    val state by player.state.collectAsStateWithLifecycle()
    val song = state.current?.song
    if (song == null) {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            CircleButton(R.drawable.ic_chevron_down, "Close player", onBack, ForestChip, Cream)
            Text("Nothing is playing.", Modifier.padding(top = 24.dp), color = Cream)
        }
        return
    }
    val openMenu = LocalSongMenu.current
    val repo = userRepository()
    val scope = rememberCoroutineScope()
    val data by userData()
    val liked = song.id in data.favourites
    var drag by remember(song.id) { mutableStateOf<Float?>(null) }
    var options by remember { mutableStateOf(false) }
    val duration = song.durationMs.coerceAtLeast(1)
    val progress = drag ?: (state.positionMs.toFloat() / duration).coerceIn(0f, 1f)
    val next = state.queue.getOrNull(state.queue.indexOfFirst { it.index == state.current?.index } + 1)

    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleButton(R.drawable.ic_chevron_down, "Close player", onBack, ForestChip, Cream, 42.dp)
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Overline("NOW PLAYING", Peach)
                Text("From your library", color = Sage, style = body(12, 17, FontWeight.Medium))
            }
            Box {
                CircleButton(R.drawable.ic_ellipsis, "Playback options", { options = true }, ForestChip, Cream, 42.dp)
                DropdownMenu(options, { options = false }) {
                    DropdownMenuItem({ Text("Add to playlist") }, { options = false; openMenu(song) })
                    DropdownMenuItem({ Text("Stop playback") }, { options = false; player.stop() })
                }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
            Cover(song, Modifier.aspectRatio(1f), 22.dp)
        }
        Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(song.title, color = Cream, style = display(39, 47, -0.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.artist, color = Sage, style = body(15, 20, FontWeight.Medium), maxLines = 1)
            }
            Spacer(Modifier.width(8.dp))
            CircleButton(
                if (liked) R.drawable.ic_heart_filled else R.drawable.ic_heart,
                if (liked) "Remove from favourites" else "Add to favourites",
                { scope.launch { repo.setFavourite(song.id, !liked) } },
                ForestChip, if (liked) Peach else Cream, 46.dp, 23.dp
            )
        }
        state.error?.let { Text(it, color = Peach) }
        Spacer(Modifier.height(10.dp))
        WaveSeekBar(song.id, progress, { drag = it }) { player.seekTo((it * duration).toLong()); drag = null }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(time((progress * duration).toLong()), color = Sage, style = body(11, 15, FontWeight.Medium))
            Text(time(song.durationMs), color = Sage, style = body(11, 15, FontWeight.Medium))
        }
        Row(
            Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(player::toggleShuffle) {
                YoIcon(R.drawable.ic_shuffle, if (state.shuffle) "Shuffle on" else "Shuffle off",
                    if (state.shuffle) Peach else Sage, 21.dp)
            }
            IconButton(player::previous) { YoIcon(R.drawable.ic_skip_back, "Previous track", Cream, 25.dp) }
            CircleButton(
                if (state.isPlaying) R.drawable.ic_pause else R.drawable.ic_play,
                if (state.isPlaying) "Pause" else "Play", player::toggle, Peach, OnPeach, 72.dp, 32.dp
            )
            IconButton(player::next) { YoIcon(R.drawable.ic_skip_forward, "Next track", Cream, 25.dp) }
            IconButton(player::cycleRepeat) {
                YoIcon(if (state.repeat == Repeat.ONE) R.drawable.ic_repeat_1 else R.drawable.ic_repeat,
                    "Repeat ${state.repeat.name.lowercase()}", if (state.repeat == Repeat.OFF) Sage else Peach)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OutputButton()
            Row(Modifier.clickable(onClick = onOpenQueue).heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically) {
                YoIcon(R.drawable.ic_list_video, null, Sage, 18.dp)
                Spacer(Modifier.width(7.dp))
                Text("Queue", color = Sage, style = body(12, 16, FontWeight.SemiBold))
            }
        }
        if (next != null) Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(ForestChip)
                .clickable(onClick = onOpenQueue).heightIn(min = 62.dp).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Artwork(next.song, 42.dp, 8.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Overline("UP NEXT", Peach)
                Text("${next.song.title} · ${next.song.artist}", color = Cream,
                    style = body(13, 17, FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            YoIcon(R.drawable.ic_arrow_right, "Show queue", Cream, 18.dp)
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun QueueRow(song: Song, modifier: Modifier, onClick: () -> Unit, trailing: @Composable () -> Unit = {}) {
    Row(modifier.fillMaxWidth().clickable(onClick = onClick).height(60.dp), verticalAlignment = Alignment.CenterVertically) {
        Artwork(song)
        Spacer(Modifier.width(12.dp))
        TitleDetail(song.title, song.artist, Modifier.weight(1f), Cream, Sage)
        trailing()
    }
}

@Composable
fun QueueScreen(player: PlaybackController, onBack: () -> Unit) {
    val state by player.state.collectAsStateWithLifecycle()
    val at = state.queue.indexOfFirst { it.index == state.current?.index }
    val upcoming = state.queue.drop(at + 1)
    var order by remember(upcoming) { mutableStateOf(upcoming) }
    var dragged by remember { mutableStateOf<Long?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }
    val rowHeight = with(LocalDensity.current) { 60.dp.toPx() }

    // Gesture handlers live longer than one frame, so they must read the newest values.
    val drop by rememberUpdatedState { id: Long ->
        val from = upcoming.find { it.song.id == id }
        val position = order.indexOfFirst { it.song.id == id }
        val target = upcoming.getOrNull(position)
        if (from != null && target != null && from.index != target.index) player.move(from.index, target.index)
        dragged = null
        offset = 0f
    }
    val pull by rememberUpdatedState { id: Long, dy: Float ->
        offset += dy
        val i = order.indexOfFirst { it.song.id == id }
        if (offset > rowHeight / 2 && i >= 0 && i < order.lastIndex) { order = moved(order, i, i + 1); offset -= rowHeight }
        else if (offset < -rowHeight / 2 && i > 0) { order = moved(order, i, i - 1); offset += rowHeight }
        Unit
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        ScreenHeader("PLAYBACK", "Queue", "What plays now and next.", onBack, Peach, Cream, Sage, ForestChip)
        LazyColumn(Modifier.weight(1f)) {
            state.current?.song?.let { song ->
                item(key = "now") {
                    Overline("NOW PLAYING", Peach)
                    QueueRow(song, Modifier.padding(vertical = 8.dp).clip(RoundedCornerShape(16.dp))
                        .background(ForestChip).padding(horizontal = 10.dp), player::toggle) {
                        CircleButton(if (state.isPlaying) R.drawable.ic_pause else R.drawable.ic_play,
                            if (state.isPlaying) "Pause" else "Play", player::toggle, Peach, OnPeach, 42.dp, 18.dp)
                    }
                }
            }
            item(key = "next") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Up next", Modifier.weight(1f), Cream, style = display(28, 36))
                    Text("${order.size} tracks", color = Sage, style = body(12, 16))
                }
                if (state.queue.isEmpty()) Text("The queue is empty.", color = Sage)
            }
            items(order, key = { it.song.id }) { item ->
                val id = item.song.id
                QueueRow(item.song, Modifier, { player.jumpTo(item.index) }) {
                    if (!state.shuffle) Box(
                        Modifier.size(44.dp).pointerInput(id) {
                            detectDragGestures(
                                onDragStart = { dragged = id; offset = 0f },
                                onDragEnd = { drop(id) },
                                onDragCancel = { drop(id) }
                            ) { change, amount -> change.consume(); pull(id, amount.y) }
                        },
                        Alignment.Center
                    ) { YoIcon(R.drawable.ic_equal, "Drag to reorder ${item.song.title}", if (dragged == id) Peach else Sage, 18.dp) }
                }
                HairLine(ForestChip)
            }
            item(key = "hint") {
                Text(if (state.shuffle) "Turn shuffle off to change the order" else "Drag tracks to change the order",
                    Modifier.padding(vertical = 10.dp), Sage, style = body(11, 15))
            }
            if (at > 0) {
                item(key = "earlier") { Overline("EARLIER IN THE QUEUE", Peach) }
                items(state.queue.take(at), key = { it.song.id }) { item ->
                    QueueRow(item.song, Modifier, { player.jumpTo(item.index) })
                }
            }
        }
        Row(
            Modifier.padding(vertical = 12.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(ForestChip).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
        ) {
            OutputButton()
            Row(Modifier.clickable(onClick = player::toggleShuffle).heightIn(min = 52.dp),
                verticalAlignment = Alignment.CenterVertically) {
                YoIcon(R.drawable.ic_shuffle, null, if (state.shuffle) Peach else Sage, 18.dp)
                Spacer(Modifier.width(7.dp))
                Text(if (state.shuffle) "Shuffle on" else "Shuffle off", color = Sage, style = body(12, 16, FontWeight.SemiBold))
            }
        }
    }
}
