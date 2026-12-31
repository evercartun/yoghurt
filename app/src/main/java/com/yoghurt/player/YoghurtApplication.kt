package com.yoghurt.player

import android.app.Application
import androidx.room.Room
import com.yoghurt.player.data.datastore.SettingsStore
import com.yoghurt.player.data.database.YoghurtDatabase
import com.yoghurt.player.data.repository.UserRepository
import com.yoghurt.player.playback.engine.ExoPlaybackController
import com.yoghurt.player.playback.engine.PlaybackController
import com.yoghurt.player.data.repository.MediaStoreMusicRepository
import com.yoghurt.player.domain.repository.MusicRepository

class YoghurtApplication : Application() {
    /** Set by the playback service so the system equalizer can attach to it. */
    var audioSessionId = 0
    val settingsStore by lazy { SettingsStore(this) }
    val userRepository by lazy {
        UserRepository(Room.databaseBuilder(this, YoghurtDatabase::class.java, "yoghurt.db").build().dao())
    }
    val player: PlaybackController by lazy { ExoPlaybackController(this) }
    val musicRepository: MusicRepository by lazy { MediaStoreMusicRepository(this) }
}
