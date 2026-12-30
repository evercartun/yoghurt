package com.yoghurt.player

import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.domain.repository.MusicRepository
import com.yoghurt.player.presentation.viewmodel.LibraryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModelTest {
    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun failedScanShowsError() {
        val vm = LibraryViewModel(object : MusicRepository {
            override suspend fun loadSongs(): List<Song> = throw IllegalStateException("boom")
        })
        vm.refresh()
        assertEquals("boom", vm.state.value.error)
        assertEquals(false, vm.state.value.loading)
    }
}
