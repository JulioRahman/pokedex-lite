package com.juliorahman.pokedex.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juliorahman.pokedex.core.data.local.SessionManager
import com.juliorahman.pokedex.core.data.local.dao.UserDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val userDao: UserDao,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState = _uiState.asStateFlow()

    private val _event = MutableSharedFlow<ProfileEvent>()
    val event = _event.asSharedFlow()

    init {
        observeSession()
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.clearSession()
            _event.emit(ProfileEvent.LogoutSuccess)
        }
    }

    private fun observeSession() {
        viewModelScope.launch {
            sessionManager.getSession().collectLatest { email ->
                if (email.isNullOrBlank()) {
                    _uiState.update {
                        it.copy(
                            name = "",
                            email = "",
                            isLoading = false,
                        )
                    }
                    return@collectLatest
                }

                val user = userDao.getUserByEmail(email)
                _uiState.update {
                    it.copy(
                        name = user?.name.orEmpty(),
                        email = user?.email ?: email,
                        isLoading = false,
                    )
                }
            }
        }
    }
}

data class ProfileUiState(
    val name: String = "",
    val email: String = "",
    val isLoading: Boolean = true,
)

sealed interface ProfileEvent {
    data object LogoutSuccess : ProfileEvent
}
