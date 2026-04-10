package com.juliorahman.pokedex.feature.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juliorahman.pokedex.core.data.local.SessionManager
import com.juliorahman.pokedex.core.domain.common.Result
import com.juliorahman.pokedex.core.domain.usecase.LoginUseCase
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
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<LoginUiEffect>()
    val effect = _effect.asSharedFlow()

    fun onEmailChange(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                emailErrorRes = null,
                generalErrorRes = null,
            )
        }
    }

    fun onPasswordChange(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                passwordErrorRes = null,
                generalErrorRes = null,
            )
        }
    }

    fun login() {
        if (_uiState.value.isLoading) return

        val state = _uiState.value
        _uiState.update {
            it.copy(
                isLoading = true,
                emailErrorRes = null,
                passwordErrorRes = null,
                generalErrorRes = null,
            )
        }

        viewModelScope.launch {
            val result = loginUseCase(state.email, state.password)

            when (result) {
                is Result.Success -> {
                    sessionManager.saveSession(result.data.email)
                    _uiState.update {
                        it.copy(isLoading = false)
                    }
                    _effect.emit(LoginUiEffect.NavigateToHome)
                }

                is Result.Error -> {
                    val errors = result.error.toLoginFieldErrors()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            emailErrorRes = errors.emailErrorRes,
                            passwordErrorRes = errors.passwordErrorRes,
                            generalErrorRes = errors.generalErrorRes,
                        )
                    }
                }
            }
        }
    }
}
