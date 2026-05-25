package dev.alsatianconsulting.gitvanity.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.alsatianconsulting.gitvanity.data.api.models.RepoResponse
import dev.alsatianconsulting.gitvanity.data.auth.AuthStore
import dev.alsatianconsulting.gitvanity.data.model.ApiResult
import dev.alsatianconsulting.gitvanity.data.model.SavedRepo
import dev.alsatianconsulting.gitvanity.data.repository.GitHubInsightsRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddRepoUiState(
    val repos: List<RepoResponse> = emptyList(),
    val savedRepoIds: Set<String> = emptySet(),
    val searchQuery: String = "",
    val isLoadingRepos: Boolean = false,
    val loadError: String? = null,
    val isAdding: Boolean = false
) {
    val filteredRepos: List<RepoResponse>
        get() = if (searchQuery.isBlank()) repos
        else repos.filter {
            it.fullName.contains(searchQuery, ignoreCase = true) ||
                it.description?.contains(searchQuery, ignoreCase = true) == true
        }
}

@HiltViewModel
class AddRepoViewModel @Inject constructor(
    private val repository: GitHubInsightsRepository,
    private val authStore: AuthStore
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddRepoUiState())
    val uiState: StateFlow<AddRepoUiState> = _uiState.asStateFlow()

    private val _navigateToDashboard = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val navigateToDashboard = _navigateToDashboard.asSharedFlow()

    init {
        loadRepos()
        viewModelScope.launch {
            repository.savedRepos.collect { repos ->
                _uiState.update { it.copy(savedRepoIds = repos.map { r -> r.id }.toSet()) }
            }
        }
    }

    fun loadRepos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingRepos = true, loadError = null) }
            when (val result = repository.getUserRepos()) {
                is ApiResult.Success -> _uiState.update { it.copy(repos = result.data, isLoadingRepos = false) }
                is ApiResult.Error -> _uiState.update { it.copy(loadError = result.message, isLoadingRepos = false) }
                else -> _uiState.update { it.copy(isLoadingRepos = false) }
            }
        }
    }

    fun setSearchQuery(query: String) = _uiState.update { it.copy(searchQuery = query) }

    fun addRepo(repo: RepoResponse) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAdding = true) }
            val savedRepo = SavedRepo(
                id = repo.id.toString(),
                owner = repo.owner?.login ?: repo.fullName.substringBefore("/"),
                name = repo.name,
                fullName = repo.fullName,
                isPrivate = repo.private,
                addedAt = System.currentTimeMillis(),
                lastViewedAt = null
            )
            repository.addRepo(savedRepo)
            authStore.setSelectedRepoId(savedRepo.id)
            _uiState.update { it.copy(isAdding = false) }
            _navigateToDashboard.emit(Unit)
        }
    }

    fun selectExisting(repoId: String) {
        viewModelScope.launch {
            authStore.setSelectedRepoId(repoId)
            repository.updateLastViewed(repoId)
            _navigateToDashboard.emit(Unit)
        }
    }
}
