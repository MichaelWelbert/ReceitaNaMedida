package br.com.receitanamedida.data.repository

import br.com.receitanamedida.data.api.recipe.RecipeAiClient
import br.com.receitanamedida.data.api.recipe.RecipeAiRequest
import br.com.receitanamedida.data.api.recipe.RecipeInputType
import br.com.receitanamedida.data.api.recipe.toRequest
import br.com.receitanamedida.data.network.NetworkMonitor
import br.com.receitanamedida.domain.model.MeasurementProfileId
import br.com.receitanamedida.domain.model.QuickConversionInput
import br.com.receitanamedida.domain.model.RecipeAiFailureReason
import br.com.receitanamedida.domain.model.RecipeAiResult
import br.com.receitanamedida.domain.repository.RecipeRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class RecipeRepositoryImpl @Inject constructor(
    private val client: RecipeAiClient,
    private val networkMonitor: NetworkMonitor,
    private val usage: UsageStore,
) : RecipeRepository {
    override suspend fun convert(input: QuickConversionInput, languageTag: String) =
        request(input.toRequest(languageTag))

    override suspend fun adapt(input: String, languageTag: String, profileId: MeasurementProfileId?) =
        request(
            RecipeAiRequest(
                inputText = input,
                inputType = RecipeInputType.Recipe,
                outputLanguageTag = languageTag,
                measurementProfileId = profileId?.name,
            ),
        )

    private suspend fun request(input: RecipeAiRequest): RecipeAiResult {
        val response = try {
            if (!networkMonitor.isOnline()) return RecipeAiResult.Failure(RecipeAiFailureReason.NoConnection)
            client.adaptRecipe(input)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            RecipeAiResult.Failure()
        }
        usage.record(response)
        return response
    }
}
