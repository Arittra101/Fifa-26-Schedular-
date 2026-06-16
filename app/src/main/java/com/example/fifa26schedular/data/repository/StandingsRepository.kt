package com.example.fifa26schedular.data.repository

import com.example.fifa26schedular.core.model.GroupStanding
import com.example.fifa26schedular.core.model.StandingEntry
import com.example.fifa26schedular.data.remote.FootballApiService
import com.example.fifa26schedular.data.remote.mapper.toDomain

class StandingsRepository(private val api: FootballApiService) {

    suspend fun getGroupStandings(): Result<List<GroupStanding>> = runCatching {
        api.getStandings().standings
            .filter { it.type == "TOTAL" && it.group != null }
            .map { it.toDomain() }
            .sortedBy { it.group }
    }

    suspend fun getTeamStanding(teamId: Int): Result<Pair<String, StandingEntry>?> = runCatching {
        api.getStandings().standings
            .filter { it.type == "TOTAL" }
            .firstNotNullOfOrNull { group ->
                group.table.find { it.team.id == teamId }?.let { entry ->
                    Pair(group.group ?: group.stage, entry.toDomain())
                }
            }
    }
}
