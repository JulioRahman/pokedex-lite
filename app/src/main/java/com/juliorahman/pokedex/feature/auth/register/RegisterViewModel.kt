package com.juliorahman.pokedex.feature.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juliorahman.pokedex.core.domain.common.Result
import com.juliorahman.pokedex.core.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<RegisterUiEffect>()
    val effect = _effect.asSharedFlow()

    fun onNameChange(name: String) {
        _uiState.update {
            it.copy(
                name = name,
                nameErrorRes = null,
            )
        }
    }

    fun onEmailChange(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                emailErrorRes = null,
            )
        }
    }

    fun onPasswordChange(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                passwordErrorRes = null,
                confirmPasswordErrorRes = null,
            )
        }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update {
            it.copy(
                confirmPassword = confirmPassword,
                confirmPasswordErrorRes = null,
            )
        }
    }

    fun register() {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                nameErrorRes = null,
                emailErrorRes = null,
                passwordErrorRes = null,
                confirmPasswordErrorRes = null,
            )
        }

        val state = _uiState.value

        _uiState.update {
            it.copy(isLoading = true)
        }

        viewModelScope.launch {
            val result = registerUseCase(
                name = state.name,
                email = state.email,
                password = state.password,
                confirmPassword = state.confirmPassword,
            )

            when (result) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false)
                    }
                    _effect.emit(RegisterUiEffect.NavigateBack)
                }

                is Result.Error -> {
                    val errors = result.error.toRegisterFieldErrors()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            nameErrorRes = errors.nameErrorRes,
                            emailErrorRes = errors.emailErrorRes,
                            passwordErrorRes = errors.passwordErrorRes,
                            confirmPasswordErrorRes = errors.confirmPasswordErrorRes,
                        )
                    }
                }
            }
        }
    }
}
