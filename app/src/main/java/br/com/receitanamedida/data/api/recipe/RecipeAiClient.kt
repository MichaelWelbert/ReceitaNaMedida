package br.com.receitanamedida.data.api.recipe

import br.com.receitanamedida.domain.model.RecipeAiResult

interface RecipeAiClient {
    suspend fun adaptRecipe(request: RecipeAiRequest): RecipeAiResult
}
