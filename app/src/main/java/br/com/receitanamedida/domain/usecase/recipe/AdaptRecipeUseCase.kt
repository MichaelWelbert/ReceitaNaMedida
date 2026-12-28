package br.com.receitanamedida.domain.usecase.recipe

import br.com.receitanamedida.domain.model.MeasurementProfileId
import br.com.receitanamedida.domain.model.RecipeAiFailureReason
import br.com.receitanamedida.domain.model.RecipeAiResult
import br.com.receitanamedida.domain.repository.RecipeRepository

class AdaptRecipeUseCase(private val repository: RecipeRepository) {
    suspend operator fun invoke(
        text: String,
        languageTag: String,
        profile: MeasurementProfileId?,
        limit: Int,
    ): RecipeAiResult = when {
        text.isBlank() -> RecipeAiResult.Failure(RecipeAiFailureReason.EmptyRecipeInput)
        text.length > limit -> RecipeAiResult.Failure(RecipeAiFailureReason.InputTooLong(limit))
        else -> repository.adapt(text, languageTag, profile)
    }

    companion object {
        const val DEFAULT_MAX_CHARS = 6000
    }
}
