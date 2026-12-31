package com.yoghurt.player.presentation.navigation

import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.yoghurt.player.R
import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.playback.engine.PlaybackController
import com.yoghurt.player.presentation.components.*
import com.yoghurt.player.presentation.screens.*
import com.yoghurt.player.presentation.theme.*
import com.yoghurt.player.presentation.viewmodel.LibraryViewModel

private enum class Tab(val route: String, val label: String, @DrawableRes val icon: Int) {
    Listen("listen", "Listen", R.drawable.ic_house),
    Search("search", "Search", R.drawable.ic_search),
    Library("library", "Library", R.drawable.ic_library)
}

@Composable
fun AppShell(player: PlaybackController, dark: Boolean) {
    val playback by player.state.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val library: LibraryViewModel = viewModel(factory = LibraryViewModel.Factory)
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val inPlayer = route == "now_playing" || route == "queue"

    var tab by rememberSaveable { mutableStateOf(Tab.Listen) }
    LaunchedEffect(route) {
        Tab.entries.find { it.route == route }?.let { tab = it }
    }

    // Status bar icons must stay readable on the always-dark player screens.
    val activity = LocalContext.current as? ComponentActivity
    LaunchedEffect(dark, inPlayer) {
        val bars = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT) { dark || inPlayer }
        activity?.enableEdgeToEdge(bars, bars)
    }

    fun openPlayer() = nav.navigate("now_playing") { launchSingleTop = true }
    fun go(to: String) = nav.navigate(to) { launchSingleTop = true }
    val back: () -> Unit = { nav.popBackStack() }

    var menuSong by remember { mutableStateOf<Song?>(null) }
    CompositionLocalProvider(LocalSongMenu provides { menuSong = it }) {
        Scaffold(
            containerColor = if (inPlayer) Forest else LocalPalette.current.background,
            bottomBar = {
                if (!inPlayer) Column(
                    Modifier.background(LocalPalette.current.background).navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 2.dp)
                ) {
                    playback.current?.song?.let {
                        MiniPlayer(it, playback.isPlaying, player::toggle, player::next, ::openPlayer)
                    }
                    Row(Modifier.fillMaxWidth()) {
                        Tab.entries.forEach { d ->
                            NavItem(d, tab == d, Modifier.weight(1f)) {
                                if (tab == d && nav.popBackStack(d.route, false)) return@NavItem
                                nav.navigate(d.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                                tab = d
                            }
                        }
                    }
                }
            }
        ) { padding ->
            NavHost(nav, startDestination = Tab.Listen.route, modifier = Modifier.padding(padding)) {
                composable("listen") { HomeScreen(library, player, { go("history") }) {
                    nav.navigate("search") {
                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                    }
                } }
                composable("history") { HistoryScreen(library, player, back) }
                composable("search") { SearchScreen(library, player, ::go) }
                composable("library") { LibraryScreen(library, ::go) }
                composable("songs") { SongsScreen(library, player, back) }
                composable("albums") { AlbumsScreen(library, back) { go("album/$it") } }
                composable("album/{id}") { AlbumScreen(library, player, it.arguments?.getString("id").orEmpty(), back) }
                composable("artists") { ArtistsScreen(library, back) { id -> go("artist/$id") } }
                composable("artist/{id}") { ArtistScreen(library, player, it.arguments?.getString("id").orEmpty(), back) }
                composable("playlists") { PlaylistsScreen(library, player, back) { go("playlist/$it") } }
                composable("playlist/{id}") {
                    PlaylistScreen(library, player, it.arguments?.getString("id")?.toLongOrNull() ?: -1, back)
                }
                composable("settings") { SettingsScreen(library, back) }
                composable("now_playing") { NowPlayingScreen(player, back) { go("queue") } }
                composable("queue") { QueueScreen(player, back) }
            }
        }
        menuSong?.let { SongMenu(it) { menuSong = null } }
    }
}

@Composable
private fun NavItem(tab: Tab, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    Column(
        modifier.selectable(selected, role = Role.Tab, onClick = onClick).heightIn(min = 62.dp).padding(top = 6.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(60.dp, 28.dp).clip(RoundedCornerShape(20.dp))
                .then(if (selected) Modifier.background(p.selected) else Modifier),
            Alignment.Center
        ) { YoIcon(tab.icon, null, if (selected) p.ink else p.muted) }
        Spacer(Modifier.height(3.dp))
        Text(tab.label, color = if (selected) p.ink else p.muted,
            style = body(11, 14, if (selected) FontWeight.Bold else FontWeight.Medium))
    }
}
