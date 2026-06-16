package com.example.fifa26schedular.core.model

data class TopScorer(
    val playerId: Int,
    val playerName: String,
    val nationality: String?,
    val team: Team,
    val goals: Int,
    val assists: Int,
    val penalties: Int,
    val playedMatches: Int
)
