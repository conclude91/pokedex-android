package com.example.pokedex.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.pokedex.data.local.entity.BookmarkedPokemonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkedPokemonDao {
    @Query("SELECT * FROM bookmarked_pokemon ORDER BY bookmarkedAt DESC")
    fun observeAll(): Flow<List<BookmarkedPokemonEntity>>

    @Query("SELECT id FROM bookmarked_pokemon")
    fun observeIds(): Flow<List<Int>>

    @Query("SELECT id FROM bookmarked_pokemon")
    suspend fun getAllIds(): List<Int>

    @Query("SELECT * FROM bookmarked_pokemon WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): BookmarkedPokemonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BookmarkedPokemonEntity)

    @Query("DELETE FROM bookmarked_pokemon WHERE id = :id")
    suspend fun deleteById(id: Int)
}
