package com.example.fifa26schedular.feature.matches

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fifa26schedular.core.model.Match
import com.example.fifa26schedular.data.repository.MatchRepository
import com.example.fifa26schedular.ui.util.formatMatchDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private const val TAG = "MatchesViewModel"

sealed class MatchesUiState {
    data object Loading : MatchesUiState()
    data class Success(val groupedMatches: Map<String, List<Match>>) : MatchesUiState()
    data class Error(val message: String) : MatchesUiState()
}

class MatchesViewModel(private val repository: MatchRepository) : ViewModel() {

    private val _upcoming = MutableStateFlow<MatchesUiState>(MatchesUiState.Loading)
    val upcoming: StateFlow<MatchesUiState> = _upcoming

    private val _yesterday = MutableStateFlow<MatchesUiState>(MatchesUiState.Loading)
    val yesterday: StateFlow<MatchesUiState> = _yesterday

    private val _allPast = MutableStateFlow<MatchesUiState>(MatchesUiState.Loading)
    val allPast: StateFlow<MatchesUiState> = _allPast

    init {
        loadUpcoming()
        loadYesterday()
        loadAllPast()
    }

    fun loadUpcoming() {
        viewModelScope.launch {
            _upcoming.value = MatchesUiState.Loading
            repository.getUpcomingMatches().fold(
                onSuccess = { matches ->
                    Log.d(TAG, "Upcoming: ${matches.size} matches")
                    _upcoming.value = MatchesUiState.Success(matches.groupByDate())
                },
                onFailure = {
                    Log.e(TAG, "Upcoming failed", it)
                    _upcoming.value = MatchesUiState.Error(it.message ?: "Error")
                }
            )
        }
    }

    fun loadYesterday() {
        viewModelScope.launch {
            _yesterday.value = MatchesUiState.Loading
            repository.getYesterdayMatches().fold(
                onSuccess = { matches ->
                    Log.d(TAG, "Yesterday: ${matches.size} matches")
                    _yesterday.value = MatchesUiState.Success(matches.groupByDate())
                },
                onFailure = {
                    Log.e(TAG, "Yesterday failed", it)
                    _yesterday.value = MatchesUiState.Error(it.message ?: "Error")
                }
            )
        }
    }

    fun loadAllPast() {
        viewModelScope.launch {
            _allPast.value = MatchesUiState.Loading
            repository.getAllFinishedMatches().fold(
                onSuccess = { matches ->
                    Log.d(TAG, "AllPast: ${matches.size} matches")
                    _allPast.value = MatchesUiState.Success(matches.groupByDate(descending = true))
                },
                onFailure = {
                    Log.e(TAG, "AllPast failed", it)
                    _allPast.value = MatchesUiState.Error(it.message ?: "Error")
                }
            )
        }
    }

    private fun List<Match>.groupByDate(descending: Boolean = false): Map<String, List<Match>> {
        val sorted = if (descending) sortedByDescending { it.utcDate } else sortedBy { it.utcDate }
        return sorted.groupBy { formatMatchDate(it.utcDate) }
    }
}
