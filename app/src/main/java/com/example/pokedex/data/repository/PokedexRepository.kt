package com.example.pokedex.data.repository

import com.example.pokedex.data.local.dao.BookmarkedPokemonDao
import com.example.pokedex.data.local.entity.BookmarkedPokemonEntity
import com.example.pokedex.data.remote.PokeApiService
import com.example.pokedex.data.remote.model.PokemonDetailDto
import com.example.pokedex.data.remote.model.PokemonListItemDto
import com.example.pokedex.domain.model.PokemonUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

class PokedexRepository(
    private val apiService: PokeApiService,
    private val bookmarkedPokemonDao: BookmarkedPokemonDao
) {
    fun observeBookmarkedIds(): Flow<Set<Int>> = bookmarkedPokemonDao.observeIds().map { it.toSet() }

    suspend fun getPokemonList(): List<PokemonUiModel> {
        val bookmarkedIds = bookmarkedPokemonDao.getAllIds().toSet()
        return apiService.getPokemonList(limit = 151, offset = 0)
            .results
            .mapNotNull { item -> item.toUiModel(isBookmarked = item.parseId() in bookmarkedIds) }
    }

    suspend fun searchPokemonByName(name: String): PokemonUiModel? {
        val normalized = name.trim().lowercase()
        if (normalized.isBlank()) return null
        return try {
            val detail = apiService.getPokemonByName(normalized)
            val bookmarked = bookmarkedPokemonDao.getById(detail.id) != null
            detail.toUiModel(bookmarked)
        } catch (exception: HttpException) {
            if (exception.code() == 404) null else throw exception
        }
    }

    suspend fun toggleBookmark(pokemon: PokemonUiModel) {
        if (pokemon.id <= 0) return
        val existing = bookmarkedPokemonDao.getById(pokemon.id)
        if (existing == null) {
            bookmarkedPokemonDao.insert(
                BookmarkedPokemonEntity(
                    id = pokemon.id,
                    name = pokemon.name.lowercase(),
                    imageUrl = pokemon.imageUrl,
                    bookmarkedAt = System.currentTimeMillis()
                )
            )
        } else {
            bookmarkedPokemonDao.deleteById(pokemon.id)
        }
    }
}


private fun PokemonListItemDto.parseId(): Int? =
    url.trimEnd('/').substringAfterLast('/').toIntOrNull()?.takeIf { it > 0 }

fun PokemonListItemDto.toUiModel(isBookmarked: Boolean): PokemonUiModel? {
    val id = parseId() ?: return null
    return PokemonUiModel(
        id = id,
        name = name.lowercase(),
        displayName = name.toDisplayName(),
        imageUrl = generatedSpriteUrl(id),
        isBookmarked = isBookmarked
    )
}

fun PokemonDetailDto.toUiModel(isBookmarked: Boolean): PokemonUiModel = PokemonUiModel(
    id = id,
    name = name.lowercase(),
    displayName = name.toDisplayName(),
    imageUrl = sprites?.other?.officialArtwork?.frontDefault
        ?: sprites?.frontDefault
        ?: generatedSpriteUrl(id),
    isBookmarked = isBookmarked
)

fun String.toDisplayName(): String = split('-', '_')
    .filter { it.isNotBlank() }
    .joinToString(" ") { part -> part.replaceFirstChar { char -> char.titlecase() } }

private fun generatedSpriteUrl(id: Int): String =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png"
