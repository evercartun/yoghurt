package com.yoghurt.player.presentation.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.presentation.components.LocalSongMenu
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yoghurt.player.playback.engine.PlaybackController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yoghurt.player.presentation.viewmodel.LibraryViewModel
import com.yoghurt.player.presentation.components.MiniPlayer
import com.yoghurt.player.presentation.components.MiniPlayerState
import com.yoghurt.player.presentation.screens.*

private enum class Destination(val route: String, val label: String, val icon: ImageVector) {
    Home("home", "Home", Icons.Filled.Home),
    Library("library", "Library", Icons.AutoMirrored.Filled.List),
    Search("search", "Search", Icons.Filled.Search),
    Settings("settings", "Settings", Icons.Filled.Settings)
}

@Composable
fun AppShell(player: PlaybackController) {
    val playback by player.state.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val library: LibraryViewModel = viewModel(factory = LibraryViewModel.Factory)
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route

    var menuSong by remember { mutableStateOf<Song?>(null) }
    CompositionLocalProvider(LocalSongMenu provides { menuSong = it }) {
    Scaffold(
        bottomBar = {
            Column {
                val song = playback.current?.song
                if (song != null && route != "now_playing") {
                    MiniPlayer(MiniPlayerState(song.title, song.artist), playback.isPlaying, player::toggle) { nav.navigate("now_playing") { launchSingleTop = true } }
                }
                NavigationBar {
                    Destination.entries.forEach { d ->
                        NavigationBarItem(
                            selected = route == d.route,
                            onClick = {
                                nav.navigate(d.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(d.icon, contentDescription = null) },
                            label = { Text(d.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = Destination.Home.route, modifier = Modifier.padding(padding)) {
            composable(Destination.Home.route) { HomeScreen(library, player) }
            composable(Destination.Library.route) { LibraryScreen(library, player) }
            composable(Destination.Search.route) { SearchScreen(library, player) }
            composable(Destination.Settings.route) { SettingsScreen(library) }
            composable("now_playing") { NowPlayingScreen(player) { nav.navigate("queue") } }
            composable("queue") { QueueScreen(player) }
        }
    }
    menuSong?.let { SongMenu(it) { menuSong = null } }
    }
}
