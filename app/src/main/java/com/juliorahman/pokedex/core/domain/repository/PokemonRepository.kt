package com.juliorahman.pokedex.core.domain.repository

import com.juliorahman.pokedex.core.domain.common.PokemonError
import com.juliorahman.pokedex.core.domain.common.Result
import com.juliorahman.pokedex.core.domain.model.Pokemon
import com.juliorahman.pokedex.core.domain.model.PokemonDetail

interface PokemonRepository {
    suspend fun getPokemonList(limit: Int, offset: Int): Result<List<Pokemon>, PokemonError>

    suspend fun getPokemonDetail(name: String): Result<PokemonDetail, PokemonError>
}
