package dev.alsatianconsulting.gitvanity.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import dev.alsatianconsulting.gitvanity.data.model.ApiResult
import dev.alsatianconsulting.gitvanity.ui.viewmodel.UserListItem
import dev.alsatianconsulting.gitvanity.ui.viewmodel.UserListType
import dev.alsatianconsulting.gitvanity.ui.viewmodel.UsersViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersScreen(
    onBack: () -> Unit,
    viewModel: UsersViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(uiState.type.title)
                        uiState.repoFullName?.let {
                            Text(it, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val result = uiState.users) {
                is ApiResult.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is ApiResult.Error -> CenteredMessage(result.message, error = true)
                is ApiResult.Forbidden -> CenteredMessage("Access denied for this repository.", error = true)
                is ApiResult.NotFound -> CenteredMessage("Not available for this repository.")
                is ApiResult.Generating -> CenteredMessage("GitHub is computing this data…")
                is ApiResult.Success -> {
                    val users = result.data
                    if (users.isEmpty()) {
                        CenteredMessage(emptyMessage(uiState.type))
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            if (result.fromCache) {
                                item {
                                    Text(
                                        "Cached",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            itemsIndexed(users) { index, user ->
                                UserRow(user, onOpen = { url ->
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                                    }
                                })
                                if (index < users.lastIndex) HorizontalDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserRow(user: UserListItem, onOpen: (String) -> Unit) {
    val clickable = user.htmlUrl != null
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (clickable) Modifier.clickable { onOpen(user.htmlUrl!!) } else Modifier
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(user.login, style = MaterialTheme.typography.bodyLarge)
            if (!user.subtitle.isNullOrBlank() && user.subtitle != user.login) {
                Text(
                    user.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
        if (clickable) {
            Icon(
                Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open on GitHub",
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
private fun BoxScope.CenteredMessage(message: String, error: Boolean = false) {
    Text(
        message,
        modifier = Modifier.align(Alignment.Center).padding(24.dp),
        color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
        style = MaterialTheme.typography.bodyMedium
    )
}

private fun emptyMessage(type: UserListType): String = when (type) {
    UserListType.STARGAZERS -> "No stargazers yet"
    UserListType.WATCHERS -> "No watchers yet"
    UserListType.FORKS -> "No forks yet"
}
