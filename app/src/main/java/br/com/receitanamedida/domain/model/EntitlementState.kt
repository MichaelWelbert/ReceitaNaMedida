package br.com.receitanamedida.domain.model

enum class SubscriptionPlan { Free, Premium }

data class AdaptationAllowance(
    val remaining: Int = 0,
    val limit: Int = 0,
    val period: String = "DAILY",
    val rewardedAvailable: Boolean = false,
    val rewardedRemainingToday: Int = 0,
)

/** Politica recebida da Function, que a resolve a partir do Firebase Remote Config. */
data class UsagePolicy(
    val freeDailyBase: Int = 0,
    val rewardedBonusLimit: Int = 0,
    val premiumMonthlyLimit: Int = 0,
    val freeSavedRecipesLimit: Int = 0,
)

data class EntitlementState(
    val plan: SubscriptionPlan = SubscriptionPlan.Free,
    val adaptations: AdaptationAllowance = AdaptationAllowance(),
    val savedRecipesLimit: Int? = null,
    val policy: UsagePolicy = UsagePolicy(),
    val loaded: Boolean = false,
    val knownRemaining: Int? = adaptations.remaining.takeIf { loaded },
) {
    val isPremium: Boolean get() = plan == SubscriptionPlan.Premium
}
