package br.com.receitanamedida.data.api.recipe

import br.com.receitanamedida.domain.model.RecipeAiResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FunctionsRecipeAiClient(
    private val invoker: CallableInvoker,
    private val validator: StructuredRecipeValidator,
) : RecipeAiClient {
    override suspend fun adaptRecipe(request: RecipeAiRequest): RecipeAiResult =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = invoker.call(RecipeAiJsonParser.requestJson(request))
                val recipe = RecipeAiJsonParser.parse(response.payload)
                val errors = validator.validate(recipe)
                if (errors.isEmpty()) {
                    RecipeAiResult.Success(recipe, response.remaining, parseUsage(response.usage))
                } else {
                    RecipeAiResult.Failure()
                }
            }.getOrElse { error ->
                if (error is kotlinx.coroutines.CancellationException) throw error
                RecipeAiResult.Failure(error.toFailureReason())
            }
        }
}
