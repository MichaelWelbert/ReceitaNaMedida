package br.com.receitanamedida.presentation.ui.recipeadaptation

object RecipeInputDisplay {
    private const val COUNTER_THRESHOLD = 0.75
    private const val LOW_BALANCE = 2

    // Derivado do limite: mudar o limite move o ponto de aparicao junto.
    fun shouldShowCounter(length: Int, limit: Int): Boolean =
        length >= limit * COUNTER_THRESHOLD

    fun isOverLimit(length: Int, limit: Int): Boolean = length > limit

    fun canSubmit(length: Int, limit: Int): Boolean = length in 1..limit

    fun shouldWarnLowBalance(remaining: Int?): Boolean =
        remaining != null && remaining <= LOW_BALANCE
}
