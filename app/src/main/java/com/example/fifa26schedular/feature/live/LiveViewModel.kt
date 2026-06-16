package com.example.fifa26schedular.feature.live

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fifa26schedular.core.model.Match
import com.example.fifa26schedular.data.repository.MatchRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed class LiveUiState {
    data object Loading : LiveUiState()
    data class Success(val matches: List<Match>) : LiveUiState()
    data class Error(val message: String) : LiveUiState()
}

class LiveViewModel(private val repository: MatchRepository) : ViewModel() {

    private val _state = MutableStateFlow<LiveUiState>(LiveUiState.Loading)
    val state: StateFlow<LiveUiState> = _state

    init {
        startPolling()
    }

    private fun startPolling() {
        viewModelScope.launch {
            while (isActive) {
                fetch()
                delay(30_000L)
            }
        }
    }

    fun refresh() {
        viewModelScope.launch { fetch() }
    }

    private suspend fun fetch() {
        repository.getLiveMatches().fold(
            onSuccess = { _state.value = LiveUiState.Success(it) },
            onFailure = {
                if (_state.value !is LiveUiState.Success) {
                    _state.value = LiveUiState.Error(it.message ?: "Error")
                }
            }
        )
    }
}
