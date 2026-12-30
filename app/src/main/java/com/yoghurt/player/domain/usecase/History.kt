package com.yoghurt.player.domain.usecase

import com.yoghurt.player.domain.model.PlayStat

fun recentIds(stats: List<PlayStat>) = stats.sortedByDescending { it.lastPlayed }.take(50).map { it.songId }
fun mostPlayedIds(stats: List<PlayStat>) =
    stats.sortedWith(compareByDescending<PlayStat> { it.count }.thenByDescending { it.lastPlayed })
        .take(50).map { it.songId }
