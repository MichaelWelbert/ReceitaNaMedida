package br.com.receitanamedida.domain.usecase.recipe

import br.com.receitanamedida.domain.model.AdaptedRecipe
import br.com.receitanamedida.domain.model.ConversionHistoryEntryType
import br.com.receitanamedida.domain.model.HistorySnapshot
import br.com.receitanamedida.domain.repository.ConversionHistoryRepository
import br.com.receitanamedida.domain.repository.EntitlementRepository

class SaveRecipeUseCase(
    private val history: ConversionHistoryRepository,
    private val entitlement: EntitlementRepository,
) {
    suspend operator fun invoke(title: String, source: String, recipe: AdaptedRecipe): Result {
        val label = title.trim().ifBlank {
            recipe.title?.takeIf { it.isNotBlank() }
                ?: source.lineSequence().firstOrNull { it.isNotBlank() }?.trim()
                ?: source
        }
        val limit = entitlement.state.value.savedRecipesLimit
        val snapshot = HistorySnapshot(label, recipe.copy(title = label), ConversionHistoryEntryType.SavedRecipe)
        return if (history.saveRecipe(snapshot, limit)) Result.Saved else Result.LimitReached(requireNotNull(limit))
    }

    sealed interface Result {
        data object Saved : Result
        data class LimitReached(val limit: Int) : Result
    }
}
