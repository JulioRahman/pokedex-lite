package com.juliorahman.pokedex.feature.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juliorahman.pokedex.core.domain.common.PokemonError
import com.juliorahman.pokedex.core.domain.common.Result
import com.juliorahman.pokedex.core.domain.usecase.GetPokemonDetailUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = DetailViewModel.Factory::class)
class DetailViewModel @AssistedInject constructor(
    @Assisted private val name: String,
    private val getPokemonDetailUseCase: GetPokemonDetailUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
    }

    fun loadDetail() {
        _uiState.update {
            it.copy(
                isLoading = true,
                error = null,
            )
        }

        viewModelScope.launch {
            try {
                when (val result = getPokemonDetailUseCase(name)) {
                    is Result.Success -> {
                        _uiState.update {
                            it.copy(
                                pokemonDetail = result.data,
                                isOffline = result.isFromCache,
                            )
                        }
                    }

                    is Result.Error -> {
                        _uiState.update {
                            it.copy(
                                error =
                                    when (result.error) {
                                        PokemonError.NETWORK_ERROR -> "Network error"
                                        PokemonError.POKEMON_NOT_FOUND -> "Pokemon not found"
                                    },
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

    fun retry() {
        loadDetail()
    }

    @AssistedFactory
    interface Factory {
        fun create(name: String): DetailViewModel
    }
}
