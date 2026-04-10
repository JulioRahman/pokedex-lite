package com.juliorahman.pokedex.core.domain.usecase

import com.juliorahman.pokedex.core.domain.common.AuthValidationError
import com.juliorahman.pokedex.core.domain.common.Result
import com.juliorahman.pokedex.core.domain.common.isValidEmail
import com.juliorahman.pokedex.core.domain.common.normalizeEmail
import com.juliorahman.pokedex.core.domain.model.User
import com.juliorahman.pokedex.core.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        email: String,
        password: String,
    ): Result<User, List<AuthValidationError>> {
        val normalizedEmail = normalizeEmail(email)
        val errors = buildList {
            if (normalizedEmail.isBlank())
                add(AuthValidationError.EMPTY_EMAIL)
            else {
                if (!isValidEmail(normalizedEmail))
                    add(AuthValidationError.INVALID_EMAIL_FORMAT)
            }

            if (password.isBlank())
                add(AuthValidationError.EMPTY_PASSWORD)
        }
        if (errors.isNotEmpty()) return Result.Error(errors)

        return when (val result = authRepository.login(normalizedEmail, password)) {
            is Result.Success -> result
            is Result.Error -> Result.Error(listOf(result.error))
        }
    }
}
