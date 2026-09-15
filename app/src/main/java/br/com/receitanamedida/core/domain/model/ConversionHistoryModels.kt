package br.com.receitanamedida.core.domain.model

data class ConversionHistoryEntry(
    val id: Long,
    val createdAtEpochMillis: Long,
    val inputText: String,
    val resultText: String,
    val schemaVersion: String,
    val hasApproximation: Boolean,
    val entryType: ConversionHistoryEntryType,
)

data class NewConversionHistoryEntry(
    val createdAtEpochMillis: Long,
    val inputText: String,
    val resultText: String,
    val schemaVersion: String,
    val hasApproximation: Boolean,
    val entryType: ConversionHistoryEntryType,
)

enum class ConversionHistoryEntryType(val storedValue: String) {
    QuickConversion("quick_conversion"),
    SavedRecipe("saved_recipe"),
    ;

    companion object {
        fun fromStoredValue(value: String?): ConversionHistoryEntryType =
            entries.firstOrNull { it.storedValue == value } ?: QuickConversion
    }
}
