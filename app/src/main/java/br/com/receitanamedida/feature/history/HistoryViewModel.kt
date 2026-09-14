package br.com.receitanamedida.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.receitanamedida.core.domain.model.ConversionHistoryEntry
import br.com.receitanamedida.core.domain.repository.ConversionHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: ConversionHistoryRepository,
) : ViewModel() {
    val state: StateFlow<HistoryUiState> = repository.observeRecent()
        .map { HistoryUiState(entries = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HistoryUiState(),
        )

    fun clear() {
        viewModelScope.launch {
            repository.clear()
        }
    }
}

data class HistoryUiState(
    val entries: List<ConversionHistoryEntry> = emptyList(),
)
