package com.juliorahman.pokedex.feature.detail

import com.juliorahman.pokedex.core.domain.model.PokemonDetail

data class DetailUiState(
    val pokemonDetail: PokemonDetail? = null,
    val isLoading: Boolean = false,
    val isOffline: Boolean = false,
    val error: String? = null,
)
