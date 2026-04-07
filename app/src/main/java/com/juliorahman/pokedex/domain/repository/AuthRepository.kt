package com.juliorahman.pokedex.domain.repository

import com.juliorahman.pokedex.domain.common.AuthValidationError
import com.juliorahman.pokedex.domain.common.Result
import com.juliorahman.pokedex.domain.model.User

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
