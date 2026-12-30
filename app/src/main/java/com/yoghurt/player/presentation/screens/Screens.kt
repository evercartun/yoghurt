package com.yoghurt.player.presentation.screens

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Modifier
import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.playback.engine.PlaybackController
import com.yoghurt.player.domain.usecase.*
import com.yoghurt.player.presentation.components.*
import com.yoghurt.player.presentation.theme.Spacing
import com.yoghurt.player.presentation.viewmodel.LibraryViewModel

@Composable
fun HomeScreen(vm: LibraryViewModel, player: PlaybackController) = LibraryGate(vm) {
    HomeLists(it.songs, player::play)
}

@Composable
fun LibraryScreen(vm: LibraryViewModel, player: PlaybackController) = LibraryGate(vm) { state ->
    val tabs = listOf("Songs", "Albums", "Artists", "Playlists")
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var order by rememberSaveable { mutableStateOf(SortOrder.TITLE) }
    var group by remember { mutableStateOf<List<Song>?>(null) }
    Column {
        TabRow(selectedTabIndex = selected) {
            tabs.forEachIndexed { i, name ->
                Tab(selected = i == selected, onClick = { selected = i }, text = { Text(name, maxLines = 1) })
            }
        }
        TextButton(onClick = vm::refresh) { Text("Refresh library") }
        when (selected) {
            0 -> {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                    SortOrder.entries.forEach {
                        FilterChip(selected = order == it, onClick = { order = it }, label = { Text(it.label) })
                    }
                }
                SongList(remember(state.songs, order) { sortSongs(state.songs, order) }, player::play)
            }
            1, 2 -> {
                val groups = remember(state.songs, selected) {
                    state.songs.groupBy { if (selected == 1) it.albumId.toString() else it.artist }
                        .values.sortedBy { (if (selected == 1) it[0].album else it[0].artist).lowercase() }
                }
                LazyColumn {
                    items(groups) { songs ->
                        ListItem(
                            headlineContent = { Text(if (selected == 1) songs[0].album else songs[0].artist) },
                            supportingContent = { Text("${songs.size} songs") },
                            modifier = Modifier.clickable { group = songs }
                        )
                    }
                }
            }
            else -> Playlists(state.songs, player::play)
        }
    }
    group?.let { songs -> AppBottomSheet({ group = null }) { SongList(songs, player::play) } }
}

@Composable
fun SearchScreen(vm: LibraryViewModel, player: PlaybackController) = LibraryGate(vm) { state ->
    var query by rememberSaveable { mutableStateOf("") }
    Column {
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(Spacing.medium),
            label = { Text("Song, artist or album") }, singleLine = true)
        SongList(remember(state.songs, query) { searchSongs(state.songs, query) }, player::play)
    }
}

