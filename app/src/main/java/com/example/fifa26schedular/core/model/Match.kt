package com.example.fifa26schedular.core.model

data class Team(
    val id: Int,
    val name: String,
    val shortName: String,
    val crest: String
)

data class Score(
    val home: Int?,
    val away: Int?
)

enum class MatchStatus {
    SCHEDULED, LIVE, FINISHED, POSTPONED, UNKNOWN
}

data class Match(
    val id: Int,
    val utcDate: String,
    val status: MatchStatus,
    val stage: String,
    val group: String?,
    val homeTeam: Team,
    val awayTeam: Team,
    val score: Score,
    val venue: String?,
    val minute: Int?
)

data class StandingEntry(
    val position: Int,
    val team: Team,
    val playedGames: Int,
    val won: Int,
    val draw: Int,
    val lost: Int,
    val points: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDifference: Int
)

data class GroupStanding(
    val group: String,
    val table: List<StandingEntry>
)
