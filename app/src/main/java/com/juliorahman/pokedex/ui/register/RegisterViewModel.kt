package com.juliorahman.pokedex.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juliorahman.pokedex.domain.common.AuthValidationError
import com.juliorahman.pokedex.domain.common.Result
import com.juliorahman.pokedex.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name, nameError = null) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null) }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword, confirmPasswordError = null) }
    }

    fun register() {
        val state = _uiState.value

        if (state.password != state.confirmPassword) {
            _uiState.update { it.copy(confirmPasswordError = "Password tidak sama") }
            return
        }

        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val result = registerUseCase(state.name, state.email, state.password)

            _uiState.update { current ->
                when (result) {
                    is Result.Success -> current.copy(isLoading = false, isSuccess = true)
                    is Result.Error -> {
                        val errors = mapError(result.error)
                        current.copy(
                            isLoading = false,
                            nameError = errors.name,
                            emailError = errors.email,
                            passwordError = errors.password,
                        )
                    }
                }
            }
        }
    }

    private fun mapError(error: AuthValidationError): FieldErrors {
        return when (error) {
            AuthValidationError.EMPTY_NAME -> FieldErrors(name = "Nama tidak boleh kosong")
            AuthValidationError.EMPTY_EMAIL -> FieldErrors(email = "Email tidak boleh kosong")
            AuthValidationError.INVALID_EMAIL_FORMAT -> FieldErrors(email = "Format email tidak valid")
            AuthValidationError.EMAIL_ALREADY_REGISTERED -> FieldErrors(email = "Email sudah terdaftar")
            AuthValidationError.EMPTY_PASSWORD -> FieldErrors(password = "Password tidak boleh kosong")
            AuthValidationError.PASSWORD_TOO_SHORT -> FieldErrors(password = "Password minimal 6 karakter")
            AuthValidationError.INVALID_CREDENTIALS -> FieldErrors()
        }
    }
}

private data class FieldErrors(
    val name: String? = null,
    val email: String? = null,
    val password: String? = null,
)
