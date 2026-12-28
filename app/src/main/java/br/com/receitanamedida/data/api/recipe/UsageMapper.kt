package br.com.receitanamedida.data.api.recipe

import br.com.receitanamedida.domain.model.AdaptationAllowance
import br.com.receitanamedida.domain.model.EntitlementState
import br.com.receitanamedida.domain.model.SubscriptionPlan
import br.com.receitanamedida.domain.model.UsagePolicy

internal fun parseUsage(value: Map<*, *>?): EntitlementState? {
    val plan = when (value?.get("plan")) {
        "PREMIUM" -> SubscriptionPlan.Premium
        "FREE" -> SubscriptionPlan.Free
        else -> return null
    }
    val adaptations = value["adaptations"] as? Map<*, *> ?: return null
    val savedRecipes = value["savedRecipes"] as? Map<*, *>
    val policy = value["policy"] as? Map<*, *> ?: return null
    return EntitlementState(
        plan = plan,
        adaptations = AdaptationAllowance(
            remaining = (adaptations["remaining"] as? Number)?.toInt() ?: 0,
            limit = (adaptations["limit"] as? Number)?.toInt() ?: 0,
            period = adaptations["period"] as? String ?: "DAILY",
            rewardedAvailable = adaptations["rewardedAvailable"] as? Boolean ?: false,
            rewardedRemainingToday = (adaptations["rewardedRemainingToday"] as? Number)?.toInt() ?: 0,
        ),
        savedRecipesLimit = (savedRecipes?.get("limit") as? Number)?.toInt(),
        policy = UsagePolicy(
            freeDailyBase = (policy["freeDailyBase"] as? Number)?.toInt() ?: 0,
            rewardedBonusLimit = (policy["rewardedBonusLimit"] as? Number)?.toInt() ?: 0,
            premiumMonthlyLimit = (policy["premiumMonthlyLimit"] as? Number)?.toInt() ?: 0,
            freeSavedRecipesLimit = (policy["freeSavedRecipesLimit"] as? Number)?.toInt() ?: 0,
        ),
        loaded = true,
    )
}
