package br.com.receitanamedida.core.domain.usecase

import br.com.receitanamedida.core.domain.conversion.ConversionEngine
import br.com.receitanamedida.core.domain.conversion.CulinaryAmountFormatter
import br.com.receitanamedida.core.domain.model.ConversionResult
import br.com.receitanamedida.core.domain.model.ConversionStatus
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.IngredientLineCorrection
import br.com.receitanamedida.core.domain.model.IngredientLineReview
import br.com.receitanamedida.core.domain.model.IngredientLineInput
import br.com.receitanamedida.core.domain.model.MeasureProfile
import br.com.receitanamedida.core.domain.model.RecipeScale
import br.com.receitanamedida.core.domain.parser.IngredientListParser
import br.com.receitanamedida.core.domain.parser.ParsedIngredientLine
import br.com.receitanamedida.core.domain.parser.ParsedLineStatus
import br.com.receitanamedida.core.domain.parser.QuantityRelation
import kotlin.math.abs

class ConvertIngredientListUseCase(
    private val parser: IngredientListParser,
    private val conversionEngine: ConversionEngine,
    private val measureProfile: MeasureProfile,
) {
    fun convertToMixedGramsAndMilliliters(
        text: String,
        factor: Double = 1.0,
        corrections: Map<Int, IngredientLineCorrection> = emptyMap(),
    ): ConvertedIngredientList {
        require(factor > 0.0) { "Factor must be positive." }
        val items = parser.parse(text).mapIndexed { index, line ->
            convertLine(
                line = corrections[index]?.let(line::withCorrection) ?: line,
                factor = factor,
            )
        }
        return ConvertedIngredientList(items = items)
    }

    fun convertToMixedGramsAndMilliliters(
        text: String,
        scale: RecipeScale,
        corrections: Map<Int, IngredientLineCorrection> = emptyMap(),
    ): ConvertedIngredientList = convertToMixedGramsAndMilliliters(
        text = text,
        factor = scale.factor,
        corrections = corrections,
    )

    private fun convertLine(
        line: ParsedIngredientLine,
        factor: Double,
    ): ConvertedIngredientLine {
        if (line.status != ParsedLineStatus.Parsed) {
            if (line.originalText.isQualitativeItem()) {
                return line.preserved("qualitative_item")
            }
            return line.preserved("unrecognized_line")
        }

        if (line.relation == QuantityRelation.Sum) {
            return convertSum(line, factor)
        }

        if (line.relation == QuantityRelation.Alternative || line.relation == QuantityRelation.Range) {
            return convertQuantityRelation(line, factor)
        }

        val quantity = line.quantity ?: return line.preserved("missing_quantity")
        val unit = line.unit ?: return line.preserved("missing_unit")
        if (line.explicitGramEquivalent != null) {
            val amount = line.explicitGramEquivalent * factor
            return line.converted(
                displayText = "${formatAmountWithUnit(amount, CulinaryUnit.Gram)}${line.ingredientSuffix()}",
                conversionResult = ConversionResult(
                    status = ConversionStatus.Converted,
                    amount = amount,
                    unit = CulinaryUnit.Gram,
                    originalText = line.originalText,
                    reason = "explicit_gram_equivalent",
                ),
            )
        }

        if (unit == CulinaryUnit.Unit || unit == CulinaryUnit.Package || unit == CulinaryUnit.Pinch) {
            return line.preserved(
                displayText = line.formatPracticalQuantity(quantity * factor),
                reason = "practical_unit",
            )
        }

        if (unit.isVolumeLike() && line.shouldStayVolumeInMixedMode()) {
            val milliliters = measureProfile.volumeFor(quantity, unit)
                ?: return line.preserved("capacity_required")
            val amount = milliliters * factor
            return line.converted(
                displayText = "${formatAmountWithUnit(amount, CulinaryUnit.Milliliter)}${line.ingredientSuffix()}",
                conversionResult = ConversionResult(
                    status = ConversionStatus.Converted,
                    amount = amount,
                    unit = CulinaryUnit.Milliliter,
                    originalText = line.originalText,
                    reason = "volume_in_mixed_mode",
                ),
            )
        }

        val result = conversionEngine.convertToMixedGramsAndMilliliters(
            IngredientLineInput(
                quantity = quantity,
                unit = unit,
                ingredientId = line.ingredientId,
                originalText = line.originalText,
                fill = line.fill,
                explicitGramEquivalent = line.explicitGramEquivalent,
            ),
        )
        val scaled = conversionEngine.scale(result, factor)

        if (scaled.status == ConversionStatus.Converted || scaled.status == ConversionStatus.Approximate) {
            val prefix = if (scaled.status == ConversionStatus.Approximate) "aprox. " else ""
            val unit = scaled.unit ?: return line.preserved("missing_result_unit")
            return line.converted(
                displayText = "$prefix${formatAmountWithUnit(scaled.amount ?: 0.0, unit)}${line.ingredientSuffix()}",
                conversionResult = scaled,
            )
        }

        return line.preserved(scaled.reason)
    }

    private fun convertSum(
        line: ParsedIngredientLine,
        factor: Double,
    ): ConvertedIngredientLine {
        if (!line.shouldStayVolumeInMixedMode()) {
            return line.preserved("sum_requires_supported_mixed_mode_target")
        }

        val milliliters = line.parts.sumOf { part ->
            measureProfile.volumeFor(part.quantity, part.unit) ?: return line.preserved("capacity_required")
        } * factor

        return line.converted(
            displayText = "${formatAmountWithUnit(milliliters, CulinaryUnit.Milliliter)}${line.ingredientSuffix()}",
            conversionResult = ConversionResult(
                status = ConversionStatus.Converted,
                amount = milliliters,
                unit = CulinaryUnit.Milliliter,
                originalText = line.originalText,
                reason = "summed_volume_in_mixed_mode",
            ),
        )
    }

    private fun convertQuantityRelation(
        line: ParsedIngredientLine,
        factor: Double,
    ): ConvertedIngredientLine {
        val lower = line.quantity ?: return line.preserved("missing_quantity")
        val upper = line.quantityUpper ?: return line.preserved("missing_quantity")
        val unitText = line.unitText.orEmpty()
        val separator = if (line.relation == QuantityRelation.Alternative) " ou " else " a "
        return line.preserved(
            displayText = "${formatCount(lower * factor)}$separator${formatCount(upper * factor)} $unitText${line.ingredientSuffix()}",
            reason = line.relation.name.lowercase(),
        )
    }

    private fun ParsedIngredientLine.converted(
        displayText: String,
        conversionResult: ConversionResult,
    ): ConvertedIngredientLine = ConvertedIngredientLine(
        originalText = originalText,
        displayText = displayText,
        status = conversionResult.status,
        reason = conversionResult.reason,
        review = null,
        conversionResult = conversionResult,
    )

    private fun ParsedIngredientLine.preserved(
        reason: String,
    ): ConvertedIngredientLine = preserved(originalText, reason)

    private fun ParsedIngredientLine.preserved(
        displayText: String,
        reason: String,
    ): ConvertedIngredientLine {
        val review = reviewFor(reason)
        return ConvertedIngredientLine(
        originalText = originalText,
        displayText = displayText,
        status = if (review == null) ConversionStatus.Preserved else ConversionStatus.NeedsReview,
        reason = reason,
        review = review,
        conversionResult = null,
        )
    }

    private fun reviewFor(reason: String): IngredientLineReview? = when (reason) {
        "ingredient_required_for_mass_conversion" -> IngredientLineReview(
            message = "Escolha o ingrediente para converter volume em massa.",
            canEditQuantity = false,
            canEditUnit = false,
            canEditIngredient = true,
            canEditMeasureCapacity = false,
        )
        "fill_specific_reference_required" -> IngredientLineReview(
            message = "Esta medida precisa de uma referencia compativel com o enchimento informado.",
            canEditQuantity = false,
            canEditUnit = false,
            canEditIngredient = true,
            canEditMeasureCapacity = false,
        )
        "capacity_required" -> IngredientLineReview(
            message = "Informe a capacidade da medida para converter este item.",
            canEditQuantity = false,
            canEditUnit = true,
            canEditIngredient = false,
            canEditMeasureCapacity = true,
        )
        "missing_quantity", "missing_unit", "unrecognized_line" -> IngredientLineReview(
            message = "Revise quantidade, unidade ou ingrediente desta linha.",
            canEditQuantity = true,
            canEditUnit = true,
            canEditIngredient = true,
            canEditMeasureCapacity = false,
        )
        else -> null
    }

    private fun String.isQualitativeItem(): Boolean {
        val normalized = lowercase()
        return " a gosto" in normalized ||
            normalized.endsWith("a gosto") ||
            "quanto baste" in normalized ||
            normalized.startsWith("um fio") ||
            normalized.startsWith("1 fio")
    }

    private fun ParsedIngredientLine.ingredientSuffix(): String =
        ingredientName?.let { " de $it" }.orEmpty()

    private fun ParsedIngredientLine.formatPracticalQuantity(amount: Double): String {
        val unitText = practicalUnitText(amount)
        if (unit == CulinaryUnit.Package && packageGramEquivalent != null) {
            return "${formatCount(amount)} $unitText de ${formatAmountWithUnit(packageGramEquivalent, CulinaryUnit.Gram)}${ingredientSuffix()}"
        }
        return "${formatCount(amount)} $unitText${ingredientSuffix()}"
    }

    private fun ParsedIngredientLine.practicalUnitText(amount: Double): String {
        val plural = amount > 1.0
        return when (unit) {
            CulinaryUnit.Unit -> if (plural) "ovos" else "ovo"
            CulinaryUnit.Package -> if (plural) "pacotes" else "pacote"
            CulinaryUnit.Pinch -> if (plural) "pitadas" else "pitada"
            else -> unitText.orEmpty()
        }
    }

    private fun ParsedIngredientLine.shouldStayVolumeInMixedMode(): Boolean {
        val normalizedName = ingredientName
            ?.lowercase()
            ?.replace("á", "a")
            ?.replace("é", "e")
            ?.replace("í", "i")
            ?.replace("ó", "o")
            ?.replace("ú", "u")
            ?: return unit?.isMetricVolume() == true
        return normalizedName.startsWith("leite") ||
            normalizedName.startsWith("agua") ||
            normalizedName.startsWith("oleo") ||
            normalizedName.startsWith("óleo") ||
            unit?.isMetricVolume() == true
    }

    private fun CulinaryUnit.isVolumeLike(): Boolean =
        this == CulinaryUnit.Milliliter ||
            this == CulinaryUnit.Liter ||
            this == CulinaryUnit.Cup ||
            this == CulinaryUnit.Tablespoon ||
            this == CulinaryUnit.Teaspoon

    private fun CulinaryUnit.isMetricVolume(): Boolean =
        this == CulinaryUnit.Milliliter || this == CulinaryUnit.Liter

    private fun displayUnit(unit: CulinaryUnit): String = when (unit) {
        CulinaryUnit.Gram -> "g"
        CulinaryUnit.Kilogram -> "kg"
        CulinaryUnit.Milliliter -> "ml"
        CulinaryUnit.Liter -> "l"
        CulinaryUnit.Cup -> "xicara"
        CulinaryUnit.Tablespoon -> "colher de sopa"
        CulinaryUnit.Teaspoon -> "colher de cha"
        CulinaryUnit.Unit -> "unidade"
        CulinaryUnit.Package -> "pacote"
        CulinaryUnit.Pinch -> "pitada"
        CulinaryUnit.Celsius -> "C"
        CulinaryUnit.Fahrenheit -> "F"
    }

    private fun formatAmountWithUnit(
        amount: Double,
        unit: CulinaryUnit,
    ): String {
        val convenient = convenientUnit(amount, unit)
        return "${CulinaryAmountFormatter.roundedAmount(convenient.amount, convenient.unit)} ${displayUnit(convenient.unit)}"
    }

    private fun convenientUnit(
        amount: Double,
        unit: CulinaryUnit,
    ): ConvenientAmount = when {
        unit == CulinaryUnit.Gram && abs(amount) >= 1_000.0 -> ConvenientAmount(amount / 1_000.0, CulinaryUnit.Kilogram)
        unit == CulinaryUnit.Milliliter && abs(amount) >= 1_000.0 -> ConvenientAmount(amount / 1_000.0, CulinaryUnit.Liter)
        else -> ConvenientAmount(amount, unit)
    }

    private fun formatCount(amount: Double): String {
        val whole = amount.toInt()
        val fraction = amount - whole
        return when {
            abs(fraction) < 0.0001 -> whole.toString()
            abs(fraction - 0.5) < 0.0001 && whole == 0 -> "1/2"
            abs(fraction - 0.5) < 0.0001 -> "$whole 1/2"
            else -> CulinaryAmountFormatter.roundedAmount(amount, CulinaryUnit.Unit)
        }
    }

    private data class ConvenientAmount(
        val amount: Double,
        val unit: CulinaryUnit,
    )
}

data class ConvertedIngredientList(
    val items: List<ConvertedIngredientLine>,
) {
    val displayText: String = items.joinToString(separator = "\n") { it.displayText }
}

data class ConvertedIngredientLine(
    val originalText: String,
    val displayText: String,
    val status: ConversionStatus,
    val reason: String,
    val review: IngredientLineReview?,
    val conversionResult: ConversionResult?,
)
