package br.com.receitanamedida.presentation.ui.shared

import br.com.receitanamedida.domain.model.RecipeAiFailureReason

sealed interface RecipeAiUiEvent {
    data class Error(val error: RecipeAiError) : RecipeAiUiEvent
    data object RecipeAdapted : RecipeAiUiEvent
    data object QuickConversionCompleted : RecipeAiUiEvent
}

sealed interface RecipeAiError {
    data object EmptyRecipeInput : RecipeAiError
    data object EmptyQuickInput : RecipeAiError
    data object EmptyTargetUnit : RecipeAiError
    data object RequestFailed : RecipeAiError
    data class DailyLimitReached(val limit: Int) : RecipeAiError
    data class FreeDailyLimitReached(val limit: Int) : RecipeAiError
    data class RewardedLimitReached(val limit: Int) : RecipeAiError
    data class PremiumMonthlyLimitReached(val limit: Int) : RecipeAiError
    data class SavedRecipesLimitReached(val limit: Int) : RecipeAiError
    data object RewardedUnavailable : RecipeAiError
    data class AppQuotaReached(val limit: Int) : RecipeAiError
    data class InputTooLong(val limit: Int) : RecipeAiError
    data object NoConnection : RecipeAiError
    data object AccessVerificationFailed : RecipeAiError
}

internal fun RecipeAiFailureReason.toUiError(): RecipeAiError = when (this) {
    RecipeAiFailureReason.EmptyRecipeInput -> RecipeAiError.EmptyRecipeInput
    RecipeAiFailureReason.EmptyQuickInput -> RecipeAiError.EmptyQuickInput
    RecipeAiFailureReason.EmptyTargetUnit -> RecipeAiError.EmptyTargetUnit
    RecipeAiFailureReason.NoConnection -> RecipeAiError.NoConnection
    is RecipeAiFailureReason.SavedRecipesLimitReached -> RecipeAiError.SavedRecipesLimitReached(limit)

    is RecipeAiFailureReason.DailyLimitReached -> RecipeAiError.DailyLimitReached(limit)
    is RecipeAiFailureReason.FreeDailyLimitReached -> RecipeAiError.FreeDailyLimitReached(limit)
    is RecipeAiFailureReason.RewardedLimitReached -> RecipeAiError.RewardedLimitReached(limit)
    is RecipeAiFailureReason.PremiumMonthlyLimitReached -> RecipeAiError.PremiumMonthlyLimitReached(limit)
    is RecipeAiFailureReason.AppQuotaReached -> RecipeAiError.AppQuotaReached(limit)
    is RecipeAiFailureReason.InputTooLong -> RecipeAiError.InputTooLong(limit)
    RecipeAiFailureReason.AccessVerificationFailed -> RecipeAiError.AccessVerificationFailed
    RecipeAiFailureReason.Unknown -> RecipeAiError.RequestFailed
}
