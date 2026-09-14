package br.com.receitanamedida.core.domain.parser

import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.FillKind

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
)
