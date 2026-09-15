package br.com.receitanamedida.core.domain.usecase

import br.com.receitanamedida.core.ai.client.RecipeAiClient
import br.com.receitanamedida.core.ai.model.RecipeAiRequest
import br.com.receitanamedida.core.ai.model.RecipeAiResult
import javax.inject.Inject

class AdaptRecipeUseCase @Inject constructor(
    private val recipeAiClient: RecipeAiClient,
) {
    suspend operator fun invoke(request: RecipeAiRequest): RecipeAiResult =
        recipeAiClient.adaptRecipe(request)
}
