package com.juliorahman.pokedex.ui.login

sealed interface LoginUiEffect {
    data object NavigateToHome : LoginUiEffect
}
