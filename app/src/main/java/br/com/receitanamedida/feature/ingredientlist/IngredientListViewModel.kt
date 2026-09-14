package br.com.receitanamedida.feature.ingredientlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.receitanamedida.core.domain.model.ConversionStatus
import br.com.receitanamedida.core.domain.model.DraftState
import br.com.receitanamedida.core.domain.model.IngredientLineCorrection
import br.com.receitanamedida.core.domain.model.RecipeScale
import br.com.receitanamedida.core.domain.repository.DraftRepository
import br.com.receitanamedida.core.domain.usecase.ConvertIngredientListUseCase
import br.com.receitanamedida.core.domain.usecase.ConvertedIngredientLine
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class IngredientListViewModel @Inject constructor(
    private val convertIngredientList: ConvertIngredientListUseCase,
    private val draftRepository: DraftRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow(IngredientListUiState())
    val state: StateFlow<IngredientListUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            val draft = draftRepository.draft.first()
            if (draft.inputText.isNotBlank()) {
                mutableState.update {
                    it.copy(
                        inputText = draft.inputText,
                        scaleFactor = draft.scaleFactor,
                    )
                }
                convert()
            }
        }
    }

    fun updateInputText(text: String) {
        mutableState.update { it.copy(inputText = text) }
        saveDraft()
    }

    fun selectMultiplier(multiplier: Double) {
        val scale = RecipeScale.multiplier(multiplier)
        mutableState.update { it.copy(scaleFactor = scale.factor) }
        convert()
        saveDraft()
    }

    fun selectYield(
        original: Double,
        desired: Double,
    ) {
        val scale = RecipeScale.yield(original, desired)
        mutableState.update { it.copy(scaleFactor = scale.factor) }
        convert()
        saveDraft()
    }

    fun applyCorrection(
        lineIndex: Int,
        correction: IngredientLineCorrection,
    ) {
        mutableState.update { state ->
            state.copy(corrections = state.corrections + (lineIndex to correction))
        }
        convert()
        saveDraft()
    }

    fun convert() {
        val current = mutableState.value
        val result = convertIngredientList.convertToMixedGramsAndMilliliters(
            text = current.inputText,
            factor = current.scaleFactor,
            corrections = current.corrections,
        )
        mutableState.update {
            it.copy(
                lines = result.items,
                resultText = result.displayText,
                pendingCount = result.items.count { item -> item.status == ConversionStatus.NeedsReview },
            )
        }
    }

    private fun saveDraft() {
        val current = mutableState.value
        viewModelScope.launch {
            draftRepository.save(
                DraftState(
                    inputText = current.inputText,
                    scaleFactor = current.scaleFactor,
                    correctionsJson = current.corrections.keys.joinToString(
                        prefix = "[",
                        postfix = "]",
                    ),
                ),
            )
        }
    }
}

data class IngredientListUiState(
    val inputText: String = "",
    val scaleFactor: Double = 1.0,
    val corrections: Map<Int, IngredientLineCorrection> = emptyMap(),
    val lines: List<ConvertedIngredientLine> = emptyList(),
    val resultText: String = "",
    val pendingCount: Int = 0,
)
