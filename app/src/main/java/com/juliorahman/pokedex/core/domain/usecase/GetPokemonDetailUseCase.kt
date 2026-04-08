package com.juliorahman.pokedex.core.domain.usecase

import com.juliorahman.pokedex.core.domain.common.PokemonError
import com.juliorahman.pokedex.core.domain.common.Result
import com.juliorahman.pokedex.core.domain.model.PokemonDetail
import com.juliorahman.pokedex.core.domain.repository.PokemonRepository
import javax.inject.Inject

class GetPokemonDetailUseCase @Inject constructor(
    private val repository: PokemonRepository,
) {
    suspend operator fun invoke(name: String): Result<PokemonDetail, PokemonError> =
        repository.getPokemonDetail(name)
}
