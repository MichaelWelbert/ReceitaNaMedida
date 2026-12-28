package br.com.receitanamedida.domain.model

sealed interface RecipeAiFailureReason {
    data object EmptyRecipeInput : RecipeAiFailureReason
    data object EmptyQuickInput : RecipeAiFailureReason
    data object EmptyTargetUnit : RecipeAiFailureReason
    data object NoConnection : RecipeAiFailureReason
    data class SavedRecipesLimitReached(val limit: Int) : RecipeAiFailureReason
    data class DailyLimitReached(val limit: Int) : RecipeAiFailureReason
    data class FreeDailyLimitReached(val limit: Int) : RecipeAiFailureReason
    data class RewardedLimitReached(val limit: Int) : RecipeAiFailureReason
    data class PremiumMonthlyLimitReached(val limit: Int) : RecipeAiFailureReason
    data class AppQuotaReached(val limit: Int) : RecipeAiFailureReason
    data class InputTooLong(val limit: Int) : RecipeAiFailureReason
    data object AccessVerificationFailed : RecipeAiFailureReason
    data object Unknown : RecipeAiFailureReason
}

sealed interface RecipeAiResult {
    data class Success(
        val recipe: AdaptedRecipe,
        val remaining: Int? = null,
        val usage: EntitlementState? = null,
    ) : RecipeAiResult

    data class Failure(
        val reason: RecipeAiFailureReason = RecipeAiFailureReason.Unknown,
    ) : RecipeAiResult
}
