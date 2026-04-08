package com.juliorahman.pokedex.domain.usecase

import com.juliorahman.pokedex.domain.common.AuthValidationError
import com.juliorahman.pokedex.domain.common.Result
import com.juliorahman.pokedex.domain.common.isValidEmail
import com.juliorahman.pokedex.domain.model.User
import com.juliorahman.pokedex.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
    ): Result<User, AuthValidationError> {
        val error = when {
            name.isBlank() ->
                AuthValidationError.EMPTY_NAME

            email.isBlank() ->
                AuthValidationError.EMPTY_EMAIL

            !isValidEmail(email) ->
                AuthValidationError.INVALID_EMAIL_FORMAT

            password.isBlank() ->
                AuthValidationError.EMPTY_PASSWORD

            password.length < 6 ->
                AuthValidationError.PASSWORD_TOO_SHORT

            password != confirmPassword ->
                AuthValidationError.PASSWORD_MISMATCH

            else -> null
        }
        if (error != null) return Result.Error(error)

        return authRepository.register(name, email, password)
    }
}
