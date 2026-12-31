package com.yoghurt.player

import com.yoghurt.player.domain.model.PlayStat
import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.domain.usecase.*
import org.junit.Assert.assertEquals
import org.junit.Test

class CollectionsTest {
    private fun song(id: Long, artist: String, albumId: Long) =
        Song(id, "T$id", artist, "Album $albumId", albumId, 1000, id, 10, "$id.mp3")
    private val songs = listOf(song(1, "b", 1), song(2, "a", 2), song(3, "a", 2))

    @Test fun newestAlbumComesFirst() = assertEquals(2L, albumsOf(songs, true)[0][0].albumId)
    @Test fun albumsSortByName() = assertEquals(1L, albumsOf(songs, false)[0][0].albumId)
    @Test fun artistsAreGrouped() = assertEquals(2, artistsOf(songs)[0].size)
    @Test fun topArtistUsesPlayCounts() = assertEquals("b", topArtist(songs, listOf(PlayStat(1, 4, 0))))
    @Test fun noPlaysNoTopArtist() = assertEquals(null, topArtist(songs, emptyList()))
    @Test fun dailyMixIsStableForADay() = assertEquals(dailyMix(songs, 5), dailyMix(songs.reversed(), 5))
    @Test fun waveHeightsStayInRange() = assertEquals(true, waveBars(7).all { it in 7..24 })
    @Test fun moveReorders() = assertEquals(listOf(2, 3, 1), moved(listOf(1, 2, 3), 0, 2))
}
