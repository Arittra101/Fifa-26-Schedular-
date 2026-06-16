package com.example.fifa26schedular.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.fifa26schedular.core.model.Match
import com.example.fifa26schedular.core.model.MatchStatus
import com.example.fifa26schedular.ui.util.formatMatchTime

@Composable
fun MatchCard(match: Match, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 2.dp
    ) {
        Column(Modifier.padding(12.dp)) {
            MatchHeader(match)
            Spacer(Modifier.height(10.dp))
            MatchTeamsRow(match)
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                MatchDetail(match)
            }
        }
    }
}

@Composable
private fun MatchHeader(match: Match) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = match.group ?: match.stage.replace("_", " ").lowercase()
                .replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        StatusBadge(match.status, match.minute)
    }
}

@Composable
private fun StatusBadge(status: MatchStatus, minute: Int?) {
    val (text, color) = when (status) {
        MatchStatus.LIVE -> (if (minute != null) "$minute'" else "LIVE") to Color(0xFFE53935)
        MatchStatus.FINISHED -> "FT" to MaterialTheme.colorScheme.outline
        MatchStatus.POSTPONED -> "PST" to MaterialTheme.colorScheme.error
        else -> "" to Color.Transparent
    }
    if (text.isNotEmpty()) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(color.copy(alpha = 0.12f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun MatchTeamsRow(match: Match) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TeamColumn(
            name = match.homeTeam.shortName,
            crest = match.homeTeam.crest,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Start
        )
        ScoreOrTime(match)
        TeamColumn(
            name = match.awayTeam.shortName,
            crest = match.awayTeam.crest,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun TeamColumn(
    name: String,
    crest: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (textAlign == TextAlign.Start) Alignment.Start else Alignment.End
    ) {
        AsyncImage(
            model = crest,
            contentDescription = name,
            modifier = Modifier.size(32.dp),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ScoreOrTime(match: Match) {
    Box(
        modifier = Modifier.width(80.dp),
        contentAlignment = Alignment.Center
    ) {
        when (match.status) {
            MatchStatus.LIVE, MatchStatus.FINISHED -> {
                val home = match.score.home?.toString() ?: "-"
                val away = match.score.away?.toString() ?: "-"
                Text(
                    text = "$home - $away",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (match.status == MatchStatus.LIVE) Color(0xFFE53935)
                    else MaterialTheme.colorScheme.onSurface
                )
            }
            else -> {
                Text(
                    text = formatMatchTime(match.utcDate),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun MatchDetail(match: Match) {
    Column(Modifier.padding(top = 8.dp)) {
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
        Spacer(Modifier.height(8.dp))
        if (!match.venue.isNullOrBlank()) {
            Text(
                text = match.venue,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = "Stage: ${match.stage.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
