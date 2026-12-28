package br.com.receitanamedida.presentation.ui.shared

import android.content.Context
import br.com.receitanamedida.R

internal fun RecipeAiError.message(context: Context): String = when (this) {
    RecipeAiError.EmptyRecipeInput -> context.getString(R.string.error_empty_recipe_input)
    RecipeAiError.EmptyQuickInput -> context.getString(R.string.error_empty_quick_input)
    RecipeAiError.EmptyTargetUnit -> context.getString(R.string.error_empty_target_unit)
    RecipeAiError.RequestFailed -> context.getString(R.string.error_ai_request_failed)
    is RecipeAiError.DailyLimitReached -> context.getString(R.string.error_daily_limit_reached, limit)
    is RecipeAiError.FreeDailyLimitReached -> context.getString(R.string.error_free_daily_limit_reached, limit)
    is RecipeAiError.RewardedLimitReached -> context.getString(R.string.error_rewarded_limit_reached, limit)
    is RecipeAiError.PremiumMonthlyLimitReached ->
        context.getString(R.string.error_premium_monthly_limit_reached, limit)
    is RecipeAiError.SavedRecipesLimitReached -> context.getString(R.string.error_saved_recipes_limit_reached, limit)
    RecipeAiError.RewardedUnavailable -> context.getString(R.string.error_rewarded_unavailable)
    is RecipeAiError.AppQuotaReached -> context.getString(R.string.error_app_quota_reached)
    is RecipeAiError.InputTooLong -> context.getString(R.string.error_input_too_long, limit)
    RecipeAiError.NoConnection -> context.getString(R.string.error_no_connection)
    RecipeAiError.AccessVerificationFailed -> context.getString(R.string.error_access_verification_failed)
}
