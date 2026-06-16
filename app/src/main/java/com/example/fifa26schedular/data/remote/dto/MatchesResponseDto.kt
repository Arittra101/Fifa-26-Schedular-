package com.example.fifa26schedular.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MatchesResponseDto(
    val matches: List<MatchDto> = emptyList()
)

@Serializable
data class MatchDto(
    val id: Int,
    val utcDate: String,
    val status: String,
    val matchday: Int? = null,
    val stage: String,
    val group: String? = null,
    val homeTeam: TeamDto,
    val awayTeam: TeamDto,
    val score: ScoreDto,
    val venue: String? = null,
    val minute: Int? = null
)

@Serializable
data class TeamDto(
    val id: Int,
    val name: String,
    val shortName: String? = null,
    val tla: String? = null,
    val crest: String? = null
)

@Serializable
data class ScoreDto(
    val winner: String? = null,
    val duration: String? = null,
    val fullTime: HalfScoreDto? = null,
    val halfTime: HalfScoreDto? = null
)

@Serializable
data class HalfScoreDto(
    val home: Int? = null,
    val away: Int? = null
)
