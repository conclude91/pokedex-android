package com.example.pokedex.domain.model

data class PokemonUiModel(
    val id: Int,
    val name: String,
    val displayName: String,
    val imageUrl: String?,
    val isBookmarked: Boolean
)
