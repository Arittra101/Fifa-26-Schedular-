package com.example.fifa26schedular.feature.knockout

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
fun KnockoutScreen(viewModel: KnockoutViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    BaseScreen(title = "Knockout Stage", scrollBehavior = scrollBehavior) { padding ->
        when (val s = state) {
            is KnockoutUiState.Loading -> ShimmerList(modifier = Modifier.padding(padding))
            is KnockoutUiState.Error -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Could not load bracket")
                    TextButton(onClick = viewModel::load) { Text("Retry") }
                }
            }
            is KnockoutUiState.Success -> {
                if (s.stageMatches.isEmpty()) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Knockout stage not started yet")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        s.stageMatches.forEach { (stage, matches) ->
                            item { StageHeader(stage) }
                            items(matches, key = { it.id }) { match ->
                                MatchCard(match = match)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StageHeader(stage: String) {
    val label = when (stage) {
        "ROUND_OF_32" -> "Round of 32"
        "ROUND_OF_16" -> "Round of 16"
        "QUARTER_FINALS" -> "Quarter-Finals"
        "SEMI_FINALS" -> "Semi-Finals"
        "THIRD_PLACE" -> "3rd Place"
        "FINAL" -> "Final"
        else -> stage.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }
    }
    Text(
        text = label,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    )
}
