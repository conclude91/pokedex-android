package com.example.pokedex.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.pokedex.data.local.dao.BookmarkedPokemonDao
import com.example.pokedex.data.local.entity.BookmarkedPokemonEntity

@Database(
    entities = [BookmarkedPokemonEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PokedexDatabase : RoomDatabase() {
    abstract fun bookmarkedPokemonDao(): BookmarkedPokemonDao

    companion object {
        fun create(context: Context): PokedexDatabase = Room.databaseBuilder(
            context.applicationContext,
            PokedexDatabase::class.java,
            "pokedex.db"
        ).build()
    }
}
