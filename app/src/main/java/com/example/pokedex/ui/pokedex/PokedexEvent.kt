package com.example.pokedex.ui.pokedex

sealed class PokedexEvent {
    data class ShowMessage(val message: String) : PokedexEvent()
}
