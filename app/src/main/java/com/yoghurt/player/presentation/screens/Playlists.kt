package com.yoghurt.player.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yoghurt.player.R
import com.yoghurt.player.YoghurtApplication
import com.yoghurt.player.domain.model.Playlist
import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.playback.engine.PlaybackController
import com.yoghurt.player.presentation.components.*
import com.yoghurt.player.presentation.theme.*
import com.yoghurt.player.presentation.viewmodel.LibraryViewModel
import kotlinx.coroutines.launch

@Composable
fun userRepository() = (LocalContext.current.applicationContext as YoghurtApplication).userRepository

@Composable
private fun NameDialog(initial: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Playlist name") },
        text = { OutlinedTextField(name, { name = it }, singleLine = true) },
        confirmButton = { TextButton({ onSave(name.trim()); onDismiss() }, enabled = name.isNotBlank()) { Text("Save") } },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun PlaylistMenu(playlist: Playlist, onDeleted: () -> Unit = {}) {
    val repo = userRepository()
    val scope = rememberCoroutineScope()
    var expanded by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    Box {
        IconButton({ expanded = true }) { YoIcon(R.drawable.ic_ellipsis_vertical, "Options for ${playlist.name}") }
        DropdownMenu(expanded, { expanded = false }) {
            DropdownMenuItem({ Text("Rename") }, { expanded = false; renaming = true })
            DropdownMenuItem({ Text("Delete") }, { expanded = false; deleting = true })
        }
    }
    if (renaming) NameDialog(playlist.name, { scope.launch { repo.rename(playlist.id, it) } }) { renaming = false }
    if (deleting) ConfirmDialog("Delete playlist?", "Your song files stay on the phone.",
        onConfirm = { deleting = false; scope.launch { repo.delete(playlist.id); onDeleted() } },
        onDismiss = { deleting = false })
}

@Composable
fun PlaylistsScreen(vm: LibraryViewModel, player: PlaybackController, onBack: () -> Unit, open: (Long) -> Unit) =
    LibraryGate(vm) { state ->
        val repo = userRepository()
        val scope = rememberCoroutineScope()
        val data by userData()
        var creating by remember { mutableStateOf(false) }
        LazyColumn(contentPadding = ScreenPadding) {
            item {
                ScreenHeader("YOUR COLLECTION", "Playlists",
                    "${data.playlists.size} playlists in your library", onBack) {
                    CircleButton(R.drawable.ic_plus, "New playlist", { creating = true }, Peach, OnPeach)
                }
                FeaturedMix(state.songs, player::play)
                SectionHeading("Made by you", Modifier.padding(top = 16.dp))
            }
            items(data.playlists, key = { it.id }) { playlist ->
                NavRow(R.drawable.ic_list_video, playlist.name, "${playlist.songIds.size} tracks",
                    { open(playlist.id) }) { PlaylistMenu(playlist) }
                HairLine()
            }
            item { NavRow(R.drawable.ic_plus, "New playlist", "Collect songs you love", { creating = true }) }
        }
        if (creating) NameDialog("", { scope.launch { repo.create(it) } }) { creating = false }
    }

@Composable
fun PlaylistScreen(vm: LibraryViewModel, player: PlaybackController, id: Long, onBack: () -> Unit) =
    LibraryGate(vm) { state ->
        val repo = userRepository()
        val scope = rememberCoroutineScope()
        val data by userData()
        val playlist = data.playlists.find { it.id == id } ?: return@LibraryGate
        val byId = remember(state.songs) { state.songs.associateBy { it.id } }
        val songs = playlist.songIds.mapNotNull { byId[it] }
        Column(Modifier.padding(horizontal = 24.dp)) {
            ScreenHeader("PLAYLIST", playlist.name, "${songs.size} tracks", onBack) {
                if (songs.isNotEmpty()) CircleButton(R.drawable.ic_play, "Play all",
                    { player.play(songs, 0) }, Peach, OnPeach)
                PlaylistMenu(playlist, onBack)
            }
            if (songs.isEmpty()) MessageState("No tracks yet", "Use the ⋮ menu beside any song to add it here.")
            else LazyColumn {
                items(songs, key = { it.id }) { song ->
                    TrackRow(song, { player.play(songs, songs.indexOf(song)) }) {
                        TextButton({ scope.launch { repo.remove(id, song.id) } }) { Text("Remove") }
                    }
                }
            }
        }
    }

@Composable
fun SongMenu(song: Song, onDismiss: () -> Unit) {
    val repo = userRepository()
    val scope = rememberCoroutineScope()
    val data by userData()
    val liked = song.id in data.favourites
    AppBottomSheet(onDismiss) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 24.dp)) {
            TitleDetail(song.title, song.artist)
            TextButton({ scope.launch { repo.setFavourite(song.id, !liked); onDismiss() } }) {
                Text(if (liked) "Remove from favourites" else "Add to favourites")
            }
            if (data.playlists.isEmpty()) Text("Create a playlist in Library to add songs.")
            data.playlists.forEach { p ->
                TextButton({ scope.launch { repo.add(p.id, song.id); onDismiss() } }) { Text("Add to ${p.name}") }
            }
        }
    }
}
