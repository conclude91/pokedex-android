package com.example.pokedex.ui.pokedex

import com.example.pokedex.domain.model.PokemonUiModel

data class PokedexUiState(
    val isLoading: Boolean = false,
    val query: String = "",
    val pokemon: List<PokemonUiModel> = emptyList(),
    val errorMessage: String? = null,
    val emptyMessage: String? = null
)
