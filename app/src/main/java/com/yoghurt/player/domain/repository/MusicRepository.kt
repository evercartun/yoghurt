package com.yoghurt.player.domain.repository

import com.yoghurt.player.domain.model.Song

interface MusicRepository { suspend fun loadSongs(): List<Song> }
