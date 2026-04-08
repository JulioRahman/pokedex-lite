package com.juliorahman.pokedex.feature.auth.register

import androidx.annotation.StringRes

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    @param:StringRes val nameErrorRes: Int? = null,
    @param:StringRes val emailErrorRes: Int? = null,
    @param:StringRes val passwordErrorRes: Int? = null,
    @param:StringRes val confirmPasswordErrorRes: Int? = null,
    val isLoading: Boolean = false,
)
