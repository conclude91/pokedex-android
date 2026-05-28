package com.example.pokedex.ui.pokedex

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.repository.PokedexRepository
import com.example.pokedex.domain.model.PokemonUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PokedexViewModel(
    private val repository: PokedexRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PokedexUiState(isLoading = true))
    val uiState: StateFlow<PokedexUiState> = _uiState.asStateFlow()

    private val _events = Channel<PokedexEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        observeBookmarks()
        loadPokemon()
    }

    fun loadPokemon() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, emptyMessage = null) }
            runCatching { repository.getPokemonList() }
                .onSuccess { items ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            query = "",
                            pokemon = items,
                            errorMessage = null,
                            emptyMessage = if (items.isEmpty()) "Tidak ada Pokemon ditemukan." else null
                        )
                    }
                }
                .onFailure { throwable -> showError(throwable, keepItems = false) }
        }
    }

    fun refresh() {
        val query = _uiState.value.query
        if (query.isBlank()) loadPokemon() else search(query)
    }

    fun onQueryChanged(query: String) {
        _uiState.update { it.copy(query = query) }
        if (query.isBlank()) loadPokemon()
    }

    fun search(query: String = _uiState.value.query) {
        val normalized = query.trim()
        if (normalized.isBlank()) {
            loadPokemon()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, query = normalized, errorMessage = null, emptyMessage = null) }
            runCatching { repository.searchPokemonByName(normalized) }
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pokemon = result?.let(::listOf).orEmpty(),
                            emptyMessage = if (result == null) "Pokemon '$normalized' tidak ditemukan." else null,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable -> showError(throwable, keepItems = false) }
        }
    }

    fun toggleBookmark(pokemon: PokemonUiModel) {
        viewModelScope.launch {
            runCatching { repository.toggleBookmark(pokemon) }
                .onSuccess {
                    val message = if (pokemon.isBookmarked) {
                        "${pokemon.displayName} dihapus dari bookmark"
                    } else {
                        "${pokemon.displayName} ditambahkan ke bookmark"
                    }
                    _events.send(PokedexEvent.ShowMessage(message))
                }
                .onFailure { _events.send(PokedexEvent.ShowMessage("Gagal mengubah bookmark")) }
        }
    }

    private fun observeBookmarks() {
        viewModelScope.launch {
            repository.observeBookmarkedIds().collect { ids -> updateBookmarks(ids) }
        }
    }

    private fun updateBookmarks(bookmarkedIds: Set<Int>) {
        _uiState.update { state ->
            state.copy(pokemon = state.pokemon.map { it.copy(isBookmarked = it.id in bookmarkedIds) })
        }
    }

    private suspend fun showError(throwable: Throwable, keepItems: Boolean) {
        val message = throwable.localizedMessage?.takeIf { it.isNotBlank() }
            ?: "Terjadi kesalahan saat mengambil data Pokemon."
        _uiState.update {
            it.copy(
                isLoading = false,
                pokemon = if (keepItems) it.pokemon else emptyList(),
                errorMessage = message,
                emptyMessage = null
            )
        }
        _events.send(PokedexEvent.ShowMessage(message))
    }
}
