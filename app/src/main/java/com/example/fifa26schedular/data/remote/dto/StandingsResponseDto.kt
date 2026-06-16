package com.example.fifa26schedular.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class StandingsResponseDto(
    val standings: List<StandingGroupDto> = emptyList()
)

@Serializable
data class StandingGroupDto(
    val stage: String,
    val type: String,
    val group: String? = null,
    val table: List<StandingEntryDto> = emptyList()
)

@Serializable
data class StandingEntryDto(
    val position: Int,
    val team: TeamDto,
    val playedGames: Int,
    val form: String? = null,
    val won: Int,
    val draw: Int,
    val lost: Int,
    val points: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDifference: Int
)
