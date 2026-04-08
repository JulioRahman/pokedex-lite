package com.juliorahman.pokedex.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juliorahman.pokedex.domain.common.Result
import com.juliorahman.pokedex.domain.model.Pokemon
import com.juliorahman.pokedex.domain.usecase.GetPokemonListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val pokemonList: List<Pokemon> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val offset: Int = 0,
    val canLoadMore: Boolean = true,
)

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
        _uiState.update {
            it.copy(
                isLoading = true,
                error = null,
            )
        }

        viewModelScope.launch {
            val result = getPokemonListUseCase(limit = LIMIT, offset = 0)

            when (result) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            pokemonList = result.data,
                            offset = LIMIT,
                            canLoadMore = result.data.size == LIMIT,
                        )
                    }
                }

                is Result.Error -> {
                    _uiState.update {
                        it.copy(error = "Failed to load Pokemon")
                    }
                }
            }

            _uiState.update {
                it.copy(isLoading = false)
            }
        }
    }

    fun loadMore() {
        val currentState = _uiState.value
        if (currentState.isLoading || currentState.isLoadingMore || !currentState.canLoadMore) {
            return
        }

        _uiState.update {
            it.copy(isLoadingMore = true)
        }

        viewModelScope.launch {
            val offset = _uiState.value.offset
            val result = getPokemonListUseCase(limit = LIMIT, offset = offset)

            when (result) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            pokemonList = it.pokemonList + result.data,
                            offset = it.offset + LIMIT,
                            canLoadMore = result.data.size == LIMIT,
                        )
                    }
                }

                is Result.Error -> {
                    _uiState.update {
                        it.copy(error = "Failed to load more Pokemon")
                    }
                }
            }

            _uiState.update {
                it.copy(isLoadingMore = false)
            }
        }
    }

    fun refresh() {
        _uiState.update {
            it.copy(
                offset = 0,
                canLoadMore = true,
            )
        }
        loadPokemon()
    }

    private companion object {
        const val LIMIT = 10
    }
}
