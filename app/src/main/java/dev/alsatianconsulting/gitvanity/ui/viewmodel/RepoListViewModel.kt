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
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RepoListViewModel @Inject constructor(
    private val repository: GitHubInsightsRepository,
    private val authStore: AuthStore
) : ViewModel() {
    private val _repos = MutableStateFlow<List<SavedRepo>>(emptyList())
    val repos: StateFlow<List<SavedRepo>> = _repos.asStateFlow()

    private val _navigateToDashboard = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val navigateToDashboard = _navigateToDashboard.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.savedRepos.collect { _repos.value = it }
        }
    }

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
