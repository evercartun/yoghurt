package com.yoghurt.player.playback.engine

import android.content.ComponentName
import android.content.ContentUris
import android.content.Context
import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import com.yoghurt.player.playback.service.PlaybackService
import com.yoghurt.player.domain.model.Song
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/** Main thread only. Talks to the player that lives in PlaybackService. */
class ExoPlaybackController(context: Context) : PlaybackController {
    private var player: Player? = null
    private var pending: (Player.() -> Unit)? = null
    private var known = emptyMap<String, Song>()
    private val _state = MutableStateFlow(PlayerState())
    override val state = _state.asStateFlow()

    init {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            runCatching { future.get() }.onSuccess { controller ->
                player = controller
                controller.addListener(object : Player.Listener {
                    override fun onEvents(player: Player, events: Player.Events) = publish()
                })
                pending?.invoke(controller)
                pending = null
                publish()
            }.onFailure { _state.update { it.copy(error = "Could not start the player") } }
        }, MoreExecutors.directExecutor())
        MainScope().launch {
            while (true) {
                player?.let { p -> if (p.isPlaying) _state.update { it.copy(positionMs = p.currentPosition) } }
                delay(500)
            }
        }
    }

    private fun withPlayer(action: Player.() -> Unit) {
        player?.action() ?: run { pending = action }
    }

    private fun songOf(item: MediaItem) = known[item.mediaId] ?: Song(
        item.mediaId.toLong(), item.mediaMetadata.title?.toString().orEmpty(),
        item.mediaMetadata.artist?.toString().orEmpty(), item.mediaMetadata.albumTitle?.toString().orEmpty(),
        item.mediaMetadata.artworkUri?.lastPathSegment?.toLongOrNull() ?: 0, 0, 0, 0, ""
    )

    private fun publish() {
        val player = player ?: return
        val timeline = player.currentTimeline
        val shuffle = player.shuffleModeEnabled
        val queue = mutableListOf<QueueItem>()
        var i = if (timeline.isEmpty) C.INDEX_UNSET else timeline.getFirstWindowIndex(shuffle)
        while (i != C.INDEX_UNSET) {
            queue += QueueItem(i, songOf(player.getMediaItemAt(i)))
            i = timeline.getNextWindowIndex(i, Player.REPEAT_MODE_OFF, shuffle)
        }
        val error: PlaybackException? = player.playerError
        _state.value = PlayerState(
            current = queue.find { it.index == player.currentMediaItemIndex }?.let {
                // After the app restarts, the length is only known by the player.
                if (it.song.durationMs > 0) it
                else it.copy(song = it.song.copy(durationMs = player.duration.coerceAtLeast(0)))
            },
            queue = queue,
            isPlaying = player.isPlaying,
            positionMs = player.currentPosition,
            shuffle = shuffle,
            repeat = when (player.repeatMode) {
                Player.REPEAT_MODE_ALL -> Repeat.ALL
                Player.REPEAT_MODE_ONE -> Repeat.ONE
                else -> Repeat.OFF
            },
            error = error?.let { "Could not play this file" }
        )
    }

    override fun play(songs: List<Song>, start: Int) {
        known = songs.associateBy { it.id.toString() }
        val items = songs.map {
            MediaItem.Builder().setMediaId(it.id.toString())
                .setMediaMetadata(MediaMetadata.Builder().setTitle(it.title).setArtist(it.artist)
                    .setAlbumTitle(it.album)
                    .setArtworkUri(ContentUris.withAppendedId(
                        Uri.parse("content://media/external/audio/albumart"), it.albumId))
                    .build())
                .build()
        }
        withPlayer { setMediaItems(items, start, 0); prepare(); play() }
    }

    private fun Player.togglePlayback() {
        if (isPlaying) return pause()
        if (playbackState == Player.STATE_IDLE) prepare()
        if (playbackState == Player.STATE_ENDED) seekToDefaultPosition()
        play()
    }

    override fun toggle() = withPlayer { togglePlayback() }
    override fun stop() = withPlayer { pause(); stop(); seekTo(0) }
    override fun next() = withPlayer { seekToNext() }
    override fun previous() = withPlayer { seekToPrevious() }
    override fun seekTo(ms: Long) = withPlayer { seekTo(ms) }
    override fun jumpTo(index: Int) = withPlayer { seekToDefaultPosition(index); if (!isPlaying) togglePlayback() }
    override fun move(from: Int, to: Int) = withPlayer { moveMediaItem(from, to) }
    override fun toggleShuffle() = withPlayer { shuffleModeEnabled = !shuffleModeEnabled }
    override fun cycleRepeat() = withPlayer {
        repeatMode = when (repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }
}
