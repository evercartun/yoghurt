package com.yoghurt.player.domain.model

data class Playlist(val id: Long, val name: String, val songIds: List<Long>)
data class PlayStat(val songId: Long, val count: Int, val lastPlayed: Long)
data class UserData(
    val playlists: List<Playlist> = emptyList(),
    val favourites: Set<Long> = emptySet(),
    val stats: List<PlayStat> = emptyList()
)
