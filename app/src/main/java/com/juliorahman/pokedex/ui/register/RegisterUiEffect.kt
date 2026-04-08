package com.juliorahman.pokedex.ui.register

sealed interface RegisterUiEffect {
    data object NavigateBack : RegisterUiEffect
}
