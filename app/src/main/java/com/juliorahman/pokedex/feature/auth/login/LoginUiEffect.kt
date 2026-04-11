package com.juliorahman.pokedex.feature.auth.login

import androidx.annotation.StringRes

sealed interface LoginUiEffect {
    data object NavigateToHome : LoginUiEffect
    data class ShowGeneralError(@param:StringRes val messageRes: Int) : LoginUiEffect
}
