package com.juliorahman.pokedex.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juliorahman.pokedex.core.domain.common.Result
import com.juliorahman.pokedex.core.domain.usecase.GetPokemonListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getPokemonListUseCase: GetPokemonListUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadPokemon()
    }

    fun loadPokemon() {
        if (_uiState.value.isLoading || _uiState.value.isLoadingMore) return

        fetchPokemon(offset = 0, isLoadingMore = false)
    }

    fun loadMore() {
        val currentState = _uiState.value
        if (currentState.isLoading || currentState.isLoadingMore || !currentState.canLoadMore) return

        fetchPokemon(offset = currentState.offset, isLoadingMore = true)
    }

    fun refresh() {
        if (_uiState.value.isLoading || _uiState.value.isLoadingMore) return

        _uiState.update {
            it.copy(
                offset = 0,
                canLoadMore = true,
            )
        }

        fetchPokemon(offset = 0, isLoadingMore = false)
    }

    private fun fetchPokemon(
        offset: Int,
        isLoadingMore: Boolean,
    ) {
        _uiState.update {
            it.copy(
                isLoading = !isLoadingMore,
                isLoadingMore = isLoadingMore,
                errorRes = null,
            )
        }

        viewModelScope.launch {
            val result = getPokemonListUseCase(limit = LIMIT, offset = offset)

            when (result) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            pokemonList =
                                if (isLoadingMore)
                                    it.pokemonList + result.data
                                else
                                    result.data,
                            offset = offset + result.data.size,
                            canLoadMore = result.data.size == LIMIT,
                            isLoading = false,
                            isLoadingMore = false,
                        )
                    }
                }

                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            errorRes = result.error.toHomeErrorRes(isLoadingMore = isLoadingMore),
                            isLoading = false,
                            isLoadingMore = false,
                        )
                    }
                }
            }
        }
    }

    private companion object {
        const val LIMIT = 10
    }
}
