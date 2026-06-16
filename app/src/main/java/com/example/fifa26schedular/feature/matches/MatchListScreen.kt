package com.example.fifa26schedular.feature.matches

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fifa26schedular.ui.components.BaseScreen
import com.example.fifa26schedular.ui.components.MatchCard
import com.example.fifa26schedular.ui.components.ShimmerList
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpcomingScreen(viewModel: MatchesViewModel = koinViewModel()) {
    val state by viewModel.upcoming.collectAsState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    BaseScreen(title = "Upcoming", scrollBehavior = scrollBehavior) { padding ->
        MatchListContent(state = state, onRetry = viewModel::loadUpcoming, modifier = Modifier.padding(padding))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YesterdayScreen(viewModel: MatchesViewModel = koinViewModel()) {
    val state by viewModel.yesterday.collectAsState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    BaseScreen(title = "Yesterday", scrollBehavior = scrollBehavior) { padding ->
        MatchListContent(state = state, onRetry = viewModel::loadYesterday, modifier = Modifier.padding(padding))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllMatchesScreen(viewModel: MatchesViewModel = koinViewModel()) {
    val state by viewModel.allPast.collectAsState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    BaseScreen(title = "All Past Matches", scrollBehavior = scrollBehavior) { padding ->
        MatchListContent(state = state, onRetry = viewModel::loadAllPast, modifier = Modifier.padding(padding))
    }
}

@Composable
private fun MatchListContent(
    state: MatchesUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        is MatchesUiState.Loading -> ShimmerList(modifier = modifier)
        is MatchesUiState.Error -> ErrorView(message = state.message, onRetry = onRetry, modifier = modifier)
        is MatchesUiState.Success -> {
            if (state.groupedMatches.isEmpty()) {
                EmptyView(modifier = modifier)
            } else {
                LazyColumn(modifier = modifier.fillMaxSize()) {
                    state.groupedMatches.forEach { (date, matches) ->
                        item {
                            DateHeader(date)
                        }
                        items(matches, key = { it.id }) { match ->
                            MatchCard(match = match)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateHeader(date: String) {
    Text(
        text = date,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Something went wrong", style = MaterialTheme.typography.bodyLarge)
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onRetry) { Text("Retry") }
        }
    }
}

@Composable
private fun EmptyView(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("No matches found", style = MaterialTheme.typography.bodyLarge)
    }
}
