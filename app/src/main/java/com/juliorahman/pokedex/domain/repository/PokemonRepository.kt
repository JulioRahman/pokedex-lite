package com.juliorahman.pokedex.domain.repository

import com.juliorahman.pokedex.domain.common.PokemonError
import com.juliorahman.pokedex.domain.common.Result
import com.juliorahman.pokedex.domain.model.Pokemon
import com.juliorahman.pokedex.domain.model.PokemonDetail

interface PokemonRepository {
    suspend fun getPokemonList(limit: Int, offset: Int): Result<List<Pokemon>, PokemonError>

    suspend fun getPokemonDetail(name: String): Result<PokemonDetail, PokemonError>
}
