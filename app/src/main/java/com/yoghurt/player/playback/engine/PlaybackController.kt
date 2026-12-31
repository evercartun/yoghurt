package com.yoghurt.player.playback.engine

import com.yoghurt.player.domain.model.Song
import kotlinx.coroutines.flow.StateFlow

enum class Repeat { OFF, ALL, ONE }

data class QueueItem(val index: Int, val song: Song)

data class PlayerState(
    val current: QueueItem? = null, val queue: List<QueueItem> = emptyList(),
    val isPlaying: Boolean = false, val positionMs: Long = 0,
    val shuffle: Boolean = false, val repeat: Repeat = Repeat.OFF, val error: String? = null
)

interface PlaybackController {
    val state: StateFlow<PlayerState>
    fun play(songs: List<Song>, start: Int)
    fun toggle()
    fun stop()
    fun next()
    fun previous()
    fun seekTo(ms: Long)
    fun jumpTo(index: Int)
    fun move(from: Int, to: Int)
    fun toggleShuffle()
    fun cycleRepeat()
}
