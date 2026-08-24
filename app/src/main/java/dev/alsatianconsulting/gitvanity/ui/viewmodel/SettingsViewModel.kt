package dev.alsatianconsulting.gitvanity.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.alsatianconsulting.gitvanity.BuildConfig
import dev.alsatianconsulting.gitvanity.data.api.GitHubApi
import dev.alsatianconsulting.gitvanity.util.VersionComparator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data object UpToDate : UpdateCheckState
    data class UpdateAvailable(val latestVersion: String, val releaseUrl: String) : UpdateCheckState
    data object Failed : UpdateCheckState
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val api: GitHubApi
) : ViewModel() {
    private val _updateCheckState = MutableStateFlow<UpdateCheckState>(UpdateCheckState.Idle)
    val updateCheckState: StateFlow<UpdateCheckState> = _updateCheckState.asStateFlow()

    fun checkForUpdates() {
        if (_updateCheckState.value == UpdateCheckState.Checking) return

        viewModelScope.launch {
            _updateCheckState.value = UpdateCheckState.Checking
            _updateCheckState.value = try {
                val response = api.getLatestRelease(
                    BuildConfig.PRODUCTION_GITHUB_OWNER,
                    BuildConfig.PRODUCTION_GITHUB_REPOSITORY
                )
                val release = response.body()
                if (!response.isSuccessful || release == null) {
                    UpdateCheckState.Failed
                } else if (VersionComparator.isNewer(release.tagName, BuildConfig.VERSION_NAME)) {
                    UpdateCheckState.UpdateAvailable(
                        latestVersion = release.tagName.removePrefix("v"),
                        releaseUrl = release.htmlUrl
                    )
                } else {
                    UpdateCheckState.UpToDate
                }
            } catch (_: Exception) {
                UpdateCheckState.Failed
            }
        }
    }
}
