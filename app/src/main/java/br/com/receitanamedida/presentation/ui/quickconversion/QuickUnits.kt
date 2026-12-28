package br.com.receitanamedida.presentation.ui.quickconversion

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import br.com.receitanamedida.R
import br.com.receitanamedida.domain.model.QuickTargetOption

@Composable
internal fun QuickTargetOption.displayLabel(customTargetUnit: String): String =
    if (this == QuickTargetOption.Other && customTargetUnit.isNotBlank()) {
        customTargetUnit.trim()
    } else {
        stringResource(optionLabelRes())
    }

@StringRes
internal fun QuickTargetOption.optionLabelRes(): Int = when (this) {
    QuickTargetOption.Gram -> R.string.quick_unit_grams
    QuickTargetOption.Milliliter -> R.string.quick_unit_ml
    QuickTargetOption.Ounce -> R.string.quick_unit_ounces
    QuickTargetOption.FluidOunce -> R.string.quick_unit_fl_oz
    QuickTargetOption.Cup -> R.string.quick_unit_cups
    QuickTargetOption.Tablespoon -> R.string.quick_unit_tablespoons
    QuickTargetOption.Teaspoon -> R.string.quick_unit_teaspoons
    QuickTargetOption.Other -> R.string.quick_unit_other
}
