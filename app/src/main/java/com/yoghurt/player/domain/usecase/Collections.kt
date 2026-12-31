package com.yoghurt.player.domain.usecase

import com.yoghurt.player.domain.model.PlayStat
import com.yoghurt.player.domain.model.Song
import kotlin.random.Random

/** Albums keyed by album id; newest first, or A to Z. */
fun albumsOf(songs: List<Song>, newestFirst: Boolean): List<List<Song>> {
    val albums = songs.groupBy { it.albumId }.values.toList()
    return if (newestFirst) albums.sortedByDescending { a -> a.maxOf { it.dateAdded } }
    else albums.sortedBy { it[0].album.lowercase() }
}

fun artistsOf(songs: List<Song>): List<List<Song>> =
    songs.groupBy { it.artist }.values.sortedBy { it[0].artist.lowercase() }

/** The artist with the most plays, or null when nothing has been played. */
fun topArtist(songs: List<Song>, stats: List<PlayStat>): String? {
    val plays = stats.associate { it.songId to it.count }
    return artistsOf(songs).map { a -> a[0].artist to a.sumOf { plays[it.id] ?: 0 } }
        .filter { it.second > 0 }.maxByOrNull { it.second }?.first
}

/** Same order all day, a new one tomorrow. */
fun dailyMix(songs: List<Song>, day: Long): List<Song> =
    songs.sortedBy { it.id }.shuffled(Random(day)).take(30)

/** Decorative bar heights (7 to 24) that stay the same for each song. Not the real audio waveform. */
fun waveBars(songId: Long, count: Int = 69): List<Int> {
    val random = Random(songId)
    return List(count) { random.nextInt(7, 25) }
}

fun <T> moved(list: List<T>, from: Int, to: Int): List<T> =
    list.toMutableList().apply { add(to, removeAt(from)) }
