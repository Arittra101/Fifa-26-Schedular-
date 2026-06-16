package com.example.fifa26schedular.data.remote

import com.example.fifa26schedular.core.network.ApiConfig
import com.example.fifa26schedular.data.remote.dto.MatchesResponseDto
import com.example.fifa26schedular.data.remote.dto.ScorersResponseDto
import com.example.fifa26schedular.data.remote.dto.StandingsResponseDto
import com.example.fifa26schedular.data.remote.dto.TeamsResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class FootballApiService(private val client: HttpClient) {

    private val baseUrl = ApiConfig.BASE_URL
    private val comp = ApiConfig.COMPETITION

    // Upcoming: dateFrom=today returns SCHEDULED and TIMED matches from today onwards
    suspend fun getScheduledMatches(dateFrom: String): MatchesResponseDto =
        client.get("$baseUrl/competitions/$comp/matches") {
            parameter("dateFrom", dateFrom)
        }.body()

    // Live: football-data.org only accepts one status value per request
    suspend fun getLiveMatches(): MatchesResponseDto =
        client.get("$baseUrl/competitions/$comp/matches") {
            parameter("status", "IN_PLAY")
        }.body()

    suspend fun getPausedMatches(): MatchesResponseDto =
        client.get("$baseUrl/competitions/$comp/matches") {
            parameter("status", "PAUSED")
        }.body()

    suspend fun getMatchesByDate(dateFrom: String, dateTo: String): MatchesResponseDto =
        client.get("$baseUrl/competitions/$comp/matches") {
            parameter("dateFrom", dateFrom)
            parameter("dateTo", dateTo)
        }.body()

    suspend fun getFinishedMatches(): MatchesResponseDto =
        client.get("$baseUrl/competitions/$comp/matches") {
            parameter("status", "FINISHED")
        }.body()

    suspend fun getStandings(): StandingsResponseDto =
        client.get("$baseUrl/competitions/$comp/standings").body()

    suspend fun getScorers(limit: Int = 20): ScorersResponseDto =
        client.get("$baseUrl/competitions/$comp/scorers") {
            parameter("limit", limit)
        }.body()

    suspend fun getCompetitionTeams(): TeamsResponseDto =
        client.get("$baseUrl/competitions/$comp/teams").body()

    suspend fun getTeamMatches(teamId: Int, status: String): MatchesResponseDto =
        client.get("$baseUrl/teams/$teamId/matches") {
            parameter("competitions", comp)
            parameter("status", status)
            parameter("limit", 20)
        }.body()

    // Fetch all matches and filter by stage client-side
    suspend fun getAllMatches(): MatchesResponseDto =
        client.get("$baseUrl/competitions/$comp/matches").body()
}
