package br.com.receitanamedida.feature.conversion

import androidx.lifecycle.ViewModel
import br.com.receitanamedida.core.domain.conversion.ConversionEngine
import br.com.receitanamedida.core.domain.conversion.CulinaryAmountFormatter
import br.com.receitanamedida.core.domain.model.ConversionStatus
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.FillKind
import br.com.receitanamedida.core.domain.model.IngredientLineInput
import br.com.receitanamedida.core.domain.repository.IngredientRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class QuickConversionViewModel @Inject constructor(
    private val conversionEngine: ConversionEngine,
    private val ingredientRepository: IngredientRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow(QuickConversionUiState())
    val state: StateFlow<QuickConversionUiState> = mutableState.asStateFlow()

    fun updateQuantity(text: String) {
        mutableState.update { it.copy(quantityText = text) }
        convert()
    }

    fun updateIngredient(text: String) {
        mutableState.update { it.copy(ingredientText = text) }
        convert()
    }

    fun selectFromUnit(unit: CulinaryUnit) {
        mutableState.update { it.copy(fromUnit = unit) }
        convert()
    }

    fun selectToUnit(unit: CulinaryUnit) {
        mutableState.update { it.copy(toUnit = unit) }
        convert()
    }

    fun convert() {
        val current = mutableState.value
        val quantity = current.quantityText.replace(',', '.').toDoubleOrNull()
        if (quantity == null) {
            mutableState.update {
                it.copy(
                    resultText = "",
                    status = ConversionStatus.Invalid,
                    message = "Informe uma quantidade valida.",
                )
            }
            return
        }

        val ingredientId = current.ingredientText
            .takeIf { it.isNotBlank() }
            ?.let { ingredientRepository.findByAlias(it)?.id }
        val result = conversionEngine.convert(
            input = IngredientLineInput(
                quantity = quantity,
                unit = current.fromUnit,
                ingredientId = ingredientId,
                originalText = current.quantityText,
                fill = FillKind.Unspecified,
            ),
            targetUnit = current.toUnit,
        )
        val resultText = if (result.amount != null && result.unit != null) {
            "${if (result.status == ConversionStatus.Approximate) "aprox. " else ""}${result.displayAmount()} ${result.unit.label}"
        } else {
            ""
        }
        mutableState.update {
            it.copy(
                resultText = resultText,
                status = result.status,
                message = when (result.status) {
                    ConversionStatus.Converted,
                    ConversionStatus.Approximate,
                    ConversionStatus.Preserved -> null
                    ConversionStatus.NeedsReview -> "Revise os dados para concluir a conversao."
                    ConversionStatus.Invalid -> "Nao foi possivel converter esta entrada."
                },
            )
        }
    }

    private val CulinaryUnit.label: String
        get() = when (this) {
            CulinaryUnit.Gram -> "g"
            CulinaryUnit.Kilogram -> "kg"
            CulinaryUnit.Milliliter -> "ml"
            CulinaryUnit.Liter -> "l"
            CulinaryUnit.Cup -> "xicara"
            CulinaryUnit.Tablespoon -> "colher de sopa"
            CulinaryUnit.Teaspoon -> "colher de cha"
            CulinaryUnit.Celsius -> "C"
            CulinaryUnit.Fahrenheit -> "F"
            CulinaryUnit.Unit -> "unidade"
            CulinaryUnit.Package -> "pacote"
            CulinaryUnit.Pinch -> "pitada"
        }

    private fun br.com.receitanamedida.core.domain.model.ConversionResult.displayAmount(): String {
        val amount = amount ?: return ""
        val unit = unit ?: return ""
        if (status == ConversionStatus.Approximate && amount < 20.0) {
            return BigDecimal.valueOf(amount)
                .setScale(1, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString()
        }
        return CulinaryAmountFormatter.roundedAmount(amount, unit)
    }
}

data class QuickConversionUiState(
    val quantityText: String = "",
    val ingredientText: String = "",
    val fromUnit: CulinaryUnit = CulinaryUnit.Milliliter,
    val toUnit: CulinaryUnit = CulinaryUnit.Liter,
    val resultText: String = "",
    val status: ConversionStatus? = null,
    val message: String? = null,
)
