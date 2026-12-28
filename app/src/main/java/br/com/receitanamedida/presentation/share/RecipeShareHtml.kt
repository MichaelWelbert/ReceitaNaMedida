package br.com.receitanamedida.presentation.share

import br.com.receitanamedida.domain.model.AdaptedIngredientItem
import br.com.receitanamedida.domain.model.AdaptedRecipe
import java.text.NumberFormat
import java.util.Locale

internal data class RecipeShareLabels(
    val languageTag: String,
    val titleFallback: String,
    val appName: String,
    val adaptedLabel: String,
    val ingredientsTitle: String,
    val preparationTitle: String,
    val originalMeasureFormat: String,
    val approximateLabel: String,
    val noteText: String,
    val generatedByLabel: String,
    val generatedDate: String,
    val siteLabel: String,
    val targetLabel: String,
    val ingredientCountLabel: String,
    val scaleChipLabel: String?,
)

internal fun buildRecipeShareHtml(
    template: String,
    recipe: AdaptedRecipe,
    labels: RecipeShareLabels,
): String {
    val locale = Locale.forLanguageTag(labels.languageTag)
    val numberFormat = NumberFormat.getNumberInstance(locale).apply {
        maximumFractionDigits = 2
        isGroupingUsed = false
    }
    val ingredients = buildString {
        recipe.groups.forEach { group ->
            if (recipe.groups.size > 1 && group.name.isNotBlank()) {
                append("<div class=\"inggroup\">${group.name.escapeHtml()}</div>")
            }
            group.items.forEach { item ->
                append("<div class=\"ing\">")
                item.shareAmount(numberFormat)?.let {
                    append("<div class=\"amount\">${it.escapeHtml()}</div>")
                }
                append("<div class=\"name\">${item.name.escapeHtml()}</div>")
                if (item.originalText.isNotBlank()) {
                    val original = String.format(locale, labels.originalMeasureFormat, item.originalText)
                    append("<div class=\"orig\">${original.escapeHtml()}</div>")
                }
                if (item.approximate) {
                    append("<span class=\"tag\">${labels.approximateLabel.escapeHtml()}</span>")
                }
                append("</div>")
            }
        }
    }
    val steps = recipe.preparation?.adaptedText.orEmpty().lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { it.replace(Regex("^(?:\\d+[.)]|[-*])\\s+"), "") }
        .toList()
    val preparation = if (steps.isEmpty()) "" else buildString {
        append("<h2>${labels.preparationTitle.escapeHtml()}<span class=\"rule\"></span></h2>")
        steps.forEachIndexed { index, step ->
            append("<div class=\"step\"><span class=\"n\">${index + 1}</span><p>${step.emphasizedHtml()}</p></div>")
        }
        append("<div class=\"note\">")
        append("<svg viewBox=\"0 0 24 24\"><circle cx=\"12\" cy=\"12\" r=\"8.6\"/><path d=\"M12 7.6v5M12 15.8v.2\"/></svg>")
        append("<span>${labels.noteText.escapeHtml()}</span></div>")
    }
    val chips = buildString {
        labels.scaleChipLabel?.let { append("<span class=\"chip\">${it.escapeHtml()}</span>") }
        append("<span class=\"chip\">${labels.targetLabel.escapeHtml()}</span>")
        append("<span class=\"chip plain\">${labels.ingredientCountLabel.escapeHtml()}</span>")
    }
    val replacements = mapOf(
        "languageTag" to labels.languageTag.escapeHtml(),
        "title" to (recipe.title?.takeIf { it.isNotBlank() } ?: labels.titleFallback).escapeHtml(),
        "appName" to labels.appName.escapeHtml(),
        "adaptedLabel" to labels.adaptedLabel.escapeHtml(),
        "ingredientsTitle" to labels.ingredientsTitle.escapeHtml(),
        "generatedByLabel" to labels.generatedByLabel.escapeHtml(),
        "generatedDate" to labels.generatedDate.escapeHtml(),
        "siteLabel" to labels.siteLabel.escapeHtml(),
        "chips" to chips,
        "ingredients" to ingredients,
        "preparation" to preparation,
    )
    // Replace only template tokens, never placeholders that happen to be in recipe text.
    return Regex("\\{\\{([a-zA-Z]+)\\}\\}").replace(template) { replacements.getValue(it.groupValues[1]) }
}

private fun AdaptedIngredientItem.shareAmount(format: NumberFormat): String? {
    val quantity = convertedQuantity ?: normalizedQuantity ?: return null
    val unit = if (convertedQuantity != null) convertedUnit else normalizedUnit
    return buildString {
        if (approximate) append("~")
        append(format.format(quantity))
        unit?.takeIf { it.isNotBlank() }?.let { append(" $it") }
    }
}

private fun String.escapeHtml(): String = buildString {
    this@escapeHtml.forEach { character ->
        append(when (character) {
            '&' -> "&amp;"
            '<' -> "&lt;"
            '>' -> "&gt;"
            '"' -> "&quot;"
            '\'' -> "&#39;"
            else -> character.toString()
        })
    }
}

private fun String.emphasizedHtml(): String =
    Regex("\\*\\*(.+?)\\*\\*").replace(escapeHtml()) { "<strong>${it.groupValues[1]}</strong>" }
