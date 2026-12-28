package br.com.receitanamedida.presentation.ui.recipeadaptation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.receitanamedida.domain.model.MeasurementProfileId
import br.com.receitanamedida.domain.model.RecipeAiFailureReason
import br.com.receitanamedida.domain.model.RecipeAiResult
import br.com.receitanamedida.domain.model.RecipeScale
import br.com.receitanamedida.domain.usecase.recipe.AdaptRecipeUseCase
import br.com.receitanamedida.domain.usecase.recipe.SaveRecipeUseCase
import br.com.receitanamedida.domain.usecase.recipe.ScaleRecipeUseCase
import br.com.receitanamedida.presentation.ui.shared.RecipeAiError
import br.com.receitanamedida.presentation.ui.shared.RecipeAiUiEvent
import br.com.receitanamedida.presentation.ui.shared.toUiError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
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
class AdaptRecipeViewModel @Inject constructor(
    private val adaptRecipe: AdaptRecipeUseCase,
    private val scaleRecipe: ScaleRecipeUseCase,
    private val saveRecipe: SaveRecipeUseCase,
) : ViewModel() {
    private val mutableState = MutableStateFlow(AdaptRecipeState())
    val state: StateFlow<AdaptRecipeState> = mutableState.asStateFlow()
    private val mutableEvents = MutableSharedFlow<RecipeAiUiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<RecipeAiUiEvent> = mutableEvents.asSharedFlow()

    fun updateRecipeInput(text: String) {
        mutableState.update { it.copy(recipeInput = text) }
    }

    fun adaptRecipeInput(languageTag: String = "pt-BR", profileId: MeasurementProfileId? = null) {
        val input = state.value
        if (input.isLoading) return
        mutableState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val waiting = startWaiting()
            try {
                when (val result = adaptRecipe(input.recipeInput, languageTag, profileId, input.maxInputChars)) {
                    is RecipeAiResult.Success -> {
                        mutableState.update {
                            it.copy(
                                adaptedRecipe = result.recipe,
                                baseAdaptedRecipe = result.recipe,
                                scaleFactor = 1.0,
                                currentRecipeSaved = false,
                            )
                        }
                        mutableEvents.tryEmit(RecipeAiUiEvent.RecipeAdapted)
                    }
                    is RecipeAiResult.Failure -> {
                        val reason = result.reason
                        if (reason is RecipeAiFailureReason.InputTooLong) {
                            mutableState.update { it.copy(maxInputChars = reason.limit) }
                        }
                        emitError(reason.toUiError())
                    }
                }
            } finally {
                waiting.cancel()
                mutableState.update { it.copy(isLoading = false, isWaitingLong = false) }
            }
        }
    }

    fun updateScaleFactor(scaleFactor: Double) {
        val scale = RecipeScale.multiplier(scaleFactor)
        mutableState.update { state ->
            val baseRecipe = state.baseAdaptedRecipe ?: state.adaptedRecipe
            state.copy(
                scaleFactor = scale.factor,
                adaptedRecipe = baseRecipe?.let { scaleRecipe(it, scale) },
                currentRecipeSaved = false,
            )
        }
    }

    fun saveCurrentAdaptedRecipe(title: String) {
        val current = state.value
        val recipe = current.adaptedRecipe ?: return
        if (current.currentRecipeSaved || saveJob?.isActive == true) return
        saveJob = viewModelScope.launch {
            try {
                when (val result = saveRecipe(title, current.recipeInput, recipe)) {
                    SaveRecipeUseCase.Result.Saved -> mutableState.update {
                        if (it.adaptedRecipe === recipe) it.copy(currentRecipeSaved = true) else it
                    }
                    is SaveRecipeUseCase.Result.LimitReached ->
                        emitError(RecipeAiError.SavedRecipesLimitReached(result.limit))
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                emitError(RecipeAiError.RequestFailed)
            }
        }
    }

    private var saveJob: Job? = null

    private fun startWaiting() = viewModelScope.launch {
        delay(8_000L)
        mutableState.update { it.copy(isWaitingLong = true) }
    }

    private fun emitError(error: RecipeAiError) {
        mutableEvents.tryEmit(RecipeAiUiEvent.Error(error))
    }
}
