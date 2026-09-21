package br.com.receitanamedida.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.receitanamedida.core.domain.model.ConversionHistoryEntry
import br.com.receitanamedida.core.domain.model.ConversionHistoryEntryType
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
    // Conversoes rapidas ja sao aparadas no armazenamento. A biblioteca, por sua vez,
    // precisa carregar todas as receitas salvas para que Premium nao esconda itens antigos.
    val state: StateFlow<HistoryUiState> = repository.observeRecent(limit = Int.MAX_VALUE)
        .map { entries ->
            HistoryUiState(
                quickEntries = entries
                    .filter { it.entryType == ConversionHistoryEntryType.QuickConversion }
                    .take(ConversionHistoryRepository.QUICK_RECENT_LIMIT),
                savedRecipeEntries = entries.filter { it.entryType == ConversionHistoryEntryType.SavedRecipe },
            )
        }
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

    fun delete(entry: ConversionHistoryEntry, onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.delete(entry.id)
            onDeleted()
        }
    }
}

data class HistoryUiState(
    val quickEntries: List<ConversionHistoryEntry> = emptyList(),
    val savedRecipeEntries: List<ConversionHistoryEntry> = emptyList(),
)
