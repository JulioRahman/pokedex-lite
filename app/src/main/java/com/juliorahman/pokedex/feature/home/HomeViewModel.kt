package com.juliorahman.pokedex.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juliorahman.pokedex.R
import com.juliorahman.pokedex.core.domain.common.Result
import com.juliorahman.pokedex.core.domain.usecase.GetPokemonDetailUseCase
import com.juliorahman.pokedex.core.domain.usecase.GetPokemonListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getPokemonListUseCase: GetPokemonListUseCase,
    private val getPokemonDetailUseCase: GetPokemonDetailUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val searchEventChannel = Channel<SearchEvent>(Channel.BUFFERED)
    val searchEvent = searchEventChannel.receiveAsFlow()

    init {
        loadPokemon()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                searchError = null,
            )
        }
    }

    fun searchPokemon() {
        val query = _uiState.value.searchQuery.trim().lowercase()
        if (query.isBlank()) {
            _uiState.update {
                it.copy(searchError = R.string.error_search_query_empty)
            }
            return
        }

        _uiState.value.pokemonList
            .firstOrNull { pokemon -> pokemon.name.equals(query, ignoreCase = true) }
            ?.let { pokemon ->
                _uiState.update {
                    it.copy(searchError = null)
                }
                viewModelScope.launch {
                    searchEventChannel.send(SearchEvent.NavigateToDetail(pokemon.name))
                }
                return
            }

        _uiState.update {
            it.copy(
                isLoading = true,
                searchError = null,
            )
        }

        viewModelScope.launch {
            try {
                when (val result = getPokemonDetailUseCase(query)) {
                    is Result.Success -> {
                        searchEventChannel.send(SearchEvent.NavigateToDetail(result.data.name))
                    }

                    is Result.Error -> {
                        _uiState.update {
                            it.copy(
                                searchError = result.error.toSearchErrorRes(),
                            )
                        }
                    }
                }
            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    fun loadPokemon() {
        if (_uiState.value.isLoading || _uiState.value.isLoadingMore) return

        fetchPokemon(offset = 0, isLoadingMore = false)
    }

    fun loadMore() {
        val currentState = _uiState.value
        if (
            currentState.isLoading ||
            currentState.isLoadingMore ||
            currentState.isLoadMoreError ||
            !currentState.canLoadMore ||
            currentState.searchQuery.isNotBlank()
        ) return

        fetchPokemon(offset = currentState.offset, isLoadingMore = true)
    }

    fun retryLoadMore() {
        val currentState = _uiState.value
        if (
            currentState.isLoading ||
            currentState.isLoadingMore ||
            !currentState.canLoadMore ||
            currentState.searchQuery.isNotBlank()
        ) {
            return
        }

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
                isLoadMoreError = false,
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
                            isLoadMoreError = false,
                            isOffline = result.isFromCache,
                        )
                    }
                }

                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            errorRes = result.error.toHomeErrorRes(isLoadingMore = isLoadingMore),
                            isLoading = false,
                            isLoadingMore = false,
                            isLoadMoreError = isLoadingMore,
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
