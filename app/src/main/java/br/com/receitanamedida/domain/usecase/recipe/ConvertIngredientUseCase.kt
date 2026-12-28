package br.com.receitanamedida.domain.usecase.recipe

import br.com.receitanamedida.domain.model.ConversionHistoryEntryType
import br.com.receitanamedida.domain.model.HistorySnapshot
import br.com.receitanamedida.domain.model.QuickConversionInput
import br.com.receitanamedida.domain.model.RecipeAiResult
import br.com.receitanamedida.domain.repository.ConversionHistoryRepository
import br.com.receitanamedida.domain.repository.RecipeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ConvertIngredientUseCase(
    private val recipes: RecipeRepository,
    private val history: ConversionHistoryRepository,
) {
    operator fun invoke(input: QuickConversionInput, languageTag: String): Flow<RecipeAiResult> = flow {
        val error = input.validationError()
        if (error != null) {
            emit(RecipeAiResult.Failure(error))
            return@flow
        }

        val result = recipes.convert(input, languageTag)
        emit(result)
        // The server already spent the credit. History is best effort after delivery.
        if (result is RecipeAiResult.Success) {
            try {
                history.recordConversion(
                    HistorySnapshot(input.description(), result.recipe, ConversionHistoryEntryType.QuickConversion),
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // The converted ingredient is still usable if local storage fails.
            }
        }
    }
}
