package br.com.receitanamedida.core.domain.parser

import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.FillKind
import br.com.receitanamedida.core.domain.model.IngredientLineCorrection

enum class ParsedLineStatus {
    Parsed,
    Unrecognized,
}

enum class QuantityRelation {
    Simple,
    Range,
    Alternative,
    Sum,
    None,
}

data class ParsedQuantityPart(
    val quantity: Double,
    val unit: CulinaryUnit,
    val unitText: String,
)

data class ParsedIngredientLine(
    val originalText: String,
    val status: ParsedLineStatus,
    val relation: QuantityRelation,
    val quantity: Double?,
    val quantityUpper: Double? = null,
    val unit: CulinaryUnit? = null,
    val unitText: String? = null,
    val ingredientName: String? = null,
    val ingredientId: String? = null,
    val fill: FillKind = FillKind.Unspecified,
    val explicitGramEquivalent: Double? = null,
    val packageGramEquivalent: Double? = null,
    val parts: List<ParsedQuantityPart> = emptyList(),
) {
    fun withCorrection(correction: IngredientLineCorrection): ParsedIngredientLine =
        copy(
            quantity = correction.quantity ?: quantity,
            unit = correction.unit ?: unit,
            ingredientId = correction.ingredientId ?: ingredientId,
            ingredientName = correction.ingredientName ?: ingredientName,
            fill = correction.fill ?: fill,
        )
}
