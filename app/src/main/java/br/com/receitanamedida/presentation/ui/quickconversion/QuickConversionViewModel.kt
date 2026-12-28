package br.com.receitanamedida.presentation.ui.quickconversion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.receitanamedida.domain.model.QuickConversionInput
import br.com.receitanamedida.domain.model.QuickTargetOption
import br.com.receitanamedida.domain.model.RecipeAiResult
import br.com.receitanamedida.domain.usecase.recipe.ConvertIngredientUseCase
import br.com.receitanamedida.presentation.ui.shared.RecipeAiError
import br.com.receitanamedida.presentation.ui.shared.RecipeAiUiEvent
import br.com.receitanamedida.presentation.ui.shared.toUiError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuickConversionViewModel @Inject constructor(
    private val convertIngredient: ConvertIngredientUseCase,
) : ViewModel() {
    private val mutableState = MutableStateFlow(QuickConversionState())
    val state: StateFlow<QuickConversionState> = mutableState.asStateFlow()
    private val mutableEvents = MutableSharedFlow<RecipeAiUiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<RecipeAiUiEvent> = mutableEvents.asSharedFlow()

    fun updateQuickInput(text: String) {
        mutableState.update { it.copy(quickInput = text) }
    }

    fun updateQuickIngredientName(text: String) {
        mutableState.update { it.copy(quickIngredientName = text) }
    }

    fun updateQuickTarget(target: QuickTargetOption) {
        mutableState.update { it.copy(quickTargetOption = target) }
    }

    fun updateQuickCustomTargetUnit(unit: String) {
        mutableState.update { it.copy(quickCustomTargetUnit = unit) }
    }

    fun adaptQuickInput(separator: String, languageTag: String = "pt-BR") {
        val fields = state.value
        if (fields.isLoading) return
        val input = QuickConversionInput(
            quantity = fields.quickInput,
            ingredient = fields.quickIngredientName,
            target = fields.quickTargetOption,
            customUnit = fields.quickCustomTargetUnit,
            separator = separator,
        )
        mutableState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val waiting = startWaiting()
            try {
                convertIngredient(input, languageTag).collect { result ->
                    waiting.cancel()
                    mutableState.update {
                        it.copy(
                            isLoading = false,
                            isWaitingLong = false,
                            adaptedRecipe = (result as? RecipeAiResult.Success)?.recipe ?: it.adaptedRecipe,
                        )
                    }
                    when (result) {
                        is RecipeAiResult.Success -> mutableEvents.tryEmit(RecipeAiUiEvent.QuickConversionCompleted)
                        is RecipeAiResult.Failure -> emitError(result.reason.toUiError())
                    }
                }
            } finally {
                waiting.cancel()
                if (state.value.isLoading) {
                    mutableState.update { it.copy(isLoading = false, isWaitingLong = false) }
                }
            }
        }
    }

    private fun startWaiting() = viewModelScope.launch {
        delay(8_000L)
        mutableState.update { it.copy(isWaitingLong = true) }
    }

    private fun emitError(error: RecipeAiError) {
        mutableEvents.tryEmit(RecipeAiUiEvent.Error(error))
    }
}
