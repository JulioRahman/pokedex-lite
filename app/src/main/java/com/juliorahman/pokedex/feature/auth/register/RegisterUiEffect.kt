package com.juliorahman.pokedex.feature.auth.register

sealed interface RegisterUiEffect {
    data object NavigateBack : RegisterUiEffect
}
