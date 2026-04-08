package com.juliorahman.pokedex.ui.home

import androidx.annotation.StringRes
import com.juliorahman.pokedex.domain.model.Pokemon

data class HomeUiState(
    val pokemonList: List<Pokemon> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    @param:StringRes val errorRes: Int? = null,
    val offset: Int = 0,
    val canLoadMore: Boolean = true,
)
