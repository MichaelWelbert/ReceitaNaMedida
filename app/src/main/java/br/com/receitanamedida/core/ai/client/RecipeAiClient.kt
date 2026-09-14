package br.com.receitanamedida.core.ai.client

import br.com.receitanamedida.core.ai.model.RecipeAiRequest
import br.com.receitanamedida.core.ai.model.RecipeAiResult

interface RecipeAiClient {
    suspend fun adaptRecipe(request: RecipeAiRequest): RecipeAiResult
}
