package com.yoghurt.player.domain.usecase

import com.yoghurt.player.domain.model.Song

enum class SortOrder(val label: String) { TITLE("Title"), ARTIST("Artist"), NEWEST("Newest") }

fun clean(value: String?, fallback: String): String =
    if (value.isNullOrBlank() || value == "<unknown>") fallback else value.trim()

fun dedupe(songs: List<Song>) = songs.distinctBy { Triple(it.fileName, it.sizeBytes, it.durationMs) }

fun sortSongs(songs: List<Song>, order: SortOrder) = when (order) {
    SortOrder.TITLE -> songs.sortedBy { it.title.lowercase() }
    SortOrder.ARTIST -> songs.sortedBy { it.artist.lowercase() }
    SortOrder.NEWEST -> songs.sortedByDescending { it.dateAdded }
}

fun searchSongs(songs: List<Song>, query: String): List<Song> {
    val q = query.trim()
    if (q.isEmpty()) return emptyList()
    return songs.filter { s -> listOf(s.title, s.artist, s.album).any { it.contains(q, ignoreCase = true) } }
}
