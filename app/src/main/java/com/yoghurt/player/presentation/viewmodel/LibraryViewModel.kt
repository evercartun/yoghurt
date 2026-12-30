package com.yoghurt.player.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yoghurt.player.YoghurtApplication
import com.yoghurt.player.domain.model.Song
import com.yoghurt.player.domain.repository.MusicRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class LibraryState(
    val songs: List<Song> = emptyList(), val loading: Boolean = false,
    val loaded: Boolean = false, val error: String? = null
)

class LibraryViewModel(private val repository: MusicRepository) : ViewModel() {
    private val _state = MutableStateFlow(LibraryState())
    val state = _state.asStateFlow()

    fun loadIfNeeded() { if (!_state.value.loaded) refresh() }

    fun refresh() {
        if (_state.value.loading) return
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val songs = repository.loadSongs()
                _state.value = LibraryState(songs, loaded = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message ?: "Scan failed") }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { LibraryViewModel((this[APPLICATION_KEY] as YoghurtApplication).musicRepository) }
        }
    }
}
