package com.example.fifa26schedular.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fifa26schedular.core.model.Match
import com.example.fifa26schedular.data.repository.MatchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class TeamMatchesState {
    data object Loading : TeamMatchesState()
    data class Success(val matches: List<Match>, val teamName: String) : TeamMatchesState()
    data class Error(val message: String) : TeamMatchesState()
}

class TeamMatchesViewModel(
    private val repository: MatchRepository,
    val teamName: String
) : ViewModel() {

    private val _state = MutableStateFlow<TeamMatchesState>(TeamMatchesState.Loading)
    val state: StateFlow<TeamMatchesState> = _state

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = TeamMatchesState.Loading
            repository.getUpcomingMatches().fold(
                onSuccess = { matches ->
                    val filtered = matches.filter { m ->
                        m.homeTeam.name.contains(teamName, ignoreCase = true) ||
                        m.awayTeam.name.contains(teamName, ignoreCase = true) ||
                        m.homeTeam.shortName.contains(teamName, ignoreCase = true) ||
                        m.awayTeam.shortName.contains(teamName, ignoreCase = true)
                    }
                    _state.value = TeamMatchesState.Success(filtered, teamName)
                },
                onFailure = {
                    _state.value = TeamMatchesState.Error(it.message ?: "Error")
                }
            )
        }
    }
}
