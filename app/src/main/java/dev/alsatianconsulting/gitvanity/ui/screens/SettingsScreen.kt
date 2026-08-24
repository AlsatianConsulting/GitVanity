package dev.alsatianconsulting.gitvanity.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.alsatianconsulting.gitvanity.BuildConfig
import dev.alsatianconsulting.gitvanity.ui.viewmodel.SettingsViewModel
import dev.alsatianconsulting.gitvanity.ui.viewmodel.UpdateCheckState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    val updateCheckState by viewModel.updateCheckState.collectAsState()
    val uriHandler = LocalUriHandler.current

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Remove token?") },
            text = { Text("This will sign you out and clear your stored GitHub token.") },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("GitHub Token", style = MaterialTheme.typography.titleMedium)
                    Text("Your Personal Access Token is stored securely using Android Keystore encryption.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Remove Token & Sign Out")
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("About", style = MaterialTheme.typography.titleMedium)
                    Text("GitVanity", style = MaterialTheme.typography.titleLarge)
                    Text("Version ${BuildConfig.VERSION_NAME}")
                    Text("(c) Alsatian Consulting, LLC 2026")
                    TextButton(
                        onClick = { uriHandler.openUri("https://github.com/AlsatianConsulting") },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("GitHub: https://github.com/AlsatianConsulting")
                    }
                    TextButton(
                        onClick = { uriHandler.openUri("https://www.alsatian.consulting") },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Website: https://www.alsatian.consulting")
                    }

                    Button(
                        onClick = viewModel::checkForUpdates,
                        enabled = updateCheckState != UpdateCheckState.Checking,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (updateCheckState == UpdateCheckState.Checking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Checking…")
                        } else {
                            Text("Check for Updates")
                        }
                    }

                    when (val state = updateCheckState) {
                        UpdateCheckState.UpToDate -> Text("You are running the latest version.")
                        UpdateCheckState.Failed -> Text(
                            "Unable to check for updates. Check your internet connection or try again later.",
                            color = MaterialTheme.colorScheme.error
                        )
                        is UpdateCheckState.UpdateAvailable -> {
                            Text("Current version: ${BuildConfig.VERSION_NAME}")
                            Text("Latest version: ${state.latestVersion}")
                            OutlinedButton(
                                onClick = { uriHandler.openUri(state.releaseUrl) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Open Release Page")
                            }
                        }
                        UpdateCheckState.Idle, UpdateCheckState.Checking -> Unit
                    }
                }
            }
        }
    }
}
