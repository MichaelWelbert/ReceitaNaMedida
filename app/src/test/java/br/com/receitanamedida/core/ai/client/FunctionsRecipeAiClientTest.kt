package br.com.receitanamedida.core.ai.client

import br.com.receitanamedida.core.ai.model.RecipeAiFailureReason
import br.com.receitanamedida.core.ai.model.RecipeAiRequest
import br.com.receitanamedida.core.ai.model.RecipeAiResult
import br.com.receitanamedida.core.ai.model.RecipeInputType
import br.com.receitanamedida.core.ai.validation.StructuredRecipeValidator
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FunctionsRecipeAiClientTest {
    private val request = RecipeAiRequest(
        inputText = "2 xicaras de farinha",
        inputType = RecipeInputType.SingleItem,
        outputLanguageTag = "pt-BR",
        targetUnit = "g",
        itemNameText = null,
        quantityText = null,
    )

    @Test
    fun `envia o request serializado para a function`() = runTest {
        var sent: String? = null
        val client = FunctionsRecipeAiClient(
            invoker = { payload -> sent = payload; CallableResponse(payload = validRecipeJson()) },
            validator = StructuredRecipeValidator(),
        )

        client.adaptRecipe(request)

        val body = JSONObject(requireNotNull(sent))
        assertThat(body.getString("contract_version")).isEqualTo("measure-conversion-v2")
        assertThat(body.getJSONObject("input").getString("fallback_text")).isEqualTo("2 xicaras de farinha")
        assertThat(body.getJSONObject("output").getString("unit")).isEqualTo("g")
    }

    @Test
    fun `devolve sucesso quando a receita respeita o contrato`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { CallableResponse(payload = validRecipeJson()) },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat(result).isInstanceOf(RecipeAiResult.Success::class.java)
        assertThat((result as RecipeAiResult.Success).recipe.schemaVersion).isEqualTo("recipe-ai-v1")
    }

    @Test
    fun `propaga o saldo devolvido pela function`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { CallableResponse(payload = validRecipeJson(), remaining = 4) },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat((result as RecipeAiResult.Success).remaining).isEqualTo(4)
    }

    @Test
    fun `saldo ausente vira nulo`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { CallableResponse(payload = validRecipeJson(), remaining = null) },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat((result as RecipeAiResult.Success).remaining).isNull()
    }

    @Test
    fun `devolve falha quando o invoker lanca`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { throw IllegalStateException("unavailable") },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat(result).isInstanceOf(RecipeAiResult.Failure::class.java)
    }

    @Test
    fun `devolve falha quando a resposta nao e json`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { CallableResponse(payload = "nao e json") },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat(result).isInstanceOf(RecipeAiResult.Failure::class.java)
    }

    @Test
    fun `mapeia limite da instalacao`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { throw CallableException("resource-exhausted", mapOf("scope" to "user", "limit" to 10)) },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat((result as RecipeAiResult.Failure).reason)
            .isEqualTo(RecipeAiFailureReason.DailyLimitReached(10))
    }

    @Test
    fun `mapeia cota do app`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { throw CallableException("resource-exhausted", mapOf("scope" to "app", "limit" to 500)) },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat((result as RecipeAiResult.Failure).reason)
            .isEqualTo(RecipeAiFailureReason.AppQuotaReached(500))
    }

    @Test
    fun `mapeia falha de verificacao do app`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { throw CallableException("unauthenticated", null) },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat((result as RecipeAiResult.Failure).reason)
            .isEqualTo(RecipeAiFailureReason.AccessVerificationFailed)
    }

    @Test
    fun `mapeia precondicao falha como verificacao do app`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { throw CallableException("failed-precondition", null) },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat((result as RecipeAiResult.Failure).reason)
            .isEqualTo(RecipeAiFailureReason.AccessVerificationFailed)
    }

    @Test
    fun `erro desconhecido continua sendo Unknown`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { throw IllegalStateException("qualquer coisa") },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat((result as RecipeAiResult.Failure).reason)
            .isEqualTo(RecipeAiFailureReason.Unknown)
    }

    private fun validRecipeJson(): String = """
        {
          "schema_version": "recipe-ai-v1",
          "title": "Farinha de trigo",
          "target": { "profile": "br_metric" },
          "groups": [
            {
              "name": "Ingredientes",
              "items": [
                {
                  "id": "1",
                  "original_text": "2 xicaras de farinha",
                  "name": "farinha de trigo",
                  "normalized_quantity": 2.0,
                  "normalized_unit": "cup",
                  "converted_quantity": 240.0,
                  "converted_unit": "g",
                  "approximate": true,
                  "optional": false,
                  "alternatives": [],
                  "confidence": "medium"
                }
              ]
            }
          ],
          "preparation": null,
          "metadata": null
        }
    """.trimIndent()
}
