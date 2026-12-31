package com.yoghurt.player.domain.model

data class Song(
    val id: Long, val title: String, val artist: String, val album: String,
    val albumId: Long, val durationMs: Long, val dateAdded: Long,
    val sizeBytes: Long, val fileName: String, val folder: String = ""
)
