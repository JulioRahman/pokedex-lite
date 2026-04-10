package com.juliorahman.pokedex.core.domain.usecase

import com.juliorahman.pokedex.core.domain.common.AuthValidationError
import com.juliorahman.pokedex.core.domain.common.Result
import com.juliorahman.pokedex.core.domain.common.isValidEmail
import com.juliorahman.pokedex.core.domain.common.normalizeEmail
import com.juliorahman.pokedex.core.domain.model.User
import com.juliorahman.pokedex.core.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
    ): Result<User, List<AuthValidationError>> {
        val trimmedName = name.trim()
        val normalizedEmail = normalizeEmail(email)
        val errors = buildList {
            if (trimmedName.isBlank())
                add(AuthValidationError.EMPTY_NAME)

            if (normalizedEmail.isBlank())
                add(AuthValidationError.EMPTY_EMAIL)
            else {
                if (!isValidEmail(normalizedEmail))
                    add(AuthValidationError.INVALID_EMAIL_FORMAT)
            }

            if (password.isBlank())
                add(AuthValidationError.EMPTY_PASSWORD)
            if (confirmPassword.isBlank())
                add(AuthValidationError.EMPTY_CONFIRM_PASSWORD)
            if (password.isNotBlank() && password.length < 6)
                add(AuthValidationError.PASSWORD_TOO_SHORT)
            if (
                password.isNotBlank() &&
                confirmPassword.isNotBlank() &&
                password != confirmPassword
            ) {
                add(AuthValidationError.PASSWORD_MISMATCH)
            }
        }
        if (errors.isNotEmpty()) return Result.Error(errors)

        return when (val result = authRepository.register(trimmedName, normalizedEmail, password)) {
            is Result.Success -> result
            is Result.Error -> Result.Error(listOf(result.error))
        }
    }
}
