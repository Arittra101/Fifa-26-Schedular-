package com.example.fifa26schedular.feature.dashboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.fifa26schedular.ui.components.BaseScreen
import com.example.fifa26schedular.ui.components.MatchCard
import com.example.fifa26schedular.ui.components.ShimmerList
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamMatchesScreen(
    teamName: String,
    onBack: () -> Unit,
    viewModel: TeamMatchesViewModel = koinViewModel(parameters = { parametersOf(teamName) })
) {
    val state by viewModel.state.collectAsState()

    BaseScreen(
        title = "Upcoming: $teamName",
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
        }
    ) { padding ->
        when (val s = state) {
            is TeamMatchesState.Loading -> ShimmerList(modifier = Modifier.padding(padding))
            is TeamMatchesState.Error -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Could not load matches", style = MaterialTheme.typography.bodyLarge)
                    TextButton(onClick = viewModel::load) { Text("Retry") }
                }
            }
            is TeamMatchesState.Success -> {
                if (s.matches.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No upcoming matches found for \"${s.teamName}\"",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        items(s.matches, key = { it.id }) { match ->
                            MatchCard(match = match)
                        }
                    }
                }
            }
        }
    }
}
