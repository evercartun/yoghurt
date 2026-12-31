package com.yoghurt.player.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yoghurt.player.R
import com.yoghurt.player.YoghurtApplication
import com.yoghurt.player.data.datastore.AppSettings
import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.domain.usecase.searchSongs
import com.yoghurt.player.playback.engine.PlaybackController
import com.yoghurt.player.presentation.components.*
import com.yoghurt.player.presentation.theme.*
import kotlinx.coroutines.launch

private val Moods = listOf(
    "Mellow" to Color(0xFF304737), "After hours" to Color(0xFF172D25),
    "Soft focus" to Color(0xFF6B3A2A), "Soulful" to Color(0xFF8A4B16)
)

@Composable
fun SearchContent(songs: List<Song>, player: PlaybackController, go: (String) -> Unit) {
    val store = (LocalContext.current.applicationContext as YoghurtApplication).settingsStore
    val settings by store.settings.collectAsStateWithLifecycle(AppSettings())
    val repo = userRepository()
    val data by userData()
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(songs, query) { searchSongs(songs, query) }
    val playlists = if (query.isBlank()) emptyList()
        else data.playlists.filter { it.name.contains(query.trim(), ignoreCase = true) }
    fun saveSearch() { scope.launch { store.addSearch(query) } }

    Column(Modifier.padding(horizontal = 24.dp)) {
        Spacer(Modifier.height(20.dp))
        Overline("FIND YOUR NEXT FAVORITE")
        Text("Search", color = LocalPalette.current.ink, style = display(42, 50, -1.6f))
        Spacer(Modifier.height(12.dp))
        TextField(
            value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Songs, albums, artists, playlists", maxLines = 1) },
            leadingIcon = { YoIcon(R.drawable.ic_search, null, LocalPalette.current.muted) },
            trailingIcon = { if (query.isNotEmpty()) TextButton({ query = "" }) { Text("✕") } },
            singleLine = true, shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { saveSearch(); focus.clearFocus() }),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = LocalPalette.current.chip, unfocusedContainerColor = LocalPalette.current.chip,
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent)
        )
        LazyColumn(contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp)) {
            if (query.isBlank()) {
                if (settings.recentSearches.isNotEmpty()) {
                    item {
                        SectionHeading("Recent searches") {
                            TextButton({ scope.launch { store.clearSearches() } }) { Text("Clear") }
                        }
                    }
                    items(settings.recentSearches) { old ->
                        Row(Modifier.fillMaxWidth().clickable { query = old }.heightIn(min = 48.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            YoIcon(R.drawable.ic_clock, null, LocalPalette.current.muted, 18.dp)
                            Text(old, Modifier.weight(1f).padding(horizontal = 12.dp), maxLines = 1)
                            YoIcon(R.drawable.ic_arrow_up_right, null, LocalPalette.current.muted, 16.dp)
                        }
                        HairLine()
                    }
                }
                item {
                    SectionHeading("Browse by mood", Modifier.padding(top = 12.dp, bottom = 8.dp))
                    Moods.chunked(2).forEach { pair ->
                        Row(Modifier.padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            pair.forEach { (name, color) ->
                                // A mood is a playlist of the same name, made the first time it is opened.
                                Box(
                                    Modifier.weight(1f).height(72.dp).clip(RoundedCornerShape(16.dp)).background(color)
                                        .clickable {
                                            scope.launch {
                                                val found = data.playlists.find { it.name.equals(name, true) }
                                                go("playlist/${found?.id ?: repo.create(name)}")
                                            }
                                        }.padding(14.dp),
                                    Alignment.CenterStart
                                ) { Text(name, color = Cream, style = MaterialTheme.typography.titleMedium) }
                            }
                        }
                    }
                }
            } else {
                items(playlists, key = { "p${it.id}" }) {
                    NavRow(R.drawable.ic_list_video, it.name, "Playlist", { saveSearch(); go("playlist/${it.id}") })
                }
                itemsIndexed(results, key = { _, s -> s.id }) { i, song ->
                    TrackRow(song, { saveSearch(); focus.clearFocus(); player.play(results, i) })
                }
                if (results.isEmpty() && playlists.isEmpty()) item {
                    Text("No matches for “${query.trim()}”.", Modifier.padding(top = 24.dp))
                }
            }
        }
    }
}
