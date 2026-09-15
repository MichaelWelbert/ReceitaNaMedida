package br.com.receitanamedida.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversion_history")
data class ConversionHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val createdAtEpochMillis: Long,
    val inputText: String,
    val resultText: String,
    val schemaVersion: String,
    val hasApproximation: Boolean,
    val entryType: String,
)
