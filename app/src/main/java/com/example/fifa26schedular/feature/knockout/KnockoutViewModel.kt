package com.example.fifa26schedular.feature.knockout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fifa26schedular.core.model.Match
import com.example.fifa26schedular.data.repository.MatchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class KnockoutUiState {
    data object Loading : KnockoutUiState()
    data class Success(val stageMatches: Map<String, List<Match>>) : KnockoutUiState()
    data class Error(val message: String) : KnockoutUiState()
}

private val stageOrder = listOf(
    "ROUND_OF_32", "ROUND_OF_16", "QUARTER_FINALS", "SEMI_FINALS", "THIRD_PLACE", "FINAL"
)

class KnockoutViewModel(private val repository: MatchRepository) : ViewModel() {

    private val _state = MutableStateFlow<KnockoutUiState>(KnockoutUiState.Loading)
    val state: StateFlow<KnockoutUiState> = _state

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = KnockoutUiState.Loading
            repository.getKnockoutMatches().fold(
                onSuccess = { matches ->
                    val grouped = matches
                        .groupBy { it.stage }
                        .toSortedMap(compareBy { stageOrder.indexOf(it).takeIf { i -> i >= 0 } ?: Int.MAX_VALUE })
                    _state.value = KnockoutUiState.Success(grouped)
                },
                onFailure = { _state.value = KnockoutUiState.Error(it.message ?: "Error") }
            )
        }
    }
}
