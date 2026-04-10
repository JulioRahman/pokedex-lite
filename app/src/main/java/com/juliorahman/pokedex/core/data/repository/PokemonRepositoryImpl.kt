package com.juliorahman.pokedex.core.data.repository

import com.juliorahman.pokedex.core.data.local.CouchbaseManager
import com.juliorahman.pokedex.core.data.network.PokeApiService
import com.juliorahman.pokedex.core.domain.common.PokemonError
import com.juliorahman.pokedex.core.domain.common.Result
import com.juliorahman.pokedex.core.domain.model.Pokemon
import com.juliorahman.pokedex.core.domain.model.PokemonDetail
import com.juliorahman.pokedex.core.domain.repository.PokemonRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import javax.inject.Inject

class PokemonRepositoryImpl @Inject constructor(
    private val pokeApiService: PokeApiService,
    private val couchbaseManager: CouchbaseManager,
) : PokemonRepository {

    override suspend fun getPokemonList(
        limit: Int,
        offset: Int,
    ): Result<List<Pokemon>, PokemonError> {
        return withContext(Dispatchers.IO) {
            try {
                val pokemon = pokeApiService.getPokemonList(limit, offset)
                    .results
                    .map { Pokemon(name = it.name) }

                runCatching {
                    couchbaseManager.savePokemonList(pokemon)
                }

                Result.Success(pokemon)
            } catch (_: Exception) {
                getCachedPokemonList(limit, offset)
            }
        }
    }

    override suspend fun getPokemonDetail(name: String): Result<PokemonDetail, PokemonError> {
        return withContext(Dispatchers.IO) {
            try {
                val response = pokeApiService.getPokemonDetail(name)
                val detail =
                    PokemonDetail(
                        name = response.name,
                        abilities = response.abilities.map { it.ability.name },
                    )

                runCatching {
                    couchbaseManager.savePokemonDetail(detail)
                }

                Result.Success(detail)
            } catch (exception: HttpException) {
                if (exception.code() == 404) {
                    Result.Error(PokemonError.POKEMON_NOT_FOUND)
                } else {
                    getCachedPokemonDetail(name)
                }
            } catch (_: Exception) {
                getCachedPokemonDetail(name)
            }
        }
    }

    private fun getCachedPokemonList(
        limit: Int,
        offset: Int,
    ): Result<List<Pokemon>, PokemonError> {
        val cachedPokemon =
            runCatching {
                couchbaseManager.getPokemonList().drop(offset).take(limit)
            }.getOrElse { emptyList() }

        return if (cachedPokemon.isNotEmpty()) {
            Result.Success(
                data = cachedPokemon,
                isFromCache = true,
            )
        } else {
            Result.Error(PokemonError.NETWORK_ERROR)
        }
    }

    private fun getCachedPokemonDetail(name: String): Result<PokemonDetail, PokemonError> {
        val cachedDetail =
            runCatching {
                couchbaseManager.getPokemonDetail(name)
            }.getOrNull()

        return cachedDetail?.let {
            Result.Success(
                data = it,
                isFromCache = true,
            )
        } ?: Result.Error(PokemonError.NETWORK_ERROR)
    }
}
