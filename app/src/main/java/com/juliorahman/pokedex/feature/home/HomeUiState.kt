package com.juliorahman.pokedex.feature.home

import androidx.annotation.StringRes
import com.juliorahman.pokedex.core.domain.model.Pokemon

data class HomeUiState(
    val pokemonList: List<Pokemon> = emptyList(),
    val searchQuery: String = "",
    @param:StringRes val searchError: Int? = null,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isLoadMoreError: Boolean = false,
    val isOffline: Boolean = false,
    @param:StringRes val errorRes: Int? = null,
    val offset: Int = 0,
    val canLoadMore: Boolean = true,
)
