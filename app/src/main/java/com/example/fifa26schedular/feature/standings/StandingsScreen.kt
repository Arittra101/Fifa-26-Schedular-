package com.example.fifa26schedular.feature.standings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.fifa26schedular.core.model.GroupStanding
import com.example.fifa26schedular.core.model.StandingEntry
import com.example.fifa26schedular.ui.components.BaseScreen
import com.example.fifa26schedular.ui.components.ShimmerList
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StandingsScreen(viewModel: StandingsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    BaseScreen(title = "Group Standings", scrollBehavior = scrollBehavior) { padding ->
        when (val s = state) {
            is StandingsUiState.Loading -> ShimmerList(modifier = Modifier.padding(padding))
            is StandingsUiState.Error -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Could not load standings")
                    TextButton(onClick = viewModel::load) { Text("Retry") }
                }
            }
            is StandingsUiState.Success -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(s.groups) { group ->
                    GroupStandingCard(group)
                }
            }
        }
    }
}

@Composable
private fun GroupStandingCard(group: GroupStanding) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = group.group.replace("_", " "),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        StandingsHeader()
        group.table.forEach { entry ->
            StandingRow(entry)
        }
    }
}

@Composable
private fun StandingsHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderCell("#", 0.06f)
        HeaderCell("Team", 0.38f, TextAlign.Start)
        HeaderCell("P", 0.1f)
        HeaderCell("W", 0.1f)
        HeaderCell("D", 0.1f)
        HeaderCell("L", 0.1f)
        HeaderCell("GD", 0.1f)
        HeaderCell("Pts", 0.1f)
    }
}

@Composable
private fun RowScope.HeaderCell(text: String, weight: Float, align: TextAlign = TextAlign.Center) {
    Text(
        text = text,
        modifier = Modifier.weight(weight),
        textAlign = align,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun StandingRow(entry: StandingEntry) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = entry.position.toString(),
            modifier = Modifier.weight(0.06f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
        Row(modifier = Modifier.weight(0.38f), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = entry.team.crest,
                contentDescription = entry.team.name,
                modifier = Modifier.size(18.dp),
                contentScale = ContentScale.Fit
            )
            Text(
                text = " ${entry.team.shortName}",
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        StandingCell(entry.playedGames.toString())
        StandingCell(entry.won.toString())
        StandingCell(entry.draw.toString())
        StandingCell(entry.lost.toString())
        StandingCell(if (entry.goalDifference >= 0) "+${entry.goalDifference}" else entry.goalDifference.toString())
        Text(
            text = entry.points.toString(),
            modifier = Modifier.weight(0.1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun RowScope.StandingCell(text: String) {
    Text(
        text = text,
        modifier = Modifier.weight(0.1f),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodySmall
    )
}
