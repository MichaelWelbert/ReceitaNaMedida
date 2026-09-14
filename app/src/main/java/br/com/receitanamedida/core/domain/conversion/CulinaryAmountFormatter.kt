package br.com.receitanamedida.core.domain.conversion

import br.com.receitanamedida.core.domain.model.CulinaryUnit
import java.math.BigDecimal
import java.math.RoundingMode

object CulinaryAmountFormatter {
    fun roundedAmount(
        amount: Double,
        unit: CulinaryUnit,
    ): String {
        val decimals = when {
            unit == CulinaryUnit.Celsius || unit == CulinaryUnit.Fahrenheit -> 0
            amount > 0.0 && amount < 0.1 -> 2
            amount < 10.0 -> 1
            else -> 0
        }
        return BigDecimal.valueOf(amount)
            .setScale(decimals, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
    }
}
