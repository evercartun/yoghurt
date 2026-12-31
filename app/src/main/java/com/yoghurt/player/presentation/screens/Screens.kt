package com.yoghurt.player.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yoghurt.player.R
import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.domain.model.UserData
import com.yoghurt.player.domain.usecase.*
import com.yoghurt.player.playback.engine.PlaybackController
import com.yoghurt.player.presentation.components.*
import com.yoghurt.player.presentation.theme.*
import com.yoghurt.player.presentation.viewmodel.LibraryViewModel

@Composable
fun userData(): State<UserData> = userRepository().data.collectAsStateWithLifecycle(UserData())

val ScreenPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 16.dp)

@Composable
fun FeaturedMix(songs: List<Song>, onPlay: (List<Song>, Int) -> Unit) {
    val day = remember { System.currentTimeMillis() / 86_400_000 }
    val mix = remember(songs, day) { dailyMix(songs, day) }
    if (mix.isEmpty()) return
    Box(
        Modifier.fillMaxWidth().height(224.dp).clip(RoundedCornerShape(23.dp)).background(FeaturedGreen)
            .clickable(onClickLabel = "Play daily mix") { onPlay(mix, 0) }
    ) {
        Cover(mix.first(), Modifier.fillMaxSize(), 23.dp)
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(
            0f to Color(0xE810241C), 0.44f to Color(0xA310241C), 1f to Color(0x0010241C))))
        Row(
            Modifier.padding(20.dp, 16.dp).clip(CircleShape).background(Color(0xFFE6EBDD)).padding(10.dp, 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            YoIcon(R.drawable.ic_sparkle, null, OnPeach, 11.dp)
            Spacer(Modifier.width(6.dp))
            Overline("THE DAILY SCOOP", OnPeach)
        }
        Column(Modifier.align(Alignment.BottomStart).padding(start = 20.dp, bottom = 16.dp, end = 84.dp)) {
            Text("Daily\nmix", color = Cream, style = display(40, 39, -1.5f))
            Spacer(Modifier.height(4.dp))
            Text("${mix.size} songs, fresh each day", color = Cream, style = body(13, 20, FontWeight.Medium))
        }
        Box(Modifier.align(Alignment.BottomEnd).padding(20.dp, 16.dp)) {
            CircleButton(R.drawable.ic_play, "Play daily mix", { onPlay(mix, 0) }, Peach, OnPeach, 52.dp, 23.dp)
        }
    }
}

@Composable
fun HomeScreen(vm: LibraryViewModel, player: PlaybackController, onSeeAll: () -> Unit, onSearch: () -> Unit) =
    LibraryGate(vm) { state ->
        val data by userData()
        val recent = remember(state.songs, data.stats) {
            val byId = state.songs.associateBy { it.id }
            recentIds(data.stats).mapNotNull { byId[it] }.take(4)
        }
        val list = recent.ifEmpty { sortSongs(state.songs, SortOrder.NEWEST).take(4) }
        LazyColumn(contentPadding = ScreenPadding) {
            item {
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(32.dp).clip(CircleShape).background(OnPeach), Alignment.Center) {
                        YoIcon(R.drawable.ic_audio_lines, null, Peach, 18.dp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("yoghurt", Modifier.weight(1f), LocalPalette.current.ink, style = display(42, 52, -2.5f))
                    CircleButton(R.drawable.ic_search, "Search music", onSearch)
                }
                Row(Modifier.padding(top = 4.dp, bottom = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                    YoIcon(R.drawable.ic_sparkle, null, LocalPalette.current.muted, 12.dp)
                    Spacer(Modifier.width(8.dp))
                    Overline("A LITTLE TREAT FOR YOUR EARS")
                }
            }
            item {
                FeaturedMix(state.songs, player::play)
                Spacer(Modifier.height(22.dp))
                SectionHeading(if (recent.isEmpty()) "Recently added" else "Recently played") {
                    Row(Modifier.clickable(role = Role.Button, onClick = onSeeAll).heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text("See all", color = LocalPalette.current.muted, style = body(13, 18, FontWeight.SemiBold))
                        Spacer(Modifier.width(5.dp))
                        YoIcon(R.drawable.ic_arrow_right, null, LocalPalette.current.muted, 14.dp)
                    }
                }
            }
            itemsIndexed(list, key = { _, s -> s.id }) { i, song -> TrackRow(song, { player.play(list, i) }) }
            item {
                Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    YoIcon(R.drawable.ic_headphones, null, LocalPalette.current.muted, 13.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(if (recent.isEmpty()) "Play something to start your rotation" else
                        "${recent.size} ${if (recent.size == 1) "track" else "tracks"} in your recent rotation",
                        color = LocalPalette.current.muted, style = body(11, 15, FontWeight.Medium))
                }
            }
        }
    }

@Composable
fun HistoryScreen(vm: LibraryViewModel, player: PlaybackController, onBack: () -> Unit) = LibraryGate(vm) { state ->
    val data by userData()
    val names = listOf("Recent", "Most played", "Favourites")
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val byId = remember(state.songs) { state.songs.associateBy { it.id } }
    val ids = when (selected) {
        0 -> recentIds(data.stats)
        1 -> mostPlayedIds(data.stats)
        else -> data.favourites.toList()
    }
    val list = ids.mapNotNull { byId[it] }
    Column(Modifier.padding(horizontal = 24.dp)) {
        ScreenHeader("YOUR LISTENING", "History", "What you have played and loved.", onBack)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
            names.forEachIndexed { i, name ->
                FilterChip(selected == i, { selected = i }, label = { Text(name) })
            }
        }
        if (list.isEmpty()) MessageState(names[selected], "Nothing here yet.")
        else SongList(list, player::play)
    }
}

@Composable
fun SearchScreen(vm: LibraryViewModel, player: PlaybackController, go: (String) -> Unit) = LibraryGate(vm) { state ->
    SearchContent(state.songs, player, go)
}
