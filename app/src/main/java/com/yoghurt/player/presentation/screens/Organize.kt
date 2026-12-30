package com.yoghurt.player.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yoghurt.player.YoghurtApplication
import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.domain.usecase.*
import com.yoghurt.player.presentation.components.*
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext

@Composable
fun userRepository() = (LocalContext.current.applicationContext as YoghurtApplication).userRepository

@Composable
fun HomeLists(songs: List<Song>, onPlay: (List<Song>, Int) -> Unit) {
    val data by userRepository().data.collectAsStateWithLifecycle(com.yoghurt.player.domain.model.UserData())
    val names = listOf("Recent", "Most played", "Favourites")
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val byId = remember(songs) { songs.associateBy { it.id } }
    val ids = when (selected) {
        0 -> recentIds(data.stats)
        1 -> mostPlayedIds(data.stats)
        else -> data.favourites.toList()
    }
    val list = ids.mapNotNull { byId[it] }
    Column {
        TabRow(selected) {
            names.forEachIndexed { i, n -> Tab(i == selected, { selected = i }, text = { Text(n, maxLines = 1) }) }
        }
        if (list.isEmpty()) MessageState(names[selected], "Nothing here yet.") else SongList(list, onPlay)
    }
}

@Composable
fun Playlists(songs: List<Song>, onPlay: (List<Song>, Int) -> Unit) {
    val repo = userRepository()
    val scope = rememberCoroutineScope()
    val data by repo.data.collectAsStateWithLifecycle(com.yoghurt.player.domain.model.UserData())
    var openId by rememberSaveable { mutableStateOf<Long?>(null) }
    var naming by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    val open = data.playlists.find { it.id == openId }
    Column {
        if (open == null) {
            TextButton({ naming = true }) { Text("New playlist") }
            LazyColumn {
                items(data.playlists, key = { it.id }) {
                    ListItem(headlineContent = { Text(it.name) },
                        supportingContent = { Text("${it.songIds.size} songs") },
                        modifier = androidx.compose.ui.Modifier.clickable { openId = it.id })
                }
            }
        } else {
            Text(open.name, style = MaterialTheme.typography.titleLarge)
            Row {
                TextButton({ openId = null }) { Text("Back") }
                TextButton({ naming = true }) { Text("Rename") }
                TextButton({ deleting = true }) { Text("Delete") }
            }
            val list = open.songIds.mapNotNull { id -> songs.find { it.id == id } }
            LazyColumn {
                items(list, key = { it.id }) { song ->
                    ListItem(headlineContent = { Text(song.title, maxLines = 1) },
                        trailingContent = { TextButton({ scope.launch { repo.remove(open.id, song.id) } }) { Text("Remove") } },
                        modifier = androidx.compose.ui.Modifier.clickable { onPlay(list, list.indexOf(song)) })
                }
            }
        }
    }
    if (naming) {
        var name by remember { mutableStateOf(open?.name.orEmpty()) }
        AlertDialog(
            onDismissRequest = { naming = false },
            title = { Text("Playlist name") },
            text = { OutlinedTextField(name, { name = it }, singleLine = true) },
            confirmButton = {
                TextButton({
                    val value = name.trim()
                    scope.launch { if (open == null) repo.create(value) else repo.rename(open.id, value) }
                    naming = false
                }, enabled = name.isNotBlank()) { Text("Save") }
            },
            dismissButton = { TextButton({ naming = false }) { Text("Cancel") } }
        )
    }
    if (deleting && open != null) ConfirmDialog("Delete playlist?", "Your song files stay on the phone.",
        onConfirm = { scope.launch { repo.delete(open.id) }; deleting = false }, onDismiss = { deleting = false })
}

@Composable
fun SongMenu(song: Song, onDismiss: () -> Unit) {
    val repo = userRepository()
    val scope = rememberCoroutineScope()
    val data by repo.data.collectAsStateWithLifecycle(com.yoghurt.player.domain.model.UserData())
    val liked = song.id in data.favourites
    AppBottomSheet(onDismiss) {
        TextButton({ scope.launch { repo.setFavourite(song.id, !liked); onDismiss() } }) {
            Text(if (liked) "Remove from favourites" else "Add to favourites")
        }
        if (data.playlists.isEmpty()) Text("Create a playlist in Library to add songs.")
        data.playlists.forEach { p ->
            TextButton({ scope.launch { repo.add(p.id, song.id); onDismiss() } }) { Text("Add to ${p.name}") }
        }
    }
}
