package dev.alsatianconsulting.gitvanity.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.alsatianconsulting.gitvanity.data.api.models.GitHubUser
import dev.alsatianconsulting.gitvanity.data.model.ApiResult
import dev.alsatianconsulting.gitvanity.data.repository.GitHubInsightsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class UserListType(val title: String) {
    STARGAZERS("Stargazers"),
    WATCHERS("Watchers"),
    FORKS("Forks")
}

data class UserListItem(
    val login: String,
    val subtitle: String? = null,
    val htmlUrl: String? = null
)

data class UsersUiState(
    val type: UserListType = UserListType.STARGAZERS,
    val repoFullName: String? = null,
    val users: ApiResult<List<UserListItem>> = ApiResult.Loading
)

@HiltViewModel
class UsersViewModel @Inject constructor(
    private val repository: GitHubInsightsRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val repoId: String = checkNotNull(savedStateHandle["repoId"])
    private val type: UserListType =
        UserListType.valueOf(checkNotNull(savedStateHandle["type"]))

    private val _uiState = MutableStateFlow(UsersUiState(type = type))
    val uiState: StateFlow<UsersUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.update { it.copy(users = ApiResult.Loading) }
        viewModelScope.launch {
            val repo = repository.getRepoById(repoId)
            if (repo == null) {
                _uiState.update { it.copy(users = ApiResult.Error("Repository not found")) }
                return@launch
            }
            _uiState.update { it.copy(repoFullName = repo.fullName) }
            val result = when (type) {
                UserListType.STARGAZERS ->
                    repository.getStargazers(repo.owner, repo.name, repo.id).mapUsers()
                UserListType.WATCHERS ->
                    repository.getWatchers(repo.owner, repo.name, repo.id).mapUsers()
                UserListType.FORKS ->
                    repository.getForks(repo.owner, repo.name, repo.id).mapResult { forks ->
                        forks.map { fork ->
                            UserListItem(
                                login = fork.owner?.login ?: fork.fullName.substringBefore('/'),
                                subtitle = fork.fullName,
                                htmlUrl = fork.htmlUrl
                            )
                        }
                    }
            }
            _uiState.update { it.copy(users = result) }
        }
    }

    private fun ApiResult<List<GitHubUser>>.mapUsers(): ApiResult<List<UserListItem>> =
        mapResult { users ->
            users.map { UserListItem(login = it.login, subtitle = it.name, htmlUrl = it.htmlUrl) }
        }

    private fun <T, R> ApiResult<T>.mapResult(transform: (T) -> R): ApiResult<R> = when (this) {
        is ApiResult.Success -> ApiResult.Success(transform(data), fromCache)
        is ApiResult.Error -> this
        is ApiResult.Loading -> ApiResult.Loading
        is ApiResult.Generating -> ApiResult.Generating
        is ApiResult.Forbidden -> ApiResult.Forbidden
        is ApiResult.NotFound -> ApiResult.NotFound
    }
}
