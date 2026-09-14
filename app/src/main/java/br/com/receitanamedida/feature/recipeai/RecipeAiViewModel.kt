package br.com.receitanamedida.feature.recipeai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.receitanamedida.core.ai.client.RecipeAiClient
import br.com.receitanamedida.core.ai.model.AdaptedIngredientItem
import br.com.receitanamedida.core.ai.model.AdaptedRecipe
import br.com.receitanamedida.core.ai.model.IngredientAlternative
import br.com.receitanamedida.core.ai.model.QuickTargetOption
import br.com.receitanamedida.core.ai.model.RecipeAiRequest
import br.com.receitanamedida.core.ai.model.RecipeAiResult
import br.com.receitanamedida.core.ai.model.RecipeInputType
import br.com.receitanamedida.core.ai.model.TargetPreset
import br.com.receitanamedida.core.domain.model.NewConversionHistoryEntry
import br.com.receitanamedida.core.domain.model.RecipeScale
import br.com.receitanamedida.core.domain.model.ThemeMode
import br.com.receitanamedida.core.domain.model.UserPreferences
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.repository.ConversionHistoryRepository
import br.com.receitanamedida.core.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RecipeAiViewModel @Inject constructor(
    private val recipeAiClient: RecipeAiClient,
    private val preferencesRepository: PreferencesRepository,
    private val historyRepository: ConversionHistoryRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow(RecipeAiUiState())
    val state: StateFlow<RecipeAiUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { preferences ->
                mutableState.update {
                    it.copy(
                        targetPreset = TargetPreset.fromStoredValue(preferences.measurementPreference),
                        languageTag = preferences.languageTag,
                        preferredMassUnit = preferences.preferredMassUnit,
                        preferredVolumeUnit = preferences.preferredVolumeUnit,
                        preferredTemperatureUnit = preferences.preferredTemperatureUnit,
                        useKitchenScale = preferences.useKitchenScale,
                        themeMode = preferences.themeMode,
                        kitchenSetupCompleted = preferences.kitchenSetupCompleted,
                        preferencesLoaded = true,
                    )
                }
            }
        }
    }

    fun updateQuickInput(text: String) {
        mutableState.update { it.copy(quickInput = text) }
    }

    fun updateQuickIngredientName(text: String) {
        mutableState.update { it.copy(quickIngredientName = text) }
    }

    fun updateQuickTarget(target: QuickTargetOption) {
        mutableState.update { it.copy(quickTargetOption = target) }
    }

    fun updateRecipeInput(text: String) {
        mutableState.update { it.copy(recipeInput = text) }
    }

    fun updateTarget(target: TargetPreset) {
        mutableState.update {
            it.copy(
                targetPreset = target,
                useKitchenScale = it.useKitchenScale && target.supportsKitchenScale,
            )
        }
        savePreferences()
    }

    fun updateThemeMode(themeMode: ThemeMode) {
        mutableState.update { it.copy(themeMode = themeMode) }
        savePreferences()
    }

    fun updateLanguageTag(languageTag: String) {
        mutableState.update { it.copy(languageTag = languageTag) }
        savePreferences()
    }

    fun updateUseKitchenScale(useKitchenScale: Boolean) {
        mutableState.update { it.copy(useKitchenScale = useKitchenScale) }
        savePreferences()
    }

    fun updatePreferredUnits(massUnit: CulinaryUnit, volumeUnit: CulinaryUnit) {
        mutableState.update {
            it.copy(
                preferredMassUnit = massUnit,
                preferredVolumeUnit = volumeUnit,
            )
        }
        savePreferences()
    }

    fun updatePreferredTemperature(unit: CulinaryUnit) {
        mutableState.update { it.copy(preferredTemperatureUnit = unit) }
        savePreferences()
    }

    fun completeKitchenSetup() {
        mutableState.update { it.copy(kitchenSetupCompleted = true) }
        savePreferences()
    }

    fun adaptQuickInput() {
        adaptQuickItem()
    }

    fun adaptRecipeInput() {
        adapt(inputText = mutableState.value.recipeInput, inputType = RecipeInputType.Recipe)
    }

    fun updateScaleFactor(scaleFactor: Double) {
        val scale = RecipeScale.multiplier(scaleFactor)
        mutableState.update { state ->
            val baseRecipe = state.baseAdaptedRecipe ?: state.adaptedRecipe
            state.copy(
                scaleFactor = scale.factor,
                adaptedRecipe = baseRecipe?.scaledBy(scale.factor),
            )
        }
    }

    private fun adapt(inputText: String, inputType: RecipeInputType) {
        if (inputText.isBlank()) {
            mutableState.update { it.copy(errorMessage = "Informe uma receita ou item para converter.") }
            return
        }
        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val result = recipeAiClient.adaptRecipe(
                    RecipeAiRequest(
                        inputText = inputText,
                        target = mutableState.value.targetFor(inputType),
                        inputType = inputType,
                        languageTag = mutableState.value.languageTag,
                    ),
                )
            ) {
                is RecipeAiResult.Success -> {
                    saveHistorySnapshot(inputText = inputText, recipe = result.recipe)
                    mutableState.update {
                        it.copy(
                            isLoading = false,
                            adaptedRecipe = result.recipe,
                            baseAdaptedRecipe = result.recipe,
                            scaleFactor = 1.0,
                            errorMessage = null,
                        )
                    }
                }

                is RecipeAiResult.Failure -> mutableState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.message,
                    )
                }
            }
        }
    }

    private fun adaptQuickItem() {
        val state = mutableState.value
        val inputText = state.quickConversionText
        if (inputText.isBlank()) {
            mutableState.update { it.copy(errorMessage = "Informe o ingrediente ou a medida para converter.") }
            return
        }
        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val result = recipeAiClient.adaptRecipe(
                    RecipeAiRequest(
                        inputText = inputText,
                        target = state.targetFor(RecipeInputType.SingleItem),
                        inputType = RecipeInputType.SingleItem,
                        languageTag = state.languageTag,
                        itemNameText = state.quickIngredientName.trim().takeIf { it.isNotBlank() },
                        quantityText = state.quickInput.trim().takeIf { it.isNotBlank() },
                    ),
                )
            ) {
                is RecipeAiResult.Success -> {
                    saveHistorySnapshot(inputText = inputText, recipe = result.recipe)
                    mutableState.update {
                        it.copy(
                            isLoading = false,
                            adaptedRecipe = result.recipe,
                            baseAdaptedRecipe = result.recipe,
                            scaleFactor = 1.0,
                            errorMessage = null,
                        )
                    }
                }

                is RecipeAiResult.Failure -> mutableState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.message,
                    )
                }
            }
        }
    }

    private fun savePreferences() {
        val state = mutableState.value
        viewModelScope.launch {
            preferencesRepository.save(
                UserPreferences(
                    measurementPreference = state.targetPreset.name,
                    languageTag = state.languageTag,
                    preferredMassUnit = state.preferredMassUnit,
                    preferredVolumeUnit = state.preferredVolumeUnit,
                    preferredTemperatureUnit = state.preferredTemperatureUnit,
                    useKitchenScale = state.useKitchenScale,
                    themeMode = state.themeMode,
                    kitchenSetupCompleted = state.kitchenSetupCompleted,
                ),
            )
        }
    }

    private fun saveHistorySnapshot(inputText: String, recipe: AdaptedRecipe) {
        viewModelScope.launch {
            historyRepository.save(
                NewConversionHistoryEntry(
                    createdAtEpochMillis = System.currentTimeMillis(),
                    inputText = inputText,
                    resultText = recipe.toHistorySnapshot(),
                    schemaVersion = recipe.schemaVersion,
                    hasApproximation = recipe.groups.any { group -> group.items.any { it.approximate } },
                ),
            )
        }
    }
}

