package com.yoghurt.player.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yoghurt.player.YoghurtApplication
import com.yoghurt.player.data.datastore.AppSettings
import com.yoghurt.player.data.datastore.ThemeChoice
import com.yoghurt.player.presentation.theme.Spacing
import com.yoghurt.player.presentation.viewmodel.LibraryViewModel
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(library: LibraryViewModel) {
    val context = LocalContext.current
    val store = (context.applicationContext as YoghurtApplication).settingsStore
    val settings by store.settings.collectAsStateWithLifecycle(AppSettings())
    val scope = rememberCoroutineScope()
    val version = remember { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(Spacing.medium)) {
        Text("Theme", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
            ThemeChoice.entries.forEach {
                FilterChip(selected = settings.theme == it, onClick = { scope.launch { store.setTheme(it) } },
                    label = { Text(it.name.lowercase().replaceFirstChar(Char::uppercase)) })
            }
        }
        ListItem(headlineContent = { Text("Remember shuffle and repeat") },
            trailingContent = { Switch(settings.rememberModes, { scope.launch { store.setRememberModes(it) } }) })
        ListItem(headlineContent = { Text("Hide clips under 30 seconds") },
            trailingContent = { Switch(settings.hideShort, { scope.launch { store.setHideShort(it) } }) })
        TextButton(library::refresh) { Text("Scan library again") }
        Text("Yoghurt Player $version")
    }
}
