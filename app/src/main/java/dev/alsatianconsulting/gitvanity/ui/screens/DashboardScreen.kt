package dev.alsatianconsulting.gitvanity.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import androidx.compose.foundation.clickable
import dev.alsatianconsulting.gitvanity.data.api.models.*
import dev.alsatianconsulting.gitvanity.ui.components.ApiResultCard
import dev.alsatianconsulting.gitvanity.ui.viewmodel.DashboardViewModel
import dev.alsatianconsulting.gitvanity.ui.viewmodel.UserListType
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNoRepo: () -> Unit,
    onNavigateToRepoList: () -> Unit,
    onAddRepo: () -> Unit,
    onSettings: () -> Unit,
    onViewUsers: (repoId: String, type: UserListType) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.repoIdSettled, uiState.allRepos, uiState.selectedRepo) {
        if (uiState.repoIdSettled && uiState.allRepos.isNotEmpty() && uiState.selectedRepo == null) {
            onNoRepo()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.selectedRepo?.fullName ?: "Dashboard") },
                actions = {
                    IconButton(onClick = onNavigateToRepoList) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Repositories")
                    }
                    IconButton(onClick = onAddRepo) {
                        Icon(Icons.Default.Add, contentDescription = "Add repository")
                    }
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OverviewCard(
                    uiState.details,
                    onViewUsers = { type ->
                        uiState.selectedRepo?.let { onViewUsers(it.id, type) }
                    }
                )
            }
            item { TrafficViewsCard(uiState.trafficViews) }
            item { TrafficClonesCard(uiState.trafficClones) }
            item { PopularPathsCard(uiState.popularPaths) }
            item { PopularReferrersCard(uiState.popularReferrers) }
            item { CommitActivityCard(uiState.commitActivity) }
            item { ContributorsCard(uiState.contributors) }
            item { ForksCard(uiState.forks) }
            item { LanguagesCard(uiState.languages) }
            item { CommunityProfileCard(uiState.communityProfile) }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun OverviewCard(
    result: dev.alsatianconsulting.gitvanity.data.model.ApiResult<RepoDetails>,
    onViewUsers: (UserListType) -> Unit
) {
    ApiResultCard("Overview", result) { details ->
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (!details.description.isNullOrBlank()) {
                Text(details.description, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(4.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatItem("Stars", details.stargazersCount.toString(),
                    onClick = { onViewUsers(UserListType.STARGAZERS) })
                StatItem("Forks", details.forksCount.toString(),
                    onClick = { onViewUsers(UserListType.FORKS) })
                StatItem("Issues", details.openIssuesCount.toString())
                StatItem("Watchers", details.watchersCount.toString(),
                    onClick = { onViewUsers(UserListType.WATCHERS) })
            }
            if (!details.language.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text("Language: ${details.language}", style = MaterialTheme.typography.bodySmall)
            }
            details.license?.let {
                Text("License: ${it.name}", style = MaterialTheme.typography.bodySmall)
            }
            Text("Branch: ${details.defaultBranch}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun TrafficViewsCard(result: dev.alsatianconsulting.gitvanity.data.model.ApiResult<TrafficViews>) {
    ApiResultCard("Visitors", result) { data ->
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatItem("Total views (14d)", data.count.toString())
                StatItem("Unique visitors (14d)", data.uniques.toString())
            }
            if (data.views.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                val producer = remember { CartesianChartModelProducer() }
                LaunchedEffect(data) {
                    producer.runTransaction {
                        lineSeries {
                            series(data.views.map { it.count.toFloat() })
                            series(data.views.map { it.uniques.toFloat() })
                        }
                    }
                }
                CartesianChartHost(
                    chart = rememberCartesianChart(rememberLineCartesianLayer()),
                    modelProducer = producer,
                    modifier = Modifier.fillMaxWidth().height(120.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    LegendDot("Total views", MaterialTheme.colorScheme.primary)
                    LegendDot("Unique visitors", MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
private fun TrafficClonesCard(result: dev.alsatianconsulting.gitvanity.data.model.ApiResult<TrafficClones>) {
    ApiResultCard("Git Clones", result) { data ->
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatItem("Clones (14d)", data.count.toString())
                StatItem("Unique cloners (14d)", data.uniques.toString())
            }
            if (data.clones.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                val producer = remember { CartesianChartModelProducer() }
                LaunchedEffect(data) {
                    producer.runTransaction {
                        lineSeries {
                            series(data.clones.map { it.count.toFloat() })
                            series(data.clones.map { it.uniques.toFloat() })
                        }
                    }
                }
                CartesianChartHost(
                    chart = rememberCartesianChart(rememberLineCartesianLayer()),
                    modelProducer = producer,
                    modifier = Modifier.fillMaxWidth().height(120.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    LegendDot("Clones", MaterialTheme.colorScheme.primary)
                    LegendDot("Unique cloners", MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
private fun PopularPathsCard(result: dev.alsatianconsulting.gitvanity.data.model.ApiResult<List<PopularPath>>) {
    ApiResultCard("Popular Paths", result) { paths ->
        if (paths.isEmpty()) {
            Text("No data yet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                paths.take(5).forEach { path ->
                    Row {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(path.path, style = MaterialTheme.typography.bodySmall)
                            Text(path.title, style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline)
                        }
                        Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                            Text("${path.count} views", style = MaterialTheme.typography.bodySmall)
                            Text("${path.uniques} unique", style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline)
                        }
                    }
                    if (path != paths.take(5).last()) HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun PopularReferrersCard(result: dev.alsatianconsulting.gitvanity.data.model.ApiResult<List<PopularReferrer>>) {
    ApiResultCard("Popular Referrers", result) { referrers ->
        if (referrers.isEmpty()) {
            Text("No data yet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                referrers.take(5).forEach { ref ->
                    Row {
                        Text(ref.referrer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Text("${ref.count} (${ref.uniques} unique)", style = MaterialTheme.typography.bodySmall)
                    }
                    if (ref != referrers.take(5).last()) HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun CommitActivityCard(result: dev.alsatianconsulting.gitvanity.data.model.ApiResult<List<CommitActivity>>) {
    ApiResultCard("Commit Activity (52 weeks)", result) { weeks ->
        val totals = weeks.map { it.total.toFloat() }
        if (totals.any { it > 0 }) {
            val producer = remember { CartesianChartModelProducer() }
            LaunchedEffect(weeks) {
                producer.runTransaction { columnSeries { series(totals) } }
            }
            CartesianChartHost(
                chart = rememberCartesianChart(rememberColumnCartesianLayer()),
                modelProducer = producer,
                modifier = Modifier.fillMaxWidth().height(140.dp)
            )
        } else {
            Text("No commits in the last 52 weeks", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
private fun ContributorsCard(result: dev.alsatianconsulting.gitvanity.data.model.ApiResult<List<Contributor>>) {
    ApiResultCard("Contributors", result) { contributors ->
        if (contributors.isEmpty()) {
            Text("No contributors found", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                contributors.sortedByDescending { it.total }.take(10).forEach { c ->
                    Row {
                        Text(c.author?.login ?: "Unknown", style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f))
                        Text("${c.total} commits", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun ForksCard(result: dev.alsatianconsulting.gitvanity.data.model.ApiResult<List<dev.alsatianconsulting.gitvanity.data.api.models.ForkResponse>>) {
    ApiResultCard("Forks", result) { forks ->
        if (forks.isEmpty()) {
            Text("No forks yet", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${forks.size} most recent fork${if (forks.size != 1) "s" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline)
                forks.forEach { fork ->
                    val date = try {
                        Instant.parse(fork.createdAt)
                            .atZone(ZoneOffset.UTC)
                            .format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
                    } catch (_: Exception) { fork.createdAt }
                    Row {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(fork.fullName, style = MaterialTheme.typography.bodySmall)
                            Text("Forked $date", style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline)
                        }
                        if (fork.stargazersCount > 0) {
                            Text("★ ${fork.stargazersCount}", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline)
                        }
                    }
                    if (fork != forks.last()) HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(8.dp)) {
            drawCircle(color = color)
        }
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline)
    }
}

@Composable
private fun LanguagesCard(result: dev.alsatianconsulting.gitvanity.data.model.ApiResult<Map<String, Long>>) {
    ApiResultCard("Languages", result) { languages ->
        if (languages.isEmpty()) {
            Text("No language data", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline)
        } else {
            val total = languages.values.sum().toFloat()
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                languages.entries.sortedByDescending { it.value }.forEach { (lang, bytes) ->
                    val pct = if (total > 0) (bytes / total * 100).toInt() else 0
                    Row {
                        Text(lang, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Text("$pct%", style = MaterialTheme.typography.bodySmall)
                    }
                    LinearProgressIndicator(
                        progress = { if (total > 0) bytes / total else 0f },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun CommunityProfileCard(result: dev.alsatianconsulting.gitvanity.data.model.ApiResult<CommunityProfile>) {
    ApiResultCard("Community Profile", result) { profile ->
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("Health: ", style = MaterialTheme.typography.bodySmall)
                Text("${profile.healthPercentage}%", style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary)
            }
            LinearProgressIndicator(
                progress = { profile.healthPercentage / 100f },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))
            val files = profile.files
            CheckItem("README", files.readme != null)
            CheckItem("LICENSE", files.license != null)
            CheckItem("Contributing guide", files.contributing != null)
            CheckItem("Code of conduct", files.codeOfConduct != null)
            CheckItem("Issue template", files.issueTemplate != null)
            CheckItem("PR template", files.pullRequestTemplate != null)
        }
    }
}

@Composable
private fun CheckItem(label: String, present: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(if (present) "✓" else "✗",
            color = if (present) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            style = MaterialTheme.typography.bodySmall)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun StatItem(label: String, value: String, onClick: (() -> Unit)? = null) {
    Column(
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    ) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(value, style = MaterialTheme.typography.titleSmall,
                color = if (onClick != null) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface)
            if (onClick != null) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
    }
}
