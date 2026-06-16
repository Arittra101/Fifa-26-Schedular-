package com.example.fifa26schedular.data.remote.mapper

import com.example.fifa26schedular.core.model.GroupStanding
import com.example.fifa26schedular.core.model.Match
import com.example.fifa26schedular.core.model.MatchStatus
import com.example.fifa26schedular.core.model.Score
import com.example.fifa26schedular.core.model.StandingEntry
import com.example.fifa26schedular.core.model.Team
import com.example.fifa26schedular.core.model.TopScorer
import com.example.fifa26schedular.data.remote.dto.MatchDto
import com.example.fifa26schedular.data.remote.dto.ScorerDto
import com.example.fifa26schedular.data.remote.dto.StandingEntryDto
import com.example.fifa26schedular.data.remote.dto.StandingGroupDto
import com.example.fifa26schedular.data.remote.dto.TeamDto

fun MatchDto.toDomain() = Match(
    id = id,
    utcDate = utcDate,
    status = status.toMatchStatus(),
    stage = stage,
    group = group,
    homeTeam = homeTeam.toDomain(),
    awayTeam = awayTeam.toDomain(),
    score = Score(
        home = score.fullTime?.home,
        away = score.fullTime?.away
    ),
    venue = venue,
    minute = minute
)

fun TeamDto.toDomain() = Team(
    id = id,
    name = name,
    shortName = shortName ?: name,
    crest = crest ?: ""
)

fun String.toMatchStatus() = when (this) {
    "SCHEDULED", "TIMED" -> MatchStatus.SCHEDULED
    "IN_PLAY", "PAUSED" -> MatchStatus.LIVE
    "FINISHED" -> MatchStatus.FINISHED
    "POSTPONED", "SUSPENDED", "CANCELLED" -> MatchStatus.POSTPONED
    else -> MatchStatus.UNKNOWN
}

fun ScorerDto.toDomain() = TopScorer(
    playerId = player.id,
    playerName = player.name,
    nationality = player.nationality,
    team = team.toDomain(),
    goals = goals,
    assists = assists ?: 0,
    penalties = penalties ?: 0,
    playedMatches = playedMatches
)

fun StandingGroupDto.toDomain() = GroupStanding(
    group = group ?: stage,
    table = table.map { it.toDomain() }
)

fun StandingEntryDto.toDomain() = StandingEntry(
    position = position,
    team = team.toDomain(),
    playedGames = playedGames,
    won = won,
    draw = draw,
    lost = lost,
    points = points,
    goalsFor = goalsFor,
    goalsAgainst = goalsAgainst,
    goalDifference = goalDifference
)
