package br.com.receitanamedida.presentation.ui.recipeadaptation

import br.com.receitanamedida.domain.model.AdaptedRecipe
import br.com.receitanamedida.domain.model.MeasurementProfile
import br.com.receitanamedida.domain.usecase.recipe.AdaptRecipeUseCase

data class AdaptRecipeState(
    val measurementProfile: MeasurementProfile? = null,
    val measurementProfiles: List<MeasurementProfile> = emptyList(),
    val recipeInput: String = "",
    val isLoading: Boolean = false,
    val adaptedRecipe: AdaptedRecipe? = null,
    val baseAdaptedRecipe: AdaptedRecipe? = null,
    val scaleFactor: Double = 1.0,
    val currentRecipeSaved: Boolean = false,
    val maxInputChars: Int = AdaptRecipeUseCase.DEFAULT_MAX_CHARS,
    val isWaitingLong: Boolean = false,
)
