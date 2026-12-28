package br.com.receitanamedida.data.repository

import br.com.receitanamedida.domain.model.AdaptationAllowance
import br.com.receitanamedida.domain.model.AdaptedRecipe
import br.com.receitanamedida.domain.model.EntitlementState
import br.com.receitanamedida.domain.model.RecipeAiFailureReason
import br.com.receitanamedida.domain.model.RecipeAiResult
import br.com.receitanamedida.domain.model.SubscriptionPlan
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class UsageStoreTest {
    private val store = UsageStore()
    private val premium = EntitlementState(
        plan = SubscriptionPlan.Premium,
        adaptations = AdaptationAllowance(remaining = 12, limit = 100),
        loaded = true,
    )

    @Test
    fun legacyResponseUpdatesBalanceWithoutAssumingThePlanIsLoaded() {
        assertThat(store.state.value.knownRemaining).isNull()
        val recipe = AdaptedRecipe("recipe-ai-v1", "Bolo", "br", groups = emptyList(), preparation = null, metadata = null)
        store.record(RecipeAiResult.Success(recipe, remaining = 1))
        assertThat(store.state.value.knownRemaining).isEqualTo(1)
        assertThat(store.state.value.loaded).isFalse()
    }

    @Test
    fun dailyRefusalClearsOnlyTheBalance() {
        store.update(premium)
        store.record(RecipeAiResult.Failure(RecipeAiFailureReason.DailyLimitReached(12)))
        val state = store.state.value
        assertThat(state.adaptations.remaining).isEqualTo(0)
        assertThat(state.adaptations.limit).isEqualTo(100)
        assertThat(state.isPremium).isTrue()
    }

    @Test
    fun failedConnectionKeepsTheLastKnownPlan() {
        store.update(premium)
        store.record(RecipeAiResult.Failure(RecipeAiFailureReason.NoConnection))
        assertThat(store.state.value).isEqualTo(premium)
    }
}
