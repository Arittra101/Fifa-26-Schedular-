package com.example.fifa26schedular.data.repository

import com.example.fifa26schedular.core.model.Match
import com.example.fifa26schedular.core.model.MatchStatus
import com.example.fifa26schedular.core.model.Team
import com.example.fifa26schedular.core.model.TopScorer
import com.example.fifa26schedular.data.remote.FootballApiService
import com.example.fifa26schedular.data.remote.mapper.toDomain
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MatchRepository(private val api: FootballApiService) {

    private fun today(): String = fmt().format(Calendar.getInstance().time)

    private fun yesterday(): String =
        fmt().format(Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }.time)

    private fun fmt() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    suspend fun getUpcomingMatches(): Result<List<Match>> = runCatching {
        api.getScheduledMatches(dateFrom = today())
            .matches
            .map { it.toDomain() }
            .filter { it.status == MatchStatus.SCHEDULED || it.status == MatchStatus.UNKNOWN }
    }

    suspend fun getLiveMatches(): Result<List<Match>> = runCatching {
        val inPlay = api.getLiveMatches().matches.map { it.toDomain() }
        val paused = api.getPausedMatches().matches.map { it.toDomain() }
        (inPlay + paused).distinctBy { it.id }
    }

    suspend fun getYesterdayMatches(): Result<List<Match>> = runCatching {
        val y = yesterday()
        api.getMatchesByDate(dateFrom = y, dateTo = y)
            .matches
            .map { it.toDomain() }
    }

    suspend fun getTodayMatches(): Result<List<Match>> = runCatching {
        val t = today()
        api.getMatchesByDate(dateFrom = t, dateTo = t)
            .matches
            .map { it.toDomain() }
    }

    suspend fun getAllFinishedMatches(): Result<List<Match>> = runCatching {
        api.getFinishedMatches().matches.map { it.toDomain() }
    }

    suspend fun getTopScorers(limit: Int = 20): Result<List<TopScorer>> = runCatching {
        api.getScorers(limit).scorers.map { it.toDomain() }
    }

    suspend fun getCompetitionTeams(): Result<List<Team>> = runCatching {
        api.getCompetitionTeams().teams.map { it.toDomain() }
    }

    suspend fun getTeamFinishedMatches(teamId: Int): Result<List<Match>> = runCatching {
        api.getTeamMatches(teamId, "FINISHED").matches.map { it.toDomain() }
    }

    suspend fun getTeamUpcomingMatches(teamId: Int): Result<List<Match>> = runCatching {
        api.getTeamMatches(teamId, "SCHEDULED").matches.map { it.toDomain() }
    }

    suspend fun getKnockoutMatches(): Result<List<Match>> = runCatching {
        val knockoutStages = setOf(
            "ROUND_OF_32", "ROUND_OF_16", "QUARTER_FINALS",
            "SEMI_FINALS", "THIRD_PLACE", "FINAL"
        )
        api.getAllMatches()
            .matches
            .map { it.toDomain() }
            .filter { it.stage in knockoutStages }
    }
}
