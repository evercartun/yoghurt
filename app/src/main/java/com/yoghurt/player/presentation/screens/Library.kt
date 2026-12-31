package com.yoghurt.player.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.yoghurt.player.R
import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.domain.usecase.*
import com.yoghurt.player.playback.engine.PlaybackController
import com.yoghurt.player.presentation.components.*
import com.yoghurt.player.presentation.theme.*
import com.yoghurt.player.presentation.viewmodel.LibraryViewModel

private fun count(n: Int, word: String) = "$n $word${if (n == 1) "" else "s"}"

@Composable
fun LibraryScreen(vm: LibraryViewModel, go: (String) -> Unit) = LibraryGate(vm) { state ->
    val data by userData()
    val albums = remember(state.songs) { albumsOf(state.songs, newestFirst = true) }
    val artists = remember(state.songs) { artistsOf(state.songs).size }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(ScreenPadding)) {
        ScreenHeader("YOUR COLLECTION", "Library", "Albums, artists and playlists in one place.") {
            CircleButton(R.drawable.ic_settings, "Open settings", { go("settings") })
        }
        SectionHeading("Browse")
        NavRow(R.drawable.ic_disc_3, "Albums", count(albums.size, "saved album"), { go("albums") })
        HairLine()
        NavRow(R.drawable.ic_user, "Artists", count(artists, "artist"), { go("artists") })
        HairLine()
        NavRow(R.drawable.ic_list_video, "Playlists", count(data.playlists.size, "playlist"), { go("playlists") })
        HairLine()
        NavRow(R.drawable.ic_music, "Songs", count(state.songs.size, "song"), { go("songs") })
        SectionHeading("Recently added", Modifier.padding(top = 14.dp, bottom = 10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            albums.take(2).forEach { album -> AlbumCard(album, Modifier.weight(1f)) { go("album/${album[0].albumId}") } }
            if (albums.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun AlbumCard(songs: List<Song>, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clickable(onClick = onClick)) {
        Cover(songs[0], Modifier.fillMaxWidth().aspectRatio(1f), 18.dp)
        Spacer(Modifier.height(8.dp))
        TitleDetail(songs[0].album, songs[0].artist)
    }
}

@Composable
private fun SortChip(label: String, onClick: () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(12.dp)).background(LocalPalette.current.chip)
            .clickable(onClickLabel = "Change order", onClick = onClick).heightIn(min = 40.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        YoIcon(R.drawable.ic_arrow_down_wide_narrow, null, size = 16.dp)
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun AlbumsScreen(vm: LibraryViewModel, onBack: () -> Unit, open: (Long) -> Unit) = LibraryGate(vm) { state ->
    var newest by rememberSaveable { mutableStateOf(true) }
    val albums = remember(state.songs, newest) { albumsOf(state.songs, newest) }
    LazyVerticalGrid(
        GridCells.Fixed(2), contentPadding = ScreenPadding,
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                ScreenHeader("YOUR COLLECTION", "Albums", "${count(albums.size, "album")} in your library", onBack)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { Overline("SAVED ALBUMS") }
                    SortChip(if (newest) "Recently added" else "A–Z") { newest = !newest }
                }
            }
        }
        items(albums, key = { it[0].albumId }) { album -> AlbumCard(album, Modifier) { open(album[0].albumId) } }
    }
}

@Composable
fun ArtistsScreen(vm: LibraryViewModel, onBack: () -> Unit, open: (Long) -> Unit) = LibraryGate(vm) { state ->
    val data by userData()
    var reversed by rememberSaveable { mutableStateOf(false) }
    val artists = remember(state.songs, reversed) { artistsOf(state.songs).let { if (reversed) it.asReversed() else it } }
    val top = remember(state.songs, data.stats) { topArtist(state.songs, data.stats) }
    val featured = artists.find { it[0].artist == top }
    LazyColumn(contentPadding = ScreenPadding) {
        item {
            ScreenHeader("YOUR COLLECTION", "Artists", "${count(artists.size, "artist")} in your library", onBack)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { Overline("SAVED ARTISTS") }
                SortChip(if (reversed) "Z–A" else "A–Z") { reversed = !reversed }
            }
            if (featured != null) Row(
                Modifier.padding(top = 12.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(LocalPalette.current.chip).clickable { open(featured[0].id) }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Artwork(featured[0], 82.dp, 41.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Overline("IN ROTATION")
                    Text(featured[0].artist, style = display(28, 34), maxLines = 2)
                    Text(count(featured.size, "saved track"), color = LocalPalette.current.muted)
                }
                YoIcon(R.drawable.ic_chevron_right, null, size = 18.dp)
            }
            Overline(if (featured != null) "MORE ARTISTS" else "")
        }
        items(artists.filter { it !== featured }, key = { it[0].artist }) { songs ->
            Row(
                Modifier.fillMaxWidth().clickable { open(songs[0].id) }.heightIn(min = 62.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Artwork(songs[0], 44.dp, 22.dp)
                Spacer(Modifier.width(12.dp))
                TitleDetail(songs[0].artist, count(songs.size, "saved track"), Modifier.weight(1f))
                YoIcon(R.drawable.ic_chevron_right, null, LocalPalette.current.muted, 18.dp)
            }
            HairLine()
        }
    }
}

@Composable
private fun Tracks(
    overline: String, title: String, songs: List<Song>, player: PlaybackController, onBack: () -> Unit
) {
    Column(Modifier.padding(horizontal = 24.dp)) {
        ScreenHeader(overline, title, count(songs.size, "song"), onBack) {
            if (songs.isNotEmpty()) CircleButton(R.drawable.ic_play, "Play all", { player.play(songs, 0) }, Peach, OnPeach)
        }
        SongList(songs, player::play)
    }
}

@Composable
fun AlbumScreen(vm: LibraryViewModel, player: PlaybackController, id: String, onBack: () -> Unit) =
    LibraryGate(vm) { state ->
        val songs = state.songs.filter { it.albumId.toString() == id }
        Tracks("ALBUM", songs.firstOrNull()?.album ?: "Album", songs, player, onBack)
    }

@Composable
fun ArtistScreen(vm: LibraryViewModel, player: PlaybackController, id: String, onBack: () -> Unit) =
    LibraryGate(vm) { state ->
        val name = state.songs.find { it.id.toString() == id }?.artist
        Tracks("ARTIST", name ?: "Artist", state.songs.filter { it.artist == name }, player, onBack)
    }

@Composable
fun SongsScreen(vm: LibraryViewModel, player: PlaybackController, onBack: () -> Unit) = LibraryGate(vm) { state ->
    var order by rememberSaveable { mutableStateOf(SortOrder.TITLE) }
    val songs = remember(state.songs, order) { sortSongs(state.songs, order) }
    Column(Modifier.padding(horizontal = 24.dp)) {
        ScreenHeader("YOUR COLLECTION", "Songs", "${count(songs.size, "song")} in your library", onBack)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
            SortOrder.entries.forEach { FilterChip(order == it, { order = it }, label = { Text(it.label) }) }
        }
        SongList(songs, player::play)
    }
}
