package com.juliorahman.pokedex.feature.auth.register

import androidx.annotation.StringRes
import com.juliorahman.pokedex.R
import com.juliorahman.pokedex.core.domain.common.AuthValidationError

data class RegisterFieldErrors(
    @param:StringRes val nameErrorRes: Int? = null,
    @param:StringRes val emailErrorRes: Int? = null,
    @param:StringRes val passwordErrorRes: Int? = null,
    @param:StringRes val confirmPasswordErrorRes: Int? = null,
)

fun List<AuthValidationError>.toRegisterFieldErrors(): RegisterFieldErrors =
    fold(RegisterFieldErrors()) { acc, error ->
        val field = error.toRegisterFieldError()
        acc.copy(
            nameErrorRes = acc.nameErrorRes ?: field.nameErrorRes,
            emailErrorRes = acc.emailErrorRes ?: field.emailErrorRes,
            passwordErrorRes = acc.passwordErrorRes ?: field.passwordErrorRes,
            confirmPasswordErrorRes = acc.confirmPasswordErrorRes ?: field.confirmPasswordErrorRes,
        )
    }

private fun AuthValidationError.toRegisterFieldError(): RegisterFieldErrors =
    when (this) {
        AuthValidationError.EMPTY_NAME ->
            RegisterFieldErrors(nameErrorRes = R.string.error_name_empty)

        AuthValidationError.EMPTY_EMAIL ->
            RegisterFieldErrors(emailErrorRes = R.string.error_email_empty)

        AuthValidationError.INVALID_EMAIL_FORMAT ->
            RegisterFieldErrors(emailErrorRes = R.string.error_email_invalid_format)

        AuthValidationError.EMAIL_ALREADY_REGISTERED ->
            RegisterFieldErrors(emailErrorRes = R.string.error_email_registered)

        AuthValidationError.EMPTY_PASSWORD ->
            RegisterFieldErrors(passwordErrorRes = R.string.error_password_empty)

        AuthValidationError.EMPTY_CONFIRM_PASSWORD ->
            RegisterFieldErrors(confirmPasswordErrorRes = R.string.error_confirm_password_empty)

        AuthValidationError.PASSWORD_TOO_SHORT ->
            RegisterFieldErrors(passwordErrorRes = R.string.error_password_too_short)

        AuthValidationError.PASSWORD_MISMATCH ->
            RegisterFieldErrors(confirmPasswordErrorRes = R.string.error_password_mismatch)

        AuthValidationError.INVALID_CREDENTIALS ->
            RegisterFieldErrors()
    }
