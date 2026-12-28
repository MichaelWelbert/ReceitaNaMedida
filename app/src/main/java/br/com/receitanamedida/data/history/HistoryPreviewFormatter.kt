package br.com.receitanamedida.data.history

import br.com.receitanamedida.domain.model.AdaptedIngredientItem
import br.com.receitanamedida.domain.model.AdaptedRecipe

internal fun AdaptedRecipe.toHistorySnapshot(): String =
    buildString {
        title?.let {
            appendLine(it)
            appendLine()
        }
        groups.forEach { group ->
            if (isNotEmpty()) appendLine()
            appendLine(group.name)
            group.items.forEach { item ->
                appendLine("- ${item.historyLine()}")
            }
        }
        preparation?.adaptedText?.takeIf { it.isNotBlank() }?.let {
            appendLine()
            appendLine(it)
        }
    }.trim()

private fun AdaptedIngredientItem.historyLine(): String =
    buildString {
        if (approximate) append("~")
        if (convertedQuantity != null && convertedUnit != null) {
            append(convertedQuantity.formatAmount())
            append(' ')
            append(convertedUnit)
            append(' ')
        }
        append(name)
    }

private fun Double.formatAmount(): String =
    if (this % 1.0 == 0.0) toInt().toString() else toString().replace('.', ',')
