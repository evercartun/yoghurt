package com.yoghurt.player

import com.yoghurt.player.domain.model.PlayStat
import com.yoghurt.player.domain.usecase.mostPlayedIds
import com.yoghurt.player.domain.usecase.recentIds
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryTest {
    private val stats = listOf(PlayStat(1, 5, 100), PlayStat(2, 1, 300), PlayStat(3, 5, 200))

    @Test fun recentIsNewestFirst() = assertEquals(listOf(2L, 3L, 1L), recentIds(stats))
    @Test fun mostPlayedBreaksTiesByRecency() = assertEquals(listOf(3L, 1L, 2L), mostPlayedIds(stats))
}
