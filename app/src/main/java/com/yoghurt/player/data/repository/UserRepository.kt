package com.yoghurt.player.data.repository

import com.yoghurt.player.data.database.*
import com.yoghurt.player.domain.model.*
import kotlinx.coroutines.flow.combine

class UserRepository(private val dao: UserDao) {
    val data = combine(dao.playlists(), dao.entries(), dao.favourites(), dao.stats()) { lists, entries, favs, stats ->
        UserData(
            lists.map { p -> Playlist(p.id, p.name, entries.filter { it.playlistId == p.id }.map { it.songId }) },
            favs.map { it.songId }.toSet(),
            stats.map { PlayStat(it.songId, it.count, it.lastPlayed) }
        )
    }
    suspend fun create(name: String): Long = dao.create(PlaylistRow(name = name))
    suspend fun rename(id: Long, name: String) = dao.rename(id, name)
    suspend fun delete(id: Long) = dao.delete(id)
    suspend fun add(id: Long, songId: Long) = dao.add(EntryRow(id, songId, System.currentTimeMillis()))
    suspend fun remove(id: Long, songId: Long) = dao.remove(id, songId)
    suspend fun setFavourite(songId: Long, on: Boolean) =
        if (on) dao.like(FavouriteRow(songId)) else dao.unlike(FavouriteRow(songId))
    suspend fun recordPlay(songId: Long) =
        dao.save(StatRow(songId, (dao.stat(songId)?.count ?: 0) + 1, System.currentTimeMillis()))
}
