package com.juliorahman.pokedex.feature.auth.login

import androidx.annotation.StringRes

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    @param:StringRes val emailErrorRes: Int? = null,
    @param:StringRes val passwordErrorRes: Int? = null,
    @param:StringRes val generalErrorRes: Int? = null,
    val isLoading: Boolean = false,
)
