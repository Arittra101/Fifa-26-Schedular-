package com.example.fifa26schedular.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fifa26schedular.core.model.Match
import com.example.fifa26schedular.core.model.Team
import com.example.fifa26schedular.core.model.TopScorer
import com.example.fifa26schedular.data.local.SearchHistoryRepository
import com.example.fifa26schedular.data.repository.MatchRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class DashboardState(
    val liveMatches: List<Match> = emptyList(),
    val upcomingMatches: List<Match> = emptyList(),
    val recentResults: List<Match> = emptyList(),
    val topScorers: List<TopScorer> = emptyList(),
    val isLoading: Boolean = true
)

class DashboardViewModel(
    private val repository: MatchRepository,
    private val historyRepo: SearchHistoryRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state

    private val _history = MutableStateFlow<List<String>>(emptyList())
    val history: StateFlow<List<String>> = _history

    private val teamCache = MutableStateFlow<Map<String, Team>>(emptyMap())

    init {
        _history.value = historyRepo.getHistory()
        loadData()
        startLivePolling()
    }

    fun refresh() = loadData()

    fun getSuggestions(query: String): List<String> {
        if (query.isBlank()) return emptyList()
        val s = _state.value
        val fromMatches = (s.upcomingMatches + s.recentResults + s.liveMatches)
            .flatMap { listOf(it.homeTeam.name, it.awayTeam.name) }
        val all = (fromMatches + FIFA_NATIONS).distinct()
        val startsWith = all.filter { it.startsWith(query, ignoreCase = true) }.sorted()
        val contains = all.filter {
            it.contains(query, ignoreCase = true) && !it.startsWith(query, ignoreCase = true)
        }.sorted()
        return (startsWith + contains).take(8)
    }

    fun saveSearch(query: String) {
        historyRepo.add(query)
        _history.value = historyRepo.getHistory()
    }

    fun removeHistoryItem(query: String) {
        historyRepo.remove(query)
        _history.value = historyRepo.getHistory()
    }

    fun clearHistory() {
        historyRepo.clearAll()
        _history.value = emptyList()
    }

    fun resolveTeam(query: String): Team? {
        val q = query.lowercase().trim()
        val cache = teamCache.value
        cache[q]?.let { return it }
        cache.entries.firstOrNull { it.key.startsWith(q) }?.value?.let { return it }
        return cache.entries.firstOrNull { it.key.contains(q) }?.value
    }

    private fun loadData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val upcoming = repository.getUpcomingMatches().getOrElse { emptyList() }
            val finished = repository.getAllFinishedMatches().getOrElse { emptyList() }
            val scorers = repository.getTopScorers().getOrElse { emptyList() }
            val allTeams = repository.getCompetitionTeams().getOrElse { emptyList() }
            buildTeamCache(upcoming + finished, allTeams)
            _state.value = _state.value.copy(
                upcomingMatches = upcoming,
                recentResults = finished.takeLast(6).reversed(),
                topScorers = scorers,
                isLoading = false
            )
        }
    }

    private fun buildTeamCache(matches: List<Match>, competitionTeams: List<Team>) {
        val cache = mutableMapOf<String, Team>()
        competitionTeams.forEach { team ->
            cache[team.name.lowercase().trim()] = team
            cache[team.shortName.lowercase().trim()] = team
        }
        matches.forEach { match ->
            listOf(match.homeTeam, match.awayTeam).forEach { team ->
                cache.putIfAbsent(team.name.lowercase().trim(), team)
                cache.putIfAbsent(team.shortName.lowercase().trim(), team)
            }
        }
        teamCache.value = cache
    }

    private fun startLivePolling() {
        viewModelScope.launch {
            while (isActive) {
                repository.getLiveMatches().onSuccess { live ->
                    _state.value = _state.value.copy(liveMatches = live)
                }
                delay(30_000L)
            }
        }
    }

    companion object {
        private val FIFA_NATIONS = listOf(
            // CONMEBOL
            "Argentina", "Brazil", "Uruguay", "Colombia", "Ecuador",
            "Chile", "Peru", "Paraguay", "Bolivia", "Venezuela",
            // CONCACAF
            "United States", "Mexico", "Canada", "Costa Rica", "Jamaica",
            "Honduras", "Panama", "El Salvador", "Haiti", "Trinidad and Tobago",
            // UEFA
            "France", "Germany", "Spain", "England", "Portugal", "Netherlands",
            "Belgium", "Italy", "Croatia", "Switzerland", "Denmark", "Austria",
            "Poland", "Serbia", "Sweden", "Norway", "Scotland", "Wales",
            "Turkey", "Ukraine", "Romania", "Slovakia", "Czech Republic",
            "Hungary", "Albania", "Slovenia", "Georgia", "Greece", "Finland",
            // CAF
            "Morocco", "Senegal", "Nigeria", "Cameroon", "Ghana", "Egypt",
            "Ivory Coast", "Algeria", "Mali", "South Africa", "Tunisia",
            "Burkina Faso", "Guinea", "Cape Verde", "Comoros",
            // AFC
            "Japan", "South Korea", "Australia", "Saudi Arabia", "Iran",
            "Iraq", "Uzbekistan", "Jordan", "Qatar", "China",
            // OFC
            "New Zealand"
        )
    }
}

/*
* in search we going to show country base information. this api provides those information and a harded value for world cup win(we knwo the
* */