package com.yoghurt.player

import android.os.Bundle
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yoghurt.player.data.datastore.AppSettings
import com.yoghurt.player.data.datastore.ThemeChoice
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.yoghurt.player.presentation.navigation.AppShell
import com.yoghurt.player.presentation.theme.YoghurtTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as YoghurtApplication
        setContent {
            val settings by app.settingsStore.settings.collectAsStateWithLifecycle(AppSettings())
            val dark = when (settings.theme) {
                ThemeChoice.SYSTEM -> isSystemInDarkTheme()
                ThemeChoice.LIGHT -> false
                ThemeChoice.DARK -> true
            }
            YoghurtTheme(dark) { AppShell(app.player, dark) }
        }
    }
}
