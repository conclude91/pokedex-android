package com.example.pokedex

import android.app.Application
import com.example.pokedex.data.local.PokedexDatabase
import com.example.pokedex.data.remote.RetrofitClient
import com.example.pokedex.data.repository.PokedexRepository

class PokedexApplication : Application() {

    val database: PokedexDatabase by lazy { PokedexDatabase.create(this) }
    val repository: PokedexRepository by lazy {
        PokedexRepository(
            apiService = RetrofitClient.create(),
            bookmarkedPokemonDao = database.bookmarkedPokemonDao()
        )
    }
}
