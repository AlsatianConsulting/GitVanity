package dev.alsatianconsulting.gitvanity.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.alsatianconsulting.gitvanity.data.api.models.*
import dev.alsatianconsulting.gitvanity.data.auth.AuthStore
import dev.alsatianconsulting.gitvanity.data.model.ApiResult
import dev.alsatianconsulting.gitvanity.data.model.SavedRepo
import dev.alsatianconsulting.gitvanity.data.repository.GitHubInsightsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val selectedRepo: SavedRepo? = null,
    val allRepos: List<SavedRepo> = emptyList(),
    val repoIdSettled: Boolean = false,
    val details: ApiResult<RepoDetails> = ApiResult.Loading,
    val trafficViews: ApiResult<TrafficViews> = ApiResult.Loading,
    val trafficClones: ApiResult<TrafficClones> = ApiResult.Loading,
    val popularPaths: ApiResult<List<PopularPath>> = ApiResult.Loading,
    val popularReferrers: ApiResult<List<PopularReferrer>> = ApiResult.Loading,
    val commitActivity: ApiResult<List<CommitActivity>> = ApiResult.Loading,
    val contributors: ApiResult<List<Contributor>> = ApiResult.Loading,
    val languages: ApiResult<Map<String, Long>> = ApiResult.Loading,
    val communityProfile: ApiResult<CommunityProfile> = ApiResult.Loading,
    val forks: ApiResult<List<ForkResponse>> = ApiResult.Loading
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: GitHubInsightsRepository,
    private val authStore: AuthStore
) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var statsPollingJob: Job? = null

    init {
        viewModelScope.launch {
            launch {
                repository.savedRepos.collect { repos ->
                    _uiState.update { it.copy(allRepos = repos) }
                }
            }
            launch {
                authStore.selectedRepoId.collect { repoId ->
                    if (repoId != null) {
                        val repo = repository.getRepoById(repoId)
                        _uiState.update { it.copy(selectedRepo = repo, repoIdSettled = true) }
                        if (repo != null) loadAllData(repo)
                    } else {
                        _uiState.update { it.copy(selectedRepo = null, repoIdSettled = true) }
                    }
                }
            }
        }
    }

    fun refresh() {
        _uiState.value.selectedRepo?.let { loadAllData(it) }
    }

    private fun loadAllData(repo: SavedRepo) {
        statsPollingJob?.cancel()
        _uiState.update {
            it.copy(
                details = ApiResult.Loading,
                trafficViews = ApiResult.Loading,
                trafficClones = ApiResult.Loading,
                popularPaths = ApiResult.Loading,
                popularReferrers = ApiResult.Loading,
                commitActivity = ApiResult.Loading,
                contributors = ApiResult.Loading,
                languages = ApiResult.Loading,
                communityProfile = ApiResult.Loading,
                forks = ApiResult.Loading
            )
        }
        viewModelScope.launch {
            coroutineScope {
                launch { _uiState.update { it.copy(details = repository.getRepoDetails(repo.owner, repo.name, repo.id)) } }
                launch { _uiState.update { it.copy(trafficViews = repository.getTrafficViews(repo.owner, repo.name, repo.id)) } }
                launch { _uiState.update { it.copy(trafficClones = repository.getTrafficClones(repo.owner, repo.name, repo.id)) } }
                launch { _uiState.update { it.copy(popularPaths = repository.getPopularPaths(repo.owner, repo.name, repo.id)) } }
                launch { _uiState.update { it.copy(popularReferrers = repository.getPopularReferrers(repo.owner, repo.name, repo.id)) } }
                launch { _uiState.update { it.copy(commitActivity = repository.getCommitActivity(repo.owner, repo.name, repo.id)) } }
                launch { _uiState.update { it.copy(contributors = repository.getContributors(repo.owner, repo.name, repo.id)) } }
                launch { _uiState.update { it.copy(languages = repository.getLanguages(repo.owner, repo.name, repo.id)) } }
                launch { _uiState.update { it.copy(communityProfile = repository.getCommunityProfile(repo.owner, repo.name, repo.id)) } }
                launch { _uiState.update { it.copy(forks = repository.getForks(repo.owner, repo.name, repo.id)) } }
            }
            // GitHub stats endpoints return 202 while computing; retry every 15s for up to 3 minutes.
            statsPollingJob = viewModelScope.launch {
                repeat(12) {
                    delay(15_000)
                    val state = _uiState.value
                    val pollCommit = state.commitActivity is ApiResult.Generating
                    val pollContrib = state.contributors is ApiResult.Generating
                    if (!pollCommit && !pollContrib) return@launch
                    coroutineScope {
                        if (pollCommit) launch {
                            _uiState.update { it.copy(commitActivity = repository.getCommitActivity(repo.owner, repo.name, repo.id)) }
                        }
                        if (pollContrib) launch {
                            _uiState.update { it.copy(contributors = repository.getContributors(repo.owner, repo.name, repo.id)) }
                        }
                    }
                }
            }
        }
    }
}
