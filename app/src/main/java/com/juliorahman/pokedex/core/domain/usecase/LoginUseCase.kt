package com.juliorahman.pokedex.core.domain.usecase

import com.juliorahman.pokedex.core.domain.common.AuthValidationError
import com.juliorahman.pokedex.core.domain.common.Result
import com.juliorahman.pokedex.core.domain.common.isValidEmail
import com.juliorahman.pokedex.core.domain.model.User
import com.juliorahman.pokedex.core.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        email: String,
        password: String,
    ): Result<User, AuthValidationError> {
        val error = when {
            email.isBlank() ->
                AuthValidationError.EMPTY_EMAIL

            !isValidEmail(email) ->
                AuthValidationError.INVALID_EMAIL_FORMAT

            password.isBlank() ->
                AuthValidationError.EMPTY_PASSWORD

            else -> null
        }
        if (error != null) return Result.Error(error)

        return authRepository.login(email, password)
    }

}
