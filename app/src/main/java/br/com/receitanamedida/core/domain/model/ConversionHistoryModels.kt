package br.com.receitanamedida.core.domain.model

data class ConversionHistoryEntry(
    val id: Long,
    val createdAtEpochMillis: Long,
    val inputText: String,
    val resultText: String,
    val catalogVersion: String,
    val hasApproximation: Boolean,
)

data class NewConversionHistoryEntry(
    val createdAtEpochMillis: Long,
    val inputText: String,
    val resultText: String,
    val catalogVersion: String,
    val hasApproximation: Boolean,
)