data class RecipeAiUiState(
    val quickInput: String = "1 e 1/2 xicara",
    val quickIngredientName: String = "farinha de trigo",
    val quickTargetOption: QuickTargetOption = QuickTargetOption.MyPreferences,
    val recipeInput: String = SampleRecipeInput,
    val targetPreset: TargetPreset = TargetPreset.BrMetric,
    val languageTag: String = "pt-BR",
    val preferredMassUnit: CulinaryUnit = CulinaryUnit.Gram,
    val preferredVolumeUnit: CulinaryUnit = CulinaryUnit.Milliliter,
    val preferredTemperatureUnit: CulinaryUnit = CulinaryUnit.Celsius,
    val useKitchenScale: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.Light,
    val kitchenSetupCompleted: Boolean = false,
    val preferencesLoaded: Boolean = false,
    val isLoading: Boolean = false,
    val adaptedRecipe: AdaptedRecipe? = null,
    val baseAdaptedRecipe: AdaptedRecipe? = null,
    val scaleFactor: Double = 1.0,
    val errorMessage: String? = null,
) {
    val quickConversionText: String
        get() {
            val measure = quickInput.trim()
            val ingredient = quickIngredientName.trim()
            return when {
                measure.isBlank() -> ingredient
                ingredient.isBlank() -> measure
                else -> "$measure de $ingredient"
            }
        }

    fun targetFor(inputType: RecipeInputType) =
        if (inputType == RecipeInputType.SingleItem && quickTargetOption.specificUnit != null) {
            targetPreset.target.copy(
                profile = "specific_unit",
                dryIngredients = quickTargetOption.specificUnit,
                liquids = quickTargetOption.specificUnit,
                specificUnit = quickTargetOption.specificUnit,
            )
        } else {
            targetPreset.target.withKitchenScaleIfNeeded(
                useKitchenScale = useKitchenScale && targetPreset.supportsKitchenScale,
            )
        }
}

