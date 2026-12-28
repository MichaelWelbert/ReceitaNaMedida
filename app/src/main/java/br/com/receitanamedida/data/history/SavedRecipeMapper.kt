package br.com.receitanamedida.data.history

import br.com.receitanamedida.data.api.recipe.RecipeAiJsonParser
import br.com.receitanamedida.data.database.entity.ConversionHistoryEntity
import br.com.receitanamedida.domain.model.AdaptedIngredientItem
import br.com.receitanamedida.domain.model.AdaptedPreparation
import br.com.receitanamedida.domain.model.AdaptedRecipe
import br.com.receitanamedida.domain.model.ConversionHistoryEntry
import br.com.receitanamedida.domain.model.ConversionHistoryEntryType
import br.com.receitanamedida.domain.model.HistorySnapshot
import br.com.receitanamedida.domain.model.MeasurementProfileId
import br.com.receitanamedida.domain.model.RecipeAiConfidence
import br.com.receitanamedida.domain.model.RecipeGroup

internal fun HistorySnapshot.toEntity() = ConversionHistoryEntity(
    createdAtEpochMillis = System.currentTimeMillis(),
    inputText = label,
    resultText = if (type == ConversionHistoryEntryType.SavedRecipe) {
        RecipeAiJsonParser.recipeJson(recipe)
    } else {
        recipe.toHistorySnapshot()
    },
    schemaVersion = recipe.schemaVersion,
    hasApproximation = recipe.groups.any { group -> group.items.any { it.approximate } },
    entryType = type.storedValue,
)

internal val ConversionHistoryEntryType.storedValue: String
    get() = when (this) {
        ConversionHistoryEntryType.QuickConversion -> "quick_conversion"
        ConversionHistoryEntryType.SavedRecipe -> "saved_recipe"
    }

internal fun ConversionHistoryEntity.toDomain(): ConversionHistoryEntry {
    val saved = entryType == ConversionHistoryEntryType.SavedRecipe.storedValue
    val recipe = if (saved) savedRecipe() else null
    return ConversionHistoryEntry(
        id = id,
        createdAtEpochMillis = createdAtEpochMillis,
        inputText = inputText,
        resultText = recipe?.toHistorySnapshot() ?: resultText,
        schemaVersion = schemaVersion,
        hasApproximation = hasApproximation,
        entryType = if (saved) ConversionHistoryEntryType.SavedRecipe else ConversionHistoryEntryType.QuickConversion,
        recipe = recipe,
    )
}

internal fun ConversionHistoryEntity.savedRecipe(): AdaptedRecipe {
    val raw = resultText.trim()
    if (raw.startsWith("{")) {
        runCatching { RecipeAiJsonParser.parse(raw) }
            .getOrNull()
            ?.let { return it.copy(title = it.title ?: inputText) }
    }

    val lines = resultText
        .lineSequence()
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .toList()
    val itemLines = lines.filter { it.startsWith("-") }
    val lastItemIndex = lines.indexOfLast { it.startsWith("-") }
    val preparation = if (lastItemIndex >= 0) {
        lines.drop(lastItemIndex + 1).joinToString("\n").takeIf { it.isNotBlank() }
    } else {
        null
    }

    return AdaptedRecipe(
        schemaVersion = schemaVersion,
        title = inputText.takeIf { it.isNotBlank() } ?: lines.firstOrNull(),
        target = MeasurementProfileId.BR_METRIC.name,
        groups = listOf(
            RecipeGroup(
                name = "Ingredientes",
                items = itemLines.mapIndexed { index, line -> line.toLegacyIngredient(index) },
            ),
        ),
        preparation = preparation?.let {
            AdaptedPreparation(
                adaptedText = it,
            )
        },
        metadata = null,
    )
}

private fun String.toLegacyIngredient(index: Int): AdaptedIngredientItem {
    val text = removePrefix("-").trim()
    val match = Regex("^~?([\\d.,]+)\\s+([^\\s]+)\\s+(.+)$").find(text)
    val quantity = match?.groupValues?.getOrNull(1)?.replace(',', '.')?.toDoubleOrNull()
    val unit = match?.groupValues?.getOrNull(2)
    val name = match?.groupValues?.getOrNull(3)?.takeIf { it.isNotBlank() } ?: text

    return AdaptedIngredientItem(
        id = "saved-${index + 1}",
        originalText = text,
        name = name,
        normalizedQuantity = quantity,
        normalizedUnit = unit,
        convertedQuantity = quantity,
        convertedUnit = unit,
        approximate = text.startsWith("~"),
        optional = false,
        alternatives = emptyList(),
        confidence = RecipeAiConfidence.Medium,
    )
}
