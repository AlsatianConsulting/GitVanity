package dev.alsatianconsulting.gitvanity.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.alsatianconsulting.gitvanity.data.api.models.RepoResponse
import dev.alsatianconsulting.gitvanity.ui.viewmodel.AddRepoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRepoScreen(
    onNavigateToDashboard: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: AddRepoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.navigateToDashboard.collect { onNavigateToDashboard() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Repository") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search repositories...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true
            )

            when {
                uiState.isLoadingRepos -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                uiState.loadError != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(uiState.loadError!!, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = { viewModel.loadRepos() }) { Text("Retry") }
                    }
                }
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.filteredRepos, key = { it.id }) { repo ->
                        RepoPickerItem(
                            repo = repo,
                            isSaved = repo.id.toString() in uiState.savedRepoIds,
                            isAdding = uiState.isAdding,
                            onSelect = {
                                if (repo.id.toString() in uiState.savedRepoIds) viewModel.selectExisting(repo.id.toString())
                                else viewModel.addRepo(repo)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RepoPickerItem(
    repo: RepoResponse,
    isSaved: Boolean,
    isAdding: Boolean,
    onSelect: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (repo.private) {
                        Icon(Icons.Default.Lock, contentDescription = "Private",
                            modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.outline)
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(repo.fullName, style = MaterialTheme.typography.titleSmall)
                    if (isSaved) {
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Default.Check, contentDescription = "Saved",
                            modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
                if (!repo.description.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(repo.description, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline, maxLines = 2)
                }
                if (!repo.language.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    SuggestionChip(onClick = {},
                        label = { Text(repo.language, style = MaterialTheme.typography.labelSmall) })
                }
            }
            TextButton(onClick = onSelect, enabled = !isAdding) {
                Text(if (isSaved) "View" else "Add")
            }
        }
    }
}
