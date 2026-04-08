package com.juliorahman.pokedex.domain.usecase

import com.juliorahman.pokedex.domain.common.PokemonError
import com.juliorahman.pokedex.domain.common.Result
import com.juliorahman.pokedex.domain.model.Pokemon
import com.juliorahman.pokedex.domain.repository.PokemonRepository
import javax.inject.Inject

class GetPokemonListUseCase @Inject constructor(
    private val repository: PokemonRepository,
) {
    suspend operator fun invoke(
        limit: Int,
        offset: Int,
    ): Result<List<Pokemon>, PokemonError> =
        repository.getPokemonList(limit, offset)
}
