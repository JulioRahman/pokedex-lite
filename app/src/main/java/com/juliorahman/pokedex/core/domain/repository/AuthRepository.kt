package com.juliorahman.pokedex.core.domain.repository

import com.juliorahman.pokedex.core.domain.common.AuthValidationError
import com.juliorahman.pokedex.core.domain.common.Result
import com.juliorahman.pokedex.core.domain.model.User

interface AuthRepository {
    suspend fun register(
        name: String,
        email: String,
        password: String,
    ): Result<User, AuthValidationError>

    suspend fun login(
        email: String,
        password: String,
    ): Result<User, AuthValidationError>
}
