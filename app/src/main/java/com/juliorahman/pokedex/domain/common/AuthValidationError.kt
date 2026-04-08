package com.juliorahman.pokedex.domain.common

enum class AuthValidationError {
    EMPTY_NAME,
    EMPTY_EMAIL,
    INVALID_EMAIL_FORMAT,
    EMPTY_PASSWORD,
    PASSWORD_TOO_SHORT,
    PASSWORD_MISMATCH,
    EMAIL_ALREADY_REGISTERED,
    INVALID_CREDENTIALS
}
