package br.com.receitanamedida.presentation.ui.shared

import androidx.compose.foundation.layout.size
import br.com.receitanamedida.domain.model.AdaptedIngredientItem
import br.com.receitanamedida.domain.model.AdaptedRecipe
import br.com.receitanamedida.domain.model.MeasurementProfileId

private fun Double.formatAmount(): String =
    if (this % 1.0 == 0.0) toInt().toString() else toString().replace('.', ',')

internal fun Double.formatQuickAmount(): String =
    if (this % 1.0 == 0.0) toInt().toString() else toString().replace('.', ',')

internal fun String.historyResultPreview(): String =
    lineSequence()
        .map { it.trim() }
        .firstOrNull { it.startsWith("-") }
        ?.removePrefix("-")
        ?.trim()
        ?: lineSequence()
            .map { it.trim() }
            .firstOrNull { line ->
                line.isNotBlank() &&
                    !line.startsWith("Destino:") &&
                    !line.equals("Modo de preparo", ignoreCase = true)
            }
        ?: this

internal fun AdaptedIngredientItem.resultAmountText(): String =
    run {
        val prefix = if (approximate && (convertedQuantity != null || normalizedQuantity != null)) "~" else ""
        when {
            convertedQuantity != null && convertedUnit != null -> "$prefix${convertedQuantity.formatAmount()} $convertedUnit"
            normalizedQuantity != null && normalizedUnit != null -> "$prefix${normalizedQuantity.formatAmount()} $normalizedUnit"
            normalizedQuantity != null -> "$prefix${normalizedQuantity.formatAmount()}"
            else -> "-"
        }
    }

internal fun AdaptedRecipe.savedRecipeProfileId(): MeasurementProfileId =
    runCatching { MeasurementProfileId.valueOf(target.substringBefore(" | ").substringBefore(" - ")) }
        .getOrDefault(MeasurementProfileId.METRIC_INTL)

internal fun String.recipeSteps(): List<String> {
    val lines = lineSequence()
        .map { it.trim().trimStart('-', '*', ' ') }
        .map { line -> line.replace(Regex("^\\d+[.)]\\s*"), "") }
        .filter { it.isNotBlank() }
        .toList()
        .ifEmpty { listOf(trim()) }
    if (lines.size > 1) return lines

    val singleLine = lines.firstOrNull().orEmpty()
    val sentenceSteps = singleLine
        .split(Regex("(?<=[.!?])\\s+"))
        .map { it.trim() }
        .filter { it.isNotBlank() }
    return sentenceSteps.takeIf { it.size > 1 } ?: lines
}
