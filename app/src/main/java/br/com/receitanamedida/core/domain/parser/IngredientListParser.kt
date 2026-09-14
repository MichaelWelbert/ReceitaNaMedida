package br.com.receitanamedida.core.domain.parser

import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.FillKind
import br.com.receitanamedida.core.domain.repository.IngredientRepository

class IngredientListParser(
    private val ingredientRepository: IngredientRepository,
) {
    fun parse(text: String): List<ParsedIngredientLine> =
        text.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map(::parseLine)
            .toList()

    fun parseLine(rawLine: String): ParsedIngredientLine {
        val line = rawLine.stripListMarker()
        parseSum(rawLine, line)?.let { return it }
        parseRange(rawLine, line)?.let { return it }
        parseAlternative(rawLine, line)?.let { return it }
        return parseSimple(rawLine, line)
    }

    private fun parseSimple(
        rawLine: String,
        line: String,
    ): ParsedIngredientLine {
        val quantityMatch = NUMBER_AT_START.find(line)
            ?: return unrecognized(rawLine)
        val quantity = parseNumber(quantityMatch.value)
            ?: return unrecognized(rawLine)

        val afterQuantity = line.substring(quantityMatch.range.last + 1).trimStart()
        val unitMatch = parseUnitAtStart(afterQuantity)
            ?: return unrecognized(rawLine)
        val afterUnit = afterQuantity.substring(unitMatch.text.length).trimStart()
        val ingredientName = afterUnit.toIngredientName(unitMatch.unit)
        val ingredientId = ingredientName?.let { ingredientRepository.findByAlias(it)?.id }
        val fill = detectFill(line)

        return ParsedIngredientLine(
            originalText = rawLine,
            status = ParsedLineStatus.Parsed,
            relation = QuantityRelation.Simple,
            quantity = quantity,
            unit = unitMatch.unit,
            unitText = unitMatch.text,
            ingredientName = ingredientName,
            ingredientId = ingredientId,
            fill = fill,
            explicitGramEquivalent = explicitGramEquivalent(line, unitMatch.unit),
            packageGramEquivalent = packageGramEquivalent(line, unitMatch.unit),
        )
    }

    private fun parseRange(
        rawLine: String,
        line: String,
    ): ParsedIngredientLine? {
        val match = RANGE_AT_START.find(line) ?: return null
        val lower = parseNumber(match.groupValues[1]) ?: return unrecognized(rawLine)
        val upper = parseNumber(match.groupValues[2]) ?: return unrecognized(rawLine)
        val afterRange = line.substring(match.range.last + 1).trimStart()
        val unitMatch = parseUnitAtStart(afterRange) ?: return unrecognized(rawLine)
        val ingredientName = afterRange.substring(unitMatch.text.length).toIngredientName(unitMatch.unit)

        return ParsedIngredientLine(
            originalText = rawLine,
            status = ParsedLineStatus.Parsed,
            relation = QuantityRelation.Range,
            quantity = lower,
            quantityUpper = upper,
            unit = unitMatch.unit,
            unitText = unitMatch.text,
            ingredientName = ingredientName,
            ingredientId = ingredientName?.let { ingredientRepository.findByAlias(it)?.id },
            fill = detectFill(line),
        )
    }

    private fun parseAlternative(
        rawLine: String,
        line: String,
    ): ParsedIngredientLine? {
        val match = ALTERNATIVE_AT_START.find(line) ?: return null
        val first = parseNumber(match.groupValues[1]) ?: return unrecognized(rawLine)
        val second = parseNumber(match.groupValues[2]) ?: return unrecognized(rawLine)
        val afterAlternative = line.substring(match.range.last + 1).trimStart()
        val unitMatch = parseUnitAtStart(afterAlternative) ?: return unrecognized(rawLine)
        val ingredientName = afterAlternative.substring(unitMatch.text.length).toIngredientName(unitMatch.unit)

        return ParsedIngredientLine(
            originalText = rawLine,
            status = ParsedLineStatus.Parsed,
            relation = QuantityRelation.Alternative,
            quantity = first,
            quantityUpper = second,
            unit = unitMatch.unit,
            unitText = unitMatch.text,
            ingredientName = ingredientName,
            ingredientId = ingredientName?.let { ingredientRepository.findByAlias(it)?.id },
            fill = detectFill(line),
        )
    }

    private fun parseSum(
        rawLine: String,
        line: String,
    ): ParsedIngredientLine? {
        if (!line.contains("+")) return null
        val pieces = line.split("+", limit = 2).map { it.trim() }
        if (pieces.size != 2) return null

        val first = parsePartAtStart(pieces[0]) ?: return unrecognized(rawLine)
        val second = parsePartAtStart(pieces[1]) ?: return unrecognized(rawLine)
        val ingredientName = pieces[1]
            .substringAfter(second.unitText)
            .toIngredientName(second.unit)

        return ParsedIngredientLine(
            originalText = rawLine,
            status = ParsedLineStatus.Parsed,
            relation = QuantityRelation.Sum,
            quantity = first.quantity,
            unit = first.unit,
            unitText = first.unitText,
            ingredientName = ingredientName,
            ingredientId = ingredientName?.let { ingredientRepository.findByAlias(it)?.id },
            fill = detectFill(line),
            parts = listOf(first, second),
        )
    }

    private fun parsePartAtStart(text: String): ParsedQuantityPart? {
        val quantityMatch = NUMBER_AT_START.find(text) ?: return null
        val quantity = parseNumber(quantityMatch.value) ?: return null
        val afterQuantity = text.substring(quantityMatch.range.last + 1).trimStart()
        val unitMatch = parseUnitAtStart(afterQuantity) ?: return null
        return ParsedQuantityPart(
            quantity = quantity,
            unit = unitMatch.unit,
            unitText = unitMatch.text,
        )
    }

    private fun parseUnitAtStart(text: String): UnitMatch? {
        val normalized = text.lowercase()
        val match = UNIT_ALIASES
            .filter { normalized.startsWith(it.alias) && normalized.hasUnitBoundaryAt(it.alias.length) }
            .maxByOrNull { it.alias.length }
            ?: return null
        return UnitMatch(match.unit, text.take(match.alias.length))
    }

    private fun String.hasUnitBoundaryAt(index: Int): Boolean =
        index >= length || !this[index].isLetterOrDigit()

    private fun parseNumber(text: String): Double? {
        val normalized = text.trim()
            .replace(',', '.')
            .replace("½", "1/2")
            .replace("⅓", "1/3")
            .replace("⅔", "2/3")
            .replace("¼", "1/4")
            .replace("¾", "3/4")
        val mixed = MIXED_NUMBER.matchEntire(normalized)
        if (mixed != null) {
            val whole = mixed.groupValues[1].toDoubleOrNull() ?: return null
            val numerator = mixed.groupValues[2].toDoubleOrNull() ?: return null
            val denominator = mixed.groupValues[3].toDoubleOrNull() ?: return null
            if (denominator == 0.0) return null
            return whole + numerator / denominator
        }

        val fraction = FRACTION.matchEntire(normalized)
        if (fraction != null) {
            val numerator = fraction.groupValues[1].toDoubleOrNull() ?: return null
            val denominator = fraction.groupValues[2].toDoubleOrNull() ?: return null
            if (denominator == 0.0) return null
            return numerator / denominator
        }

        return normalized.toDoubleOrNull()
    }

    private fun explicitGramEquivalent(
        line: String,
        unit: CulinaryUnit,
    ): Double? {
        if (unit == CulinaryUnit.Package) return null
        return GRAM_IN_PARENTHESES.find(line)?.groupValues?.get(1)?.let(::parseNumber)
    }

    private fun packageGramEquivalent(
        line: String,
        unit: CulinaryUnit,
    ): Double? {
        if (unit != CulinaryUnit.Package) return null
        return PACKAGE_GRAMS.find(line)?.groupValues?.get(1)?.let(::parseNumber)
    }

    private fun detectFill(line: String): FillKind {
        val normalized = line.lowercase()
        return when {
            "compactad" in normalized -> FillKind.Packed
            "bem cheia" in normalized -> FillKind.Heaped
            "cheia" in normalized || "cheio" in normalized -> FillKind.Full
            "rasa" in normalized || "raso" in normalized -> FillKind.Level
            else -> FillKind.Unspecified
        }
    }

    private fun String.stripListMarker(): String =
        replace(LIST_MARKER, "").trim()

    private fun String.removeIngredientConnector(): String =
        replaceFirst(INGREDIENT_CONNECTOR, "").trim()

    private fun String.toIngredientName(unit: CulinaryUnit): String? =
        removeLeadingFill()
            .removeExplicitGramParentheses()
            .removePackageGramEquivalent(unit)
            .removeIngredientConnector()
            .trim()
            .ifBlank { null }

    private fun String.removeLeadingFill(): String =
        replaceFirst(LEADING_FILL, "").trim()

    private fun String.removeExplicitGramParentheses(): String =
        replace(GRAM_IN_PARENTHESES, "").trim()

    private fun String.removePackageGramEquivalent(unit: CulinaryUnit): String =
        if (unit == CulinaryUnit.Package) {
            replaceFirst(PACKAGE_GRAMS_AT_START, "").trim()
        } else {
            this
        }

    private fun unrecognized(rawLine: String): ParsedIngredientLine = ParsedIngredientLine(
        originalText = rawLine,
        status = ParsedLineStatus.Unrecognized,
        relation = QuantityRelation.None,
        quantity = null,
    )

    private data class UnitAlias(
        val alias: String,
        val unit: CulinaryUnit,
    )

    private data class UnitMatch(
        val unit: CulinaryUnit,
        val text: String,
    )

    companion object {
        private val LIST_MARKER = Regex("""^\s*(?:[-*•]|\d+[.)])\s+""")
        private val NUMBER = """(?:\d+\s+(?:e\s+)?\d+/\d+|\d+/\d+|\d+(?:[,.]\d+)?|[½⅓⅔¼¾])"""
        private val NUMBER_AT_START = Regex("""^$NUMBER""")
        private val RANGE_AT_START = Regex("""^($NUMBER)\s+(?:a|ate|até|-)\s+($NUMBER)\b""")
        private val ALTERNATIVE_AT_START = Regex("""^($NUMBER)\s+(?:ou|o)\s+($NUMBER)\b""")
        private val MIXED_NUMBER = Regex("""^(\d+(?:\.\d+)?)\s+(?:e\s+)?(\d+)/(\d+)$""")
        private val FRACTION = Regex("""^(\d+)/(\d+)$""")
        private val INGREDIENT_CONNECTOR = Regex("""^(?:de|da|do|das|dos)\s+""", RegexOption.IGNORE_CASE)
        private val LEADING_FILL = Regex(
            """^(?:bem\s+cheia|bem\s+cheio|rasa|raso|cheia|cheio|compactada|compactado)\s+""",
            RegexOption.IGNORE_CASE,
        )
        private val GRAM_IN_PARENTHESES = Regex("""\((\d+(?:[,.]\d+)?)\s*g\)""", RegexOption.IGNORE_CASE)
        private val PACKAGE_GRAMS = Regex("""\bde\s+(\d+(?:[,.]\d+)?)\s*g\b""", RegexOption.IGNORE_CASE)
        private val PACKAGE_GRAMS_AT_START = Regex("""^(?:de\s+)?\d+(?:[,.]\d+)?\s*g\b""", RegexOption.IGNORE_CASE)
        private val UNIT_ALIASES = listOf(
            UnitAlias("colheres de sopa", CulinaryUnit.Tablespoon),
            UnitAlias("colher de sopa", CulinaryUnit.Tablespoon),
            UnitAlias("colheres (sopa)", CulinaryUnit.Tablespoon),
            UnitAlias("colher (sopa)", CulinaryUnit.Tablespoon),
            UnitAlias("colheres sopa", CulinaryUnit.Tablespoon),
            UnitAlias("colher sopa", CulinaryUnit.Tablespoon),
            UnitAlias("tablespoons", CulinaryUnit.Tablespoon),
            UnitAlias("tablespoon", CulinaryUnit.Tablespoon),
            UnitAlias("tbsp", CulinaryUnit.Tablespoon),
            UnitAlias("colheres de cha", CulinaryUnit.Teaspoon),
            UnitAlias("colher de cha", CulinaryUnit.Teaspoon),
            UnitAlias("colheres de chá", CulinaryUnit.Teaspoon),
            UnitAlias("colher de chá", CulinaryUnit.Teaspoon),
            UnitAlias("colheres (cha)", CulinaryUnit.Teaspoon),
            UnitAlias("colher (cha)", CulinaryUnit.Teaspoon),
            UnitAlias("teaspoons", CulinaryUnit.Teaspoon),
            UnitAlias("teaspoon", CulinaryUnit.Teaspoon),
            UnitAlias("tsp", CulinaryUnit.Teaspoon),
            UnitAlias("xicaras", CulinaryUnit.Cup),
            UnitAlias("xicara", CulinaryUnit.Cup),
            UnitAlias("xícaras", CulinaryUnit.Cup),
            UnitAlias("xícara", CulinaryUnit.Cup),
            UnitAlias("cups", CulinaryUnit.Cup),
            UnitAlias("cup", CulinaryUnit.Cup),
            UnitAlias("copos", CulinaryUnit.Cup),
            UnitAlias("copo", CulinaryUnit.Cup),
            UnitAlias("pacotes", CulinaryUnit.Package),
            UnitAlias("pacote", CulinaryUnit.Package),
            UnitAlias("latas", CulinaryUnit.Package),
            UnitAlias("lata", CulinaryUnit.Package),
            UnitAlias("potes", CulinaryUnit.Package),
            UnitAlias("pote", CulinaryUnit.Package),
            UnitAlias("pitadas", CulinaryUnit.Pinch),
            UnitAlias("pitada", CulinaryUnit.Pinch),
            UnitAlias("kg", CulinaryUnit.Kilogram),
            UnitAlias("g", CulinaryUnit.Gram),
            UnitAlias("ml", CulinaryUnit.Milliliter),
            UnitAlias("l", CulinaryUnit.Liter),
            UnitAlias("ovos", CulinaryUnit.Unit),
            UnitAlias("ovo", CulinaryUnit.Unit),
            UnitAlias("pratos", CulinaryUnit.Unit),
            UnitAlias("prato", CulinaryUnit.Unit),
        )
    }
}