private fun br.com.receitanamedida.core.ai.model.RecipeAdaptationTarget.withKitchenScaleIfNeeded(
    useKitchenScale: Boolean,
) =
    if (!useKitchenScale || dryIngredients == "preserve" || liquids == "preserve") {
        this
    } else {
        copy(
            profile = "${profile}_with_scale",
            dryIngredients = "grams",
            liquids = "milliliters",
        )
    }

private fun AdaptedRecipe.scaledBy(scaleFactor: Double): AdaptedRecipe =
    copy(
        groups = groups.map { group ->
            group.copy(items = group.items.map { it.scaledBy(scaleFactor) })
        },
    )

private fun AdaptedIngredientItem.scaledBy(scaleFactor: Double): AdaptedIngredientItem =
    copy(
        normalizedQuantity = normalizedQuantity?.times(scaleFactor),
        convertedQuantity = convertedQuantity?.times(scaleFactor),
        alternatives = alternatives.map { it.scaledBy(scaleFactor) },
    )

private fun IngredientAlternative.scaledBy(scaleFactor: Double): IngredientAlternative =
    copy(convertedQuantity = convertedQuantity?.times(scaleFactor))

const val SampleRecipeInput = """
Bolo de chocolate simples

3 ovos
1 xicara e meia de acucar
1/2 xicara de oleo
1 xicara de leite
2 xicaras de farinha de trigo
1 colher de sopa de fermento
"""

private fun AdaptedRecipe.toHistorySnapshot(): String =
    buildString {
        title?.let {
            appendLine(it)
            appendLine()
        }
        appendLine("Destino: $target")
        groups.forEach { group ->
            appendLine()
            appendLine(group.name)
            group.items.forEach { item ->
                appendLine("- ${item.historyLine()}")
            }
        }
        preparation?.adaptedText?.takeIf { it.isNotBlank() }?.let {
            appendLine()
            appendLine("Modo de preparo")
            appendLine(it)
        }
    }.trim()

private fun AdaptedIngredientItem.historyLine(): String =
    buildString {
        if (approximate) append("aprox. ")
        if (convertedQuantity != null && convertedUnit != null) {
            append(convertedQuantity.formatAmount())
            append(' ')
            append(convertedUnit)
            append(" de ")
        }
        append(name)
        reviewReason?.let {
            append(" - revisar: ")
            append(it)
        }
    }

private fun Double.formatAmount(): String =
    if (this % 1.0 == 0.0) toInt().toString() else toString().replace('.', ',')
