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

enum class RepoSortOrder(val label: String) {
    UPDATED("Recently Updated"),
    NAME_AZ("Name A→Z"),
    STARS("Most Stars"),
    SAVED_FIRST("In List First")
}

enum class RepoFilter(val label: String) {
    ALL("All"),
    IN_LIST("In List"),
    PUBLIC("Public"),
    PRIVATE("Private")
}

data class AddRepoUiState(
    val repos: List<RepoResponse> = emptyList(),
    val savedRepoIds: Set<String> = emptySet(),
    val searchQuery: String = "",
    val sortOrder: RepoSortOrder = RepoSortOrder.UPDATED,
    val sortAscending: Boolean = false,
    val filter: RepoFilter = RepoFilter.ALL,
    val isLoadingRepos: Boolean = false,
    val loadError: String? = null
) {
    val displayedRepos: List<RepoResponse>
        get() {
            var list = repos

            if (searchQuery.isNotBlank()) {
                list = list.filter {
                    it.fullName.contains(searchQuery, ignoreCase = true) ||
                        it.description?.contains(searchQuery, ignoreCase = true) == true ||
                        it.language?.contains(searchQuery, ignoreCase = true) == true
                }
            }

            list = when (filter) {
                RepoFilter.IN_LIST -> list.filter { it.id.toString() in savedRepoIds }
                RepoFilter.PUBLIC -> list.filter { !it.private }
                RepoFilter.PRIVATE -> list.filter { it.private }
                RepoFilter.ALL -> list
            }

            val sorted = when (sortOrder) {
                RepoSortOrder.UPDATED -> list
                RepoSortOrder.NAME_AZ -> list.sortedBy { it.fullName.lowercase() }
                RepoSortOrder.STARS -> list.sortedByDescending { it.stargazersCount }
                RepoSortOrder.SAVED_FIRST -> list.sortedWith(
                    compareByDescending<RepoResponse> { it.id.toString() in savedRepoIds }
                        .thenBy { it.fullName.lowercase() }
                )
            }
            return if (sortAscending) sorted.reversed() else sorted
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

    fun setSortOrder(order: RepoSortOrder) {
        _uiState.update {
            if (it.sortOrder == order) it.copy(sortAscending = !it.sortAscending)
            else it.copy(sortOrder = order, sortAscending = false)
        }
    }

    fun setFilter(filter: RepoFilter) = _uiState.update { it.copy(filter = filter) }

    fun addRepo(repo: RepoResponse) {
        viewModelScope.launch {
            repository.addRepo(
                SavedRepo(
                    id = repo.id.toString(),
                    owner = repo.owner?.login ?: repo.fullName.substringBefore("/"),
                    name = repo.name,
                    fullName = repo.fullName,
                    isPrivate = repo.private,
                    addedAt = System.currentTimeMillis(),
                    lastViewedAt = null,
                    updatedAt = repo.updatedAt
                )
            )
        }
    }

    fun removeRepo(repoId: String) {
        viewModelScope.launch {
            repository.getRepoById(repoId)?.let { repository.deleteRepo(it) }
        }
    }

    fun viewRepo(repoId: String) {
        viewModelScope.launch {
            authStore.setSelectedRepoId(repoId)
            repository.updateLastViewed(repoId)
            _navigateToDashboard.emit(Unit)
        }
    }
}
