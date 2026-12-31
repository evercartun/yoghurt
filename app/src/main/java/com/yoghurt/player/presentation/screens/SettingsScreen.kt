package com.yoghurt.player.presentation.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.media.audiofx.AudioEffect
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yoghurt.player.R
import com.yoghurt.player.YoghurtApplication
import com.yoghurt.player.data.datastore.AppSettings
import com.yoghurt.player.data.datastore.ThemeChoice
import com.yoghurt.player.presentation.components.*
import com.yoghurt.player.presentation.theme.*
import com.yoghurt.player.presentation.viewmodel.LibraryViewModel
import kotlinx.coroutines.launch

private fun label(theme: ThemeChoice) = when (theme) {
    ThemeChoice.SYSTEM -> "Follow system"
    ThemeChoice.LIGHT -> "Light"
    ThemeChoice.DARK -> "Dark"
}

@Composable
fun SettingsScreen(library: LibraryViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as YoghurtApplication
    val store = app.settingsStore
    val settings by store.settings.collectAsStateWithLifecycle(AppSettings())
    val state by library.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val version = remember { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
    val folders = remember(state.songs) { state.songs.map { it.folder }.filter { it.isNotBlank() }.distinct().sorted() }
    var choosingTheme by remember { mutableStateOf(false) }
    var showingFolders by remember { mutableStateOf(false) }
    val equalizer = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {}

    fun openEqualizer() {
        val intent = Intent(AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL)
            .putExtra(AudioEffect.EXTRA_AUDIO_SESSION, app.audioSessionId)
            .putExtra(AudioEffect.EXTRA_PACKAGE_NAME, context.packageName)
            .putExtra(AudioEffect.EXTRA_CONTENT_TYPE, AudioEffect.CONTENT_TYPE_MUSIC)
        try {
            equalizer.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "This phone has no system equalizer", Toast.LENGTH_SHORT).show()
        }
    }

    Column(Modifier.verticalScroll(rememberScrollState()).padding(ScreenPadding)) {
        ScreenHeader("PREFERENCES", "Settings", "Make Yoghurt yours.", onBack)
        SectionHeading("Playback")
        InfoRow(R.drawable.ic_headphones, "Audio quality", "Original file quality")
        NavRow(R.drawable.ic_sliders_vertical, "Equalizer", "Opens your phone’s equalizer", ::openEqualizer)
        HairLine()
        InfoRow(R.drawable.ic_music, "Gapless playback", "Always on")
        SwitchRow(R.drawable.ic_shuffle, "Remember shuffle and repeat", settings.rememberModes) {
            scope.launch { store.setRememberModes(it) }
        }
        SwitchRow(R.drawable.ic_clock, "Hide clips under 30 seconds", settings.hideShort) {
            scope.launch { store.setHideShort(it) }
        }
        SectionHeading("Appearance", Modifier.padding(top = 12.dp))
        NavRow(R.drawable.ic_moon, "Theme", label(settings.theme), { choosingTheme = true })
        SectionHeading("Library", Modifier.padding(top = 12.dp))
        NavRow(R.drawable.ic_folder, "Music folders",
            "${folders.size} ${if (folders.size == 1) "folder" else "folders"} on this device", { showingFolders = true })
        HairLine()
        NavRow(R.drawable.ic_refresh_cw, "Scan for music",
            if (state.loading) "Scanning…" else "Refresh your local library", library::refresh)
        Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            YoIcon(R.drawable.ic_audio_lines, null)
            Text("  yoghurt  ", style = display(24, 30))
            Text("Version $version", color = LocalPalette.current.muted, style = body(12, 16))
        }
    }

    if (choosingTheme) AlertDialog(
        onDismissRequest = { choosingTheme = false },
        title = { Text("Theme") },
        text = {
            Column {
                ThemeChoice.entries.forEach { choice ->
                    val pick = { scope.launch { store.setTheme(choice) }; choosingTheme = false }
                    Row(Modifier.fillMaxWidth().clickable { pick() }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(settings.theme == choice, { pick() })
                        Text(label(choice))
                    }
                }
            }
        },
        confirmButton = { TextButton({ choosingTheme = false }) { Text("Cancel") } }
    )
    if (showingFolders) AlertDialog(
        onDismissRequest = { showingFolders = false },
        title = { Text("Music folders") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(if (folders.isEmpty()) "No folders found yet." else folders.joinToString("\n\n"))
            }
        },
        confirmButton = { TextButton({ showingFolders = false }) { Text("OK") } }
    )
}

@Composable
private fun InfoRow(icon: Int, title: String, detail: String) {
    Row(Modifier.heightIn(min = 62.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp), Alignment.Center) { YoIcon(icon, null) }
        Spacer(Modifier.width(12.dp))
        TitleDetail(title, detail)
    }
    HairLine()
}

@Composable
private fun SwitchRow(icon: Int, title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.heightIn(min = 62.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp), Alignment.Center) { YoIcon(icon, null) }
        Spacer(Modifier.width(12.dp))
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Switch(checked, onChange, colors = SwitchDefaults.colors(checkedTrackColor = Peach, checkedThumbColor = OnPeach))
    }
    HairLine()
}
