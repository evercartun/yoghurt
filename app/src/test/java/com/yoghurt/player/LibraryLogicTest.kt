package com.yoghurt.player

import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.domain.usecase.*
import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryLogicTest {
    private fun song(id: Long, title: String, file: String = "$id.mp3") =
        Song(id, title, "Artist", "Album", 1, 1000, id, 10, file)

    @Test fun duplicatesAreRemoved() =
        assertEquals(1, dedupe(listOf(song(1, "A", "a"), song(2, "A", "a"))).size)
    @Test fun searchIgnoresCase() =
        assertEquals(1, searchSongs(listOf(song(1, "Jua")), "jUA").size)
    @Test fun sortsByTitle() =
        assertEquals("a", sortSongs(listOf(song(1, "b"), song(2, "a")), SortOrder.TITLE)[0].title)
    @Test fun unknownArtistGetsFallback() = assertEquals("x", clean("<unknown>", "x"))
}
