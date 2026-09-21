package br.com.receitanamedida.core.ai.client

import br.com.receitanamedida.core.ai.model.RecipeAiFailureReason
import br.com.receitanamedida.core.ai.model.EntitlementState
import br.com.receitanamedida.core.ai.model.RecipeAiJsonParser
import br.com.receitanamedida.core.ai.model.RecipeAiRequest
import br.com.receitanamedida.core.ai.model.RecipeAiResult
import br.com.receitanamedida.core.ai.validation.StructuredRecipeValidator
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
                    RecipeAiResult.Success(recipe, response.remaining, EntitlementState.fromWire(response.usage))
                } else {
                    RecipeAiResult.Failure(errors.joinToString())
                }
            }.getOrElse { error ->
                RecipeAiResult.Failure(
                    message = "Nao foi possivel adaptar a receita.",
                    reason = error.toFailureReason(),
                    cause = error,
                )
            }
        }
}
