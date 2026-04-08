package com.juliorahman.pokedex.feature.auth.login

sealed interface LoginUiEffect {
    data object NavigateToHome : LoginUiEffect
}
