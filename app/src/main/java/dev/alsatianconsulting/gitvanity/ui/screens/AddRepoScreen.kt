package dev.alsatianconsulting.gitvanity.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.alsatianconsulting.gitvanity.data.api.models.RepoResponse
import dev.alsatianconsulting.gitvanity.ui.viewmodel.AddRepoViewModel
import dev.alsatianconsulting.gitvanity.ui.viewmodel.RepoFilter
import dev.alsatianconsulting.gitvanity.ui.viewmodel.RepoSortOrder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRepoScreen(
    onNavigateToDashboard: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: AddRepoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showSortMenu by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.navigateToDashboard.collect { onNavigateToDashboard() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Repositories") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.loadRepos() },
                        enabled = !uiState.isLoadingRepos
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh repositories")
                    }
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort")
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            RepoSortOrder.entries.forEach { order ->
                                val isSelected = uiState.sortOrder == order
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            RadioButton(selected = isSelected, onClick = null)
                                            Text(order.label, modifier = Modifier.weight(1f))
                                            if (isSelected) {
                                                Icon(
                                                    if (uiState.sortAscending) Icons.Default.ArrowUpward
                                                    else Icons.Default.ArrowDownward,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        viewModel.setSortOrder(order)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search by name, description, language…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RepoFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = uiState.filter == filter,
                        onClick = { viewModel.setFilter(filter) },
                        label = { Text(filter.label) }
                    )
                }
            }
            Spacer(Modifier.height(4.dp))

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
                uiState.displayedRepos.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (uiState.repos.isEmpty()) "No repositories found"
                        else "No repositories match your search",
                        color = MaterialTheme.colorScheme.outline,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                else -> LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.displayedRepos, key = { it.id }) { repo ->
                        val repoId = repo.id.toString()
                        val isSaved = repoId in uiState.savedRepoIds
                        RepoPickerItem(
                            repo = repo,
                            isSaved = isSaved,
                            onToggle = {
                                if (isSaved) viewModel.removeRepo(repoId)
                                else viewModel.addRepo(repo)
                            },
                            onView = { viewModel.viewRepo(repoId) }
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
    onToggle: () -> Unit,
    onView: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = isSaved, onCheckedChange = { onToggle() })
            Column(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (repo.private) {
                        Icon(Icons.Default.Lock, contentDescription = "Private",
                            modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.outline)
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(repo.fullName, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                }
                if (!repo.description.isNullOrBlank()) {
                    Text(repo.description, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline, maxLines = 2)
                }
                if (!repo.language.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(repo.language, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary)
                }
            }
            if (isSaved) {
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = onView) { Text("View") }
            }
        }
    }
}
