package com.example.fifa26schedular.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ScorersResponseDto(
    val scorers: List<ScorerDto> = emptyList()
)

@Serializable
data class ScorerDto(
    val player: PlayerDto,
    val team: TeamDto,
    val playedMatches: Int = 0,
    val goals: Int = 0,
    val assists: Int? = null,
    val penalties: Int? = null
)

@Serializable
data class PlayerDto(
    val id: Int,
    val name: String,
    val nationality: String? = null
)
