package com.example.pokedex.data.remote.model

import com.google.gson.annotations.SerializedName

data class PokemonDetailDto(
    val id: Int,
    val name: String,
    val sprites: PokemonSpritesDto?
)

data class PokemonSpritesDto(
    @SerializedName("front_default") val frontDefault: String?,
    val other: PokemonOtherSpritesDto?
)

data class PokemonOtherSpritesDto(
    @SerializedName("official-artwork") val officialArtwork: PokemonOfficialArtworkDto?
)

data class PokemonOfficialArtworkDto(
    @SerializedName("front_default") val frontDefault: String?
)
