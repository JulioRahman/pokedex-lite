package com.juliorahman.pokedex.core.data.repository

import com.juliorahman.pokedex.core.data.network.PokeApiService
import com.juliorahman.pokedex.core.domain.common.PokemonError
import com.juliorahman.pokedex.core.domain.common.Result
import com.juliorahman.pokedex.core.domain.model.Pokemon
import com.juliorahman.pokedex.core.domain.model.PokemonDetail
import com.juliorahman.pokedex.core.domain.repository.PokemonRepository
import retrofit2.HttpException
import javax.inject.Inject

class PokemonRepositoryImpl @Inject constructor(
    private val pokeApiService: PokeApiService,
) : PokemonRepository {

    override suspend fun getPokemonList(
        limit: Int,
        offset: Int,
    ): Result<List<Pokemon>, PokemonError> {
        return try {
            val pokemon = pokeApiService.getPokemonList(limit, offset).results.map { item ->
                Pokemon(name = item.name)
            }
            Result.Success(pokemon)
        } catch (_: Exception) {
            Result.Error(PokemonError.NETWORK_ERROR)
        }
    }

    override suspend fun getPokemonDetail(name: String): Result<PokemonDetail, PokemonError> {
        return try {
            val response = pokeApiService.getPokemonDetail(name)
            Result.Success(
                PokemonDetail(
                    name = response.name,
                    abilities = response.abilities.map { slot -> slot.ability.name },
                ),
            )
        } catch (exception: HttpException) {
            if (exception.code() == 404) {
                Result.Error(PokemonError.POKEMON_NOT_FOUND)
            } else {
                Result.Error(PokemonError.NETWORK_ERROR)
            }
        } catch (_: Exception) {
            Result.Error(PokemonError.NETWORK_ERROR)
        }
    }
}
