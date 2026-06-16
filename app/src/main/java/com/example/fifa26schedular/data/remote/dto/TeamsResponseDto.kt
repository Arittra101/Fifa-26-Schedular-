package com.example.fifa26schedular.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class TeamsResponseDto(
    val teams: List<TeamDto> = emptyList()
)
