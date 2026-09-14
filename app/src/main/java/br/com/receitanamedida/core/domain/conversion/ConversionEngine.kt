package br.com.receitanamedida.core.domain.conversion

import br.com.receitanamedida.core.domain.catalog.IngredientCatalog
import br.com.receitanamedida.core.domain.model.ConversionResult
import br.com.receitanamedida.core.domain.model.ConversionStatus
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.FillKind
import br.com.receitanamedida.core.domain.model.IngredientLineInput
import br.com.receitanamedida.core.domain.model.MeasureProfile

class ConversionEngine(
    private val catalog: IngredientCatalog,
) {
    fun convert(
        input: IngredientLineInput,
        targetUnit: CulinaryUnit,
        measureProfile: MeasureProfile = catalog.defaultMeasureProfile,
    ): ConversionResult {
        if (!input.quantity.isFinite()) {
            return invalid(input, "invalid_quantity")
        }
        if (!input.isTemperatureConversion(targetUnit) && input.quantity <= 0.0) {
            return invalid(input, "invalid_quantity")
        }
        if (input.unit == targetUnit) {
            return ConversionResult(
                status = ConversionStatus.Converted,
                amount = input.quantity,
                unit = targetUnit,
                originalText = input.originalText,
                reason = "same_unit",
            )
        }

        convertMass(input, targetUnit)?.let { return it }
        convertVolume(input, targetUnit, measureProfile)?.let { return it }
        convertTemperature(input, targetUnit)?.let { return it }

        if (targetUnit == CulinaryUnit.Gram) {
            return convertCulinaryMeasure(input)
        }

        return invalid(input, "incompatible_units")
    }

    fun convertToMixedGramsAndMilliliters(input: IngredientLineInput): ConversionResult {
        if (!input.quantity.isFinite() || input.quantity <= 0.0) {
            return invalid(input, "invalid_quantity")
        }

        input.explicitGramEquivalent?.let { grams ->
            return ConversionResult(
                status = ConversionStatus.Converted,
                amount = grams,
                unit = CulinaryUnit.Gram,
                originalText = input.originalText,
                reason = "explicit_gram_equivalent",
            )
        }

        return when (input.unit) {
            CulinaryUnit.Gram,
            CulinaryUnit.Kilogram,
            CulinaryUnit.Milliliter,
            CulinaryUnit.Liter
            -> convertDirectMetric(input)

            CulinaryUnit.Cup,
            CulinaryUnit.Tablespoon,
            CulinaryUnit.Teaspoon
            -> convertCulinaryMeasure(input)

            CulinaryUnit.Celsius,
            CulinaryUnit.Fahrenheit
            -> invalid(input, "incompatible_unit_for_mixed_mode")

            CulinaryUnit.Unit,
            CulinaryUnit.Package,
            CulinaryUnit.Pinch
            -> preserve(input, "practical_unit")
        }
    }

    fun scale(result: ConversionResult, factor: Double): ConversionResult {
        require(factor > 0) { "Scale factor must be positive." }
        return if (result.amount == null) {
            result
        } else {
            result.copy(amount = result.amount * factor)
        }
    }

    private fun convertDirectMetric(input: IngredientLineInput): ConversionResult {
        val (amount, unit) = when (input.unit) {
            CulinaryUnit.Gram -> input.quantity to CulinaryUnit.Gram
            CulinaryUnit.Kilogram -> input.quantity * 1_000.0 to CulinaryUnit.Gram
            CulinaryUnit.Milliliter -> input.quantity to CulinaryUnit.Milliliter
            CulinaryUnit.Liter -> input.quantity * 1_000.0 to CulinaryUnit.Milliliter
            else -> error("Unsupported direct metric unit ${input.unit}")
        }
        return ConversionResult(
            status = ConversionStatus.Converted,
            amount = amount,
            unit = unit,
            originalText = input.originalText,
            reason = "same_dimension",
        )
    }

    private fun convertMass(
        input: IngredientLineInput,
        targetUnit: CulinaryUnit,
    ): ConversionResult? {
        val grams = when (input.unit) {
            CulinaryUnit.Gram -> input.quantity
            CulinaryUnit.Kilogram -> input.quantity * 1_000.0
            else -> return null
        }
        val convertedAmount = when (targetUnit) {
            CulinaryUnit.Gram -> grams
            CulinaryUnit.Kilogram -> grams / 1_000.0
            else -> return null
        }
        return ConversionResult(
            status = ConversionStatus.Converted,
            amount = convertedAmount,
            unit = targetUnit,
            originalText = input.originalText,
            reason = "same_dimension",
        )
    }

    private fun convertVolume(
        input: IngredientLineInput,
        targetUnit: CulinaryUnit,
        measureProfile: MeasureProfile,
    ): ConversionResult? {
        val milliliters = measureProfile.volumeFor(input.quantity, input.unit) ?: return null
        val convertedAmount = when (targetUnit) {
            CulinaryUnit.Milliliter -> milliliters
            CulinaryUnit.Liter -> milliliters / 1_000.0
            CulinaryUnit.Cup -> milliliters / measureProfile.cupMl
            CulinaryUnit.Tablespoon -> milliliters / measureProfile.tablespoonMl
            CulinaryUnit.Teaspoon -> milliliters / measureProfile.teaspoonMl
            else -> return null
        }
        return ConversionResult(
            status = ConversionStatus.Converted,
            amount = convertedAmount,
            unit = targetUnit,
            originalText = input.originalText,
            reason = "same_dimension",
        )
    }

    private fun convertTemperature(
        input: IngredientLineInput,
        targetUnit: CulinaryUnit,
    ): ConversionResult? {
        val convertedAmount = when (input.unit to targetUnit) {
            CulinaryUnit.Celsius to CulinaryUnit.Fahrenheit -> input.quantity * 9.0 / 5.0 + 32.0
            CulinaryUnit.Fahrenheit to CulinaryUnit.Celsius -> (input.quantity - 32.0) * 5.0 / 9.0
            else -> return null
        }
        return ConversionResult(
            status = ConversionStatus.Converted,
            amount = convertedAmount,
            unit = targetUnit,
            originalText = input.originalText,
            reason = "temperature_formula",
        )
    }

    private fun convertCulinaryMeasure(input: IngredientLineInput): ConversionResult {
        val ingredientId = input.ingredientId ?: return preserve(input, "ingredient_required_for_mass_conversion")
        if (catalog.shouldPreserveVolumeToMass(ingredientId)) {
            return preserve(input, "mvp_preserve_volume_to_mass")
        }
        if (input.fill != FillKind.Unspecified) {
            return preserve(input, "fill_specific_reference_required")
        }

        catalog.directEquivalence(ingredientId, input.unit)?.let { equivalence ->
            return ConversionResult(
                status = ConversionStatus.Converted,
                amount = input.quantity / equivalence.amount * equivalence.grams,
                unit = CulinaryUnit.Gram,
                originalText = input.originalText,
                reason = "direct_equivalence",
                sourceRef = equivalence.sourceRef,
            )
        }

        catalog.derivedEquivalence(ingredientId, input.unit)?.let { equivalence ->
            return ConversionResult(
                status = ConversionStatus.Approximate,
                amount = input.quantity / equivalence.amount * equivalence.grams,
                unit = CulinaryUnit.Gram,
                originalText = input.originalText,
                reason = "approved_derived_equivalence",
                sourceRef = equivalence.sourceRef,
            )
        }

        catalog.labelApproximation(ingredientId, input.unit)?.let { approximation ->
            return ConversionResult(
                status = ConversionStatus.Approximate,
                amount = input.quantity / approximation.amount * approximation.grams,
                unit = CulinaryUnit.Gram,
                originalText = input.originalText,
                reason = "approved_label_approximation",
                sourceRef = approximation.sourceRefs.joinToString(","),
            )
        }

        return preserve(input, "no_mvp_equivalence")
    }

    private fun preserve(
        input: IngredientLineInput,
        reason: String,
    ): ConversionResult = ConversionResult(
        status = ConversionStatus.Preserved,
        amount = input.quantity,
        unit = input.unit,
        originalText = input.originalText,
        reason = reason,
    )

    private fun invalid(
        input: IngredientLineInput,
        reason: String,
    ): ConversionResult = ConversionResult(
        status = ConversionStatus.Invalid,
        amount = null,
        unit = null,
        originalText = input.originalText,
        reason = reason,
    )

    private fun IngredientLineInput.isTemperatureConversion(targetUnit: CulinaryUnit): Boolean =
        (unit == CulinaryUnit.Celsius || unit == CulinaryUnit.Fahrenheit) &&
            (targetUnit == CulinaryUnit.Celsius || targetUnit == CulinaryUnit.Fahrenheit)
}
