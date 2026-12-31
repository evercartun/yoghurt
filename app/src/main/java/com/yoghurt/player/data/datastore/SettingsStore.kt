package com.yoghurt.player.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

enum class ThemeChoice { SYSTEM, LIGHT, DARK }

data class AppSettings(
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
    val rememberModes: Boolean = true,
    val hideShort: Boolean = false,
    val shuffle: Boolean = false,
    val repeatMode: Int = 0,
    val recentSearches: List<String> = emptyList()
)

private val Context.dataStore by preferencesDataStore("settings")

class SettingsStore(private val context: Context) {
    private val theme = stringPreferencesKey("theme")
    private val rememberModes = booleanPreferencesKey("remember_modes")
    private val hideShort = booleanPreferencesKey("hide_short")
    private val shuffle = booleanPreferencesKey("shuffle")
    private val repeatMode = intPreferencesKey("repeat")
    private val searches = stringPreferencesKey("recent_searches")

    val settings = context.dataStore.data.map { p ->
        AppSettings(
            ThemeChoice.entries.find { it.name == p[theme] } ?: ThemeChoice.SYSTEM,
            p[rememberModes] ?: true, p[hideShort] ?: false,
            p[shuffle] ?: false, p[repeatMode] ?: 0,
            p[searches]?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
        )
    }

    suspend fun addSearch(value: String) {
        val query = value.replace('\n', ' ').trim()
        if (query.isEmpty()) return
        context.dataStore.edit { p ->
            val old = p[searches]?.split("\n").orEmpty().filter { !it.equals(query, ignoreCase = true) }
            p[searches] = (listOf(query) + old).take(5).joinToString("\n")
        }
    }
    suspend fun clearSearches() { context.dataStore.edit { it.remove(searches) } }
    suspend fun setTheme(value: ThemeChoice) { context.dataStore.edit { it[theme] = value.name } }
    suspend fun setRememberModes(value: Boolean) { context.dataStore.edit { it[rememberModes] = value } }
    suspend fun setHideShort(value: Boolean) { context.dataStore.edit { it[hideShort] = value } }
    suspend fun setShuffle(value: Boolean) { context.dataStore.edit { it[shuffle] = value } }
    suspend fun setRepeat(value: Int) { context.dataStore.edit { it[repeatMode] = value } }
}
