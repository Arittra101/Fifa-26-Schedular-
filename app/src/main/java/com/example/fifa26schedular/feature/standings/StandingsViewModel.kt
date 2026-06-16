package com.example.fifa26schedular.feature.standings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fifa26schedular.core.model.GroupStanding
import com.example.fifa26schedular.data.repository.StandingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class StandingsUiState {
    data object Loading : StandingsUiState()
    data class Success(val groups: List<GroupStanding>) : StandingsUiState()
    data class Error(val message: String) : StandingsUiState()
}

class StandingsViewModel(private val repository: StandingsRepository) : ViewModel() {

    private val _state = MutableStateFlow<StandingsUiState>(StandingsUiState.Loading)
    val state: StateFlow<StandingsUiState> = _state

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = StandingsUiState.Loading
            repository.getGroupStandings().fold(
                onSuccess = { _state.value = StandingsUiState.Success(it) },
                onFailure = { _state.value = StandingsUiState.Error(it.message ?: "Error") }
            )
        }
    }
}
