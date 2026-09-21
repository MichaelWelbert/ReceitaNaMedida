package br.com.receitanamedida.core.ai.client

import br.com.receitanamedida.core.ai.model.RecipeAiFailureReason

fun Throwable.toFailureReason(): RecipeAiFailureReason {
    val failure = this as? CallableException ?: return RecipeAiFailureReason.Unknown
    if (failure.code in setOf("unauthenticated", "failed-precondition", "permission-denied")) {
        return RecipeAiFailureReason.AccessVerificationFailed
    }
    val limit = (failure.details?.get("limit") as? Number)?.toInt() ?: return RecipeAiFailureReason.Unknown
    return when {
        failure.code == "resource-exhausted" && failure.details?.get("scope") == "free_daily_limit" ->
            RecipeAiFailureReason.FreeDailyLimitReached(limit)
        failure.code == "resource-exhausted" && failure.details?.get("scope") == "rewarded_limit" ->
            RecipeAiFailureReason.RewardedLimitReached(limit)
        failure.code == "resource-exhausted" && failure.details?.get("scope") == "premium_monthly" ->
            RecipeAiFailureReason.PremiumMonthlyLimitReached(limit)
        failure.code == "resource-exhausted" && failure.details?.get("scope") == "user" ->
            RecipeAiFailureReason.DailyLimitReached(limit)
        failure.code == "resource-exhausted" && failure.details?.get("scope") == "app" ->
            RecipeAiFailureReason.AppQuotaReached(limit)
        failure.code == "invalid-argument" -> RecipeAiFailureReason.InputTooLong(limit)
        else -> RecipeAiFailureReason.Unknown
    }
}
