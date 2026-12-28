package br.com.receitanamedida.data.repository

import br.com.receitanamedida.domain.model.EntitlementState
import br.com.receitanamedida.domain.model.RecipeAiFailureReason
import br.com.receitanamedida.domain.model.RecipeAiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsageStore @Inject constructor() {
    private val current = MutableStateFlow(EntitlementState())
    val state = current.asStateFlow()

    fun update(usage: EntitlementState) {
        current.value = usage
    }

    fun record(result: RecipeAiResult) {
        current.update { previous ->
            when (result) {
                is RecipeAiResult.Success -> result.usage ?: result.remaining?.let { previous.withRemaining(it) } ?: previous
                is RecipeAiResult.Failure -> when (result.reason) {
                    is RecipeAiFailureReason.FreeDailyLimitReached,
                    is RecipeAiFailureReason.DailyLimitReached -> previous.withRemaining(0)
                    else -> previous
                }
            }
        }
    }

    private fun EntitlementState.withRemaining(count: Int) =
        copy(adaptations = adaptations.copy(remaining = count), knownRemaining = count)
}
