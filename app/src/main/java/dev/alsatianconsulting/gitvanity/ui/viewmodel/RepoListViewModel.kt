package dev.alsatianconsulting.gitvanity.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.alsatianconsulting.gitvanity.data.auth.AuthStore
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

enum class SavedRepoSortOrder(val label: String) {
    LAST_VIEWED("Last Viewed"),
    LAST_UPDATED("Last Updated"),
    NAME_AZ("Name A→Z"),
    DATE_ADDED("Date Added")
}

enum class SavedRepoFilter(val label: String) {
    ALL("All"),
    PUBLIC("Public"),
    PRIVATE("Private")
}

data class RepoListUiState(
    val allRepos: List<SavedRepo> = emptyList(),
    val searchQuery: String = "",
    val sortOrder: SavedRepoSortOrder = SavedRepoSortOrder.LAST_VIEWED,
    val sortAscending: Boolean = false,
    val filter: SavedRepoFilter = SavedRepoFilter.ALL
) {
    val displayedRepos: List<SavedRepo>
        get() {
            var list = allRepos

            if (searchQuery.isNotBlank()) {
                list = list.filter {
                    it.fullName.contains(searchQuery, ignoreCase = true) ||
                        it.owner.contains(searchQuery, ignoreCase = true) ||
                        it.name.contains(searchQuery, ignoreCase = true)
                }
            }

            list = when (filter) {
                SavedRepoFilter.PUBLIC -> list.filter { !it.isPrivate }
                SavedRepoFilter.PRIVATE -> list.filter { it.isPrivate }
                SavedRepoFilter.ALL -> list
            }

            val sorted = when (sortOrder) {
                SavedRepoSortOrder.LAST_VIEWED -> list.sortedWith(
                    compareByDescending<SavedRepo> { it.lastViewedAt ?: 0L }.thenByDescending { it.addedAt }
                )
                SavedRepoSortOrder.LAST_UPDATED -> list.sortedByDescending { it.updatedAt ?: "1970-01-01T00:00:00Z" }
                SavedRepoSortOrder.NAME_AZ -> list.sortedBy { it.fullName.lowercase() }
                SavedRepoSortOrder.DATE_ADDED -> list.sortedByDescending { it.addedAt }
            }
            return if (sortAscending) sorted.reversed() else sorted
        }
}

@HiltViewModel
class RepoListViewModel @Inject constructor(
    private val repository: GitHubInsightsRepository,
    private val authStore: AuthStore
) : ViewModel() {
    private val _uiState = MutableStateFlow(RepoListUiState())
    val uiState: StateFlow<RepoListUiState> = _uiState.asStateFlow()

    private val _navigateToDashboard = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val navigateToDashboard = _navigateToDashboard.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.savedRepos.collect { repos ->
                _uiState.update { it.copy(allRepos = repos) }
            }
        }
        viewModelScope.launch { repository.refreshUpdatedAt() }
    }

    fun setSearchQuery(query: String) = _uiState.update { it.copy(searchQuery = query) }

    fun setSortOrder(order: SavedRepoSortOrder) {
        _uiState.update {
            if (it.sortOrder == order) it.copy(sortAscending = !it.sortAscending)
            else it.copy(sortOrder = order, sortAscending = false)
        }
    }

    fun setFilter(filter: SavedRepoFilter) = _uiState.update { it.copy(filter = filter) }

    fun selectRepo(repo: SavedRepo) {
        viewModelScope.launch {
            authStore.setSelectedRepoId(repo.id)
            repository.updateLastViewed(repo.id)
            _navigateToDashboard.emit(Unit)
        }
    }

    fun deleteRepo(repo: SavedRepo) {
        viewModelScope.launch { repository.deleteRepo(repo) }
    }
}
