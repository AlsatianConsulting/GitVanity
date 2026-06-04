package dev.alsatianconsulting.gitvanity.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import dev.alsatianconsulting.gitvanity.data.model.ApiResult

@Composable
fun <T> ApiResultCard(
    title: String,
    result: ApiResult<T>,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            when (result) {
                is ApiResult.Loading -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                }
                is ApiResult.Success -> {
                    if (result.fromCache) {
                        Text("Cached", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline)
                        Spacer(Modifier.height(4.dp))
                    }
                    content(result.data)
                }
                is ApiResult.Error -> Text(result.message, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
                is ApiResult.Generating -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Text(
                        "GitHub is computing this data…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
                is ApiResult.Forbidden -> Text(
                    "Access denied — push access required for traffic data.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                is ApiResult.NotFound -> Text(
                    "Not available for this repository.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}
