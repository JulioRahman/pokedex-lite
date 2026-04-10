package com.juliorahman.pokedex.feature.auth.login

import androidx.annotation.StringRes
import com.juliorahman.pokedex.R
import com.juliorahman.pokedex.core.domain.common.AuthValidationError

data class LoginFieldErrors(
    @param:StringRes val emailErrorRes: Int? = null,
    @param:StringRes val passwordErrorRes: Int? = null,
    @param:StringRes val generalErrorRes: Int? = null,
)

fun List<AuthValidationError>.toLoginFieldErrors(): LoginFieldErrors =
    fold(LoginFieldErrors()) { acc, error ->
        val field = error.toLoginFieldError()
        acc.copy(
            emailErrorRes = acc.emailErrorRes ?: field.emailErrorRes,
            passwordErrorRes = acc.passwordErrorRes ?: field.passwordErrorRes,
            generalErrorRes = acc.generalErrorRes ?: field.generalErrorRes,
        )
    }

private fun AuthValidationError.toLoginFieldError(): LoginFieldErrors =
    when (this) {
        AuthValidationError.EMPTY_EMAIL ->
            LoginFieldErrors(emailErrorRes = R.string.error_email_empty)

        AuthValidationError.INVALID_EMAIL_FORMAT ->
            LoginFieldErrors(emailErrorRes = R.string.error_email_invalid_format)

        AuthValidationError.EMPTY_PASSWORD ->
            LoginFieldErrors(passwordErrorRes = R.string.error_password_empty)

        AuthValidationError.INVALID_CREDENTIALS ->
            LoginFieldErrors(generalErrorRes = R.string.error_invalid_credentials)

        AuthValidationError.EMPTY_NAME,
        AuthValidationError.EMPTY_CONFIRM_PASSWORD,
        AuthValidationError.PASSWORD_TOO_SHORT,
        AuthValidationError.PASSWORD_MISMATCH,
        AuthValidationError.EMAIL_ALREADY_REGISTERED,
            -> LoginFieldErrors()
    }
