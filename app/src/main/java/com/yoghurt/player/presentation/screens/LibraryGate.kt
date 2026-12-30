package com.yoghurt.player.presentation.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yoghurt.player.presentation.components.*
import com.yoghurt.player.presentation.viewmodel.LibraryState
import com.yoghurt.player.presentation.viewmodel.LibraryViewModel

@Composable
fun LibraryGate(vm: LibraryViewModel, content: @Composable (LibraryState) -> Unit) {
    val context = LocalContext.current
    val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
        else Manifest.permission.READ_EXTERNAL_STORAGE
    fun check() = context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    var granted by remember { mutableStateOf(check()) }
    var denied by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
        denied = !it
    }
    LifecycleResumeEffect(Unit) {
        granted = check()
        onPauseOrDispose { }
    }
    LaunchedEffect(granted) { if (granted) vm.loadIfNeeded() }
    val state by vm.state.collectAsStateWithLifecycle()

    val store = (context.applicationContext as com.yoghurt.player.YoghurtApplication).settingsStore
    val settings by store.settings.collectAsStateWithLifecycle(com.yoghurt.player.data.datastore.AppSettings())

    when {
        !granted -> MessageState(
            "Allow music access", "Yoghurt Player needs this to list the songs on your phone.",
            actionLabel = if (denied) "Open settings" else "Allow",
            onAction = {
                if (denied) context.startActivity(Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)))
                else launcher.launch(permission)
            }
        )
        state.loading -> LoadingState()
        state.error != null -> MessageState("Could not scan", state.error.orEmpty(),
            actionLabel = "Try again", onAction = vm::refresh)
        state.loaded && state.songs.isEmpty() -> MessageState("No music found",
            "Copy some songs to your phone, then scan again.", actionLabel = "Scan again", onAction = vm::refresh)
        else -> content(
            if (settings.hideShort) state.copy(songs = state.songs.filter { it.durationMs >= 30_000 }) else state
        )
    }
}
