package br.com.receitanamedida.domain.model

data class ConversionHistoryEntry(
    val id: Long,
    val createdAtEpochMillis: Long,
    val inputText: String,
    val resultText: String,
    val schemaVersion: String,
    val hasApproximation: Boolean,
    val entryType: ConversionHistoryEntryType,
    val recipe: AdaptedRecipe? = null,
)

enum class ConversionHistoryEntryType { QuickConversion, SavedRecipe }

data class HistorySnapshot(
    val label: String,
    val recipe: AdaptedRecipe,
    val type: ConversionHistoryEntryType,
)
