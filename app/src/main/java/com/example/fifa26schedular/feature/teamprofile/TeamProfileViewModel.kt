package com.example.fifa26schedular.feature.teamprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fifa26schedular.core.model.Match
import com.example.fifa26schedular.core.model.StandingEntry
import com.example.fifa26schedular.core.model.Team
import com.example.fifa26schedular.core.model.TopScorer
import com.example.fifa26schedular.data.repository.MatchRepository
import com.example.fifa26schedular.data.repository.StandingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class MatchResult { WIN, DRAW, LOSS }

data class FormMatch(
    val result: MatchResult,
    val opponentShortName: String,
    val myScore: Int,
    val oppScore: Int,
    val isHome: Boolean
)

data class TeamProfileState(
    val team: Team? = null,
    val groupName: String? = null,
    val standing: StandingEntry? = null,
    val recentForm: List<FormMatch> = emptyList(),
    val upcomingMatches: List<Match> = emptyList(),
    val topScorers: List<TopScorer> = emptyList(),
    val worldCupWins: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null
)

class TeamProfileViewModel(
    private val teamId: Int,
    private val teamNameFallback: String,
    private val matchRepository: MatchRepository,
    private val standingsRepository: StandingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TeamProfileState())
    val state: StateFlow<TeamProfileState> = _state

    init {
        if (teamId <= 0) {
            _state.value = TeamProfileState(isLoading = false, error = "Team not found. Try a more specific name.")
        } else {
            load()
        }
    }

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            val finishedResult  = matchRepository.getTeamFinishedMatches(teamId)
            val upcomingResult  = matchRepository.getTeamUpcomingMatches(teamId)
            val standingResult  = standingsRepository.getTeamStanding(teamId)
            val scorersResult   = matchRepository.getTopScorers(limit = 100)

            val finished   = finishedResult.getOrElse { emptyList() }
            val upcoming   = upcomingResult.getOrElse { emptyList() }
            val standingPair = standingResult.getOrNull()
            val allScorers = scorersResult.getOrElse { emptyList() }

            val team = (finished + upcoming)
                .flatMap { listOf(it.homeTeam, it.awayTeam) }
                .firstOrNull { it.id == teamId }

            val teamName = team?.name ?: teamNameFallback

            val teamScorers = allScorers.filter { scorer ->
                scorer.nationality?.let { nat ->
                    nat.contains(teamName, ignoreCase = true) ||
                    teamName.contains(nat, ignoreCase = true)
                } ?: false
            }

            val recentForm = finished.takeLast(5).map { match ->
                val isHome   = match.homeTeam.id == teamId
                val myScore  = if (isHome) match.score.home ?: 0 else match.score.away ?: 0
                val oppScore = if (isHome) match.score.away ?: 0 else match.score.home ?: 0
                val opponent = if (isHome) match.awayTeam else match.homeTeam
                FormMatch(
                    result = when {
                        myScore > oppScore  -> MatchResult.WIN
                        myScore == oppScore -> MatchResult.DRAW
                        else               -> MatchResult.LOSS
                    },
                    opponentShortName = opponent.shortName,
                    myScore  = myScore,
                    oppScore = oppScore,
                    isHome   = isHome
                )
            }

            _state.value = TeamProfileState(
                team            = team,
                groupName       = standingPair?.first?.replace("_", " "),
                standing        = standingPair?.second,
                recentForm      = recentForm,
                upcomingMatches = upcoming.take(5),
                topScorers      = teamScorers,
                worldCupWins    = WC_WINS[teamName] ?: 0,
                isLoading       = false,
                error           = if (finishedResult.isFailure && upcomingResult.isFailure)
                    "Could not load team data" else null
            )
        }
    }

    companion object {
        val WC_WINS = mapOf(
            "Brazil" to 5, "Germany" to 4, "Italy" to 4,
            "Argentina" to 3, "France" to 2, "Uruguay" to 2,
            "England" to 1, "Spain" to 1
        )
    }
}
