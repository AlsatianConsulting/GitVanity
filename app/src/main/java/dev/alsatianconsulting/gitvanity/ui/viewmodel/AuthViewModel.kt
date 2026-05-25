package dev.alsatianconsulting.gitvanity.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.alsatianconsulting.gitvanity.data.auth.AuthStore
import dev.alsatianconsulting.gitvanity.data.repository.GitHubInsightsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authStore: AuthStore,
    private val repository: GitHubInsightsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _hasToken = MutableStateFlow(authStore.getToken() != null)
    val hasToken: StateFlow<Boolean> = _hasToken.asStateFlow()

    fun saveToken(token: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val success = repository.verifyToken(token)
            if (success) {
                _hasToken.value = true
                _uiState.value = AuthUiState(isSuccess = true)
            } else {
                _uiState.value = AuthUiState(error = "Invalid token or network error")
            }
        }
    }

    fun clearToken() {
        authStore.clearToken()
        _hasToken.value = false
    }
}
