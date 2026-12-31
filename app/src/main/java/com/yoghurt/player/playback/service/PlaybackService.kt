package com.yoghurt.player.playback.service

import android.app.PendingIntent
import android.content.ContentUris
import android.content.Intent
import android.media.AudioManager
import android.provider.MediaStore
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.yoghurt.player.MainActivity
import com.yoghurt.player.YoghurtApplication
import androidx.media3.common.Player
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PlaybackService : MediaSessionService() {
    private var session: MediaSession? = null
    private val scope = MainScope()

    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build(), true)
            .setHandleAudioBecomingNoisy(true)
            .build()
        val audioSessionId = getSystemService(AudioManager::class.java).generateAudioSessionId()
        player.audioSessionId = audioSessionId
        (application as YoghurtApplication).audioSessionId = audioSessionId
        val repository = (application as YoghurtApplication).userRepository
        player.addListener(object : Player.Listener {
            private var counted = false
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                counted = false
                count()
            }
            override fun onIsPlayingChanged(isPlaying: Boolean) = count()
            private fun count() {
                val id = player.currentMediaItem?.mediaId?.toLongOrNull() ?: return
                if (counted || !player.isPlaying) return
                counted = true
                scope.launch { repository.recordPlay(id) }
            }
        })
        val store = (application as YoghurtApplication).settingsStore
        scope.launch {
            val saved = store.settings.first()
            if (saved.rememberModes) {
                player.shuffleModeEnabled = saved.shuffle
                player.repeatMode = saved.repeatMode
            }
            player.addListener(object : Player.Listener {
                override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                    scope.launch { store.setShuffle(shuffleModeEnabled) }
                }
                override fun onRepeatModeChanged(repeatMode: Int) {
                    scope.launch { store.setRepeat(repeatMode) }
                }
            })
        }
        val openApp = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE)
        session = MediaSession.Builder(this, player)
            .setSessionActivity(openApp)
            .setCallback(object : MediaSession.Callback {
                // Rebuild each file address from its id.
                override fun onAddMediaItems(
                    mediaSession: MediaSession,
                    controller: MediaSession.ControllerInfo,
                    mediaItems: MutableList<MediaItem>
                ): ListenableFuture<MutableList<MediaItem>> = Futures.immediateFuture(mediaItems.map {
                    it.buildUpon().setUri(ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, it.mediaId.toLong())).build()
                }.toMutableList())
            })
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo) = session

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = session?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) stopSelf()
    }

    override fun onDestroy() {
        session?.run { player.release(); release() }
        session = null
        super.onDestroy()
    }
}
