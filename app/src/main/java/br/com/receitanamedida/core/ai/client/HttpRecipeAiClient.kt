package br.com.receitanamedida.core.ai.client

import br.com.receitanamedida.core.ai.model.RecipeAiJsonParser
import br.com.receitanamedida.core.ai.model.RecipeAiRequest
import br.com.receitanamedida.core.ai.model.RecipeAiResult
import br.com.receitanamedida.core.ai.validation.StructuredRecipeValidator
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HttpRecipeAiClient(
    private val baseUrl: String,
    private val validator: StructuredRecipeValidator,
) : RecipeAiClient {
    override suspend fun adaptRecipe(request: RecipeAiRequest): RecipeAiResult =
        withContext(Dispatchers.IO) {
            runCatching {
                val connection = URL("${baseUrl.trimEnd('/')}/v1/recipes/adapt")
                    .openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.connectTimeout = 20_000
                connection.readTimeout = 60_000
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.outputStream.use { output ->
                    output.write(RecipeAiJsonParser.requestJson(request).toByteArray(Charsets.UTF_8))
                }

                val body = if (connection.responseCode in 200..299) {
                    connection.inputStream.bufferedReader().use { it.readText() }
                } else {
                    val error = connection.errorStream?.bufferedReader()?.use { it.readText() }
                    error ?: "Erro HTTP ${connection.responseCode}"
                }
                if (connection.responseCode !in 200..299) {
                    return@withContext RecipeAiResult.Failure(body)
                }

                val recipe = RecipeAiJsonParser.parse(body)
                val errors = validator.validate(recipe)
                if (errors.isEmpty()) {
                    RecipeAiResult.Success(recipe)
                } else {
                    RecipeAiResult.Failure(errors.joinToString())
                }
            }.getOrElse { error ->
                RecipeAiResult.Failure("Nao foi possivel adaptar a receita.", error)
            }
        }
}
