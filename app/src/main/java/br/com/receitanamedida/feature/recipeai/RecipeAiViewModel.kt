package br.com.receitanamedida.feature.recipeai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.receitanamedida.core.ai.client.NetworkMonitor
import br.com.receitanamedida.core.ai.model.AdaptedIngredientItem
import br.com.receitanamedida.core.ai.model.AdaptedRecipe
import br.com.receitanamedida.core.ai.model.IngredientAlternative
import br.com.receitanamedida.core.ai.model.QuickTargetOption
import br.com.receitanamedida.core.ai.model.RecipeAiFailureReason
import br.com.receitanamedida.core.ai.model.RecipeAiJsonParser
import br.com.receitanamedida.core.ai.model.RecipeAiRequest
import br.com.receitanamedida.core.ai.model.RecipeAiResult
import br.com.receitanamedida.core.ai.model.RecipeInputType
import br.com.receitanamedida.core.ai.model.TargetPreset
import br.com.receitanamedida.core.domain.model.ConversionHistoryEntryType
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.NewConversionHistoryEntry
import br.com.receitanamedida.core.domain.model.RecipeScale
import br.com.receitanamedida.core.domain.model.ThemeMode
import br.com.receitanamedida.core.domain.model.UserPreferences
import br.com.receitanamedida.core.domain.repository.ConversionHistoryRepository
import br.com.receitanamedida.core.domain.repository.PreferencesRepository
import br.com.receitanamedida.core.domain.usecase.AdaptRecipeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Espelha MAX_INPUT_CHARS da Function, que e a autoridade; validar aqui evita consumir uma
// adaptacao do usuario com uma entrada que sera recusada de qualquer forma.
private const val MAX_INPUT_CHARS = 6000

// Acima da duracao de uma resposta rapida, para nao piscar a mensagem em toda adaptacao.
private const val LONG_WAIT_MS = 8_000L

@HiltViewModel
class RecipeAiViewModel @Inject constructor(
    private val adaptRecipe: AdaptRecipeUseCase,
    private val preferencesRepository: PreferencesRepository,
    private val historyRepository: ConversionHistoryRepository,
    private val networkMonitor: NetworkMonitor,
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
                        onboardingCompleted = preferences.onboardingCompleted,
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

    fun updateQuickCustomTargetUnit(unit: String) {
        mutableState.update { it.copy(quickCustomTargetUnit = unit) }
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

    fun completeOnboarding() {
        mutableState.update { it.copy(onboardingCompleted = true) }
        savePreferences()
    }

    fun adaptQuickInput(measureSeparator: String) {
        adaptQuickItem(measureSeparator)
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
                currentRecipeSaved = false,
            )
        }
    }

    fun saveCurrentAdaptedRecipe(title: String) {
        val state = mutableState.value
        if (state.currentRecipeSaved) return
        val recipe = state.adaptedRecipe ?: return
        val finalTitle = title.trim().ifBlank {
            state.recipeInput.historyLabelFor(RecipeInputType.Recipe, recipe)
        }
        viewModelScope.launch {
            saveHistorySnapshot(
                inputText = finalTitle,
                recipe = recipe.copy(title = finalTitle),
                entryType = ConversionHistoryEntryType.SavedRecipe,
            )
            mutableState.update { it.copy(currentRecipeSaved = true) }
        }
    }

    private fun adapt(inputText: String, inputType: RecipeInputType) {
        if (inputText.isBlank()) {
            mutableState.update { it.copy(error = RecipeAiError.EmptyRecipeInput) }
            return
        }
        val maxInputChars = mutableState.value.maxInputChars
        if (inputText.length > maxInputChars) {
            mutableState.update { it.copy(error = RecipeAiError.InputTooLong(maxInputChars)) }
            return
        }
        if (!networkMonitor.isOnline()) {
            mutableState.update { it.copy(error = RecipeAiError.NoConnection) }
            return
        }
        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true, error = null) }
            val longWaitJob = launch {
                delay(LONG_WAIT_MS)
                mutableState.update { it.copy(isWaitingLong = true) }
            }
            try {
                when (
                    val result = adaptRecipe(
                        RecipeAiRequest(
                            inputText = inputText,
                            target = mutableState.value.targetFor(inputType),
                            inputType = inputType,
                            languageTag = mutableState.value.languageTag,
                        ),
                    )
                ) {
                    is RecipeAiResult.Success -> {
                        longWaitJob.cancel()
                        mutableState.update {
                            it.copy(
                                isLoading = false,
                                isWaitingLong = false,
                                adaptedRecipe = result.recipe,
                                baseAdaptedRecipe = result.recipe,
                                scaleFactor = 1.0,
                                currentRecipeSaved = false,
                                remainingToday = result.remaining,
                                error = null,
                            )
                        }
                    }

                    is RecipeAiResult.Failure -> {
                        longWaitJob.cancel()
                        mutableState.update {
                            it.copy(
                                isLoading = false,
                                isWaitingLong = false,
                                error = result.reason.toUiError(),
                                remainingToday = result.reason.remainingAfterFailure(it.remainingToday),
                                maxInputChars = result.reason.maxInputCharsAfterFailure(it.maxInputChars),
                            )
                        }
                    }
                }
            } catch (error: CancellationException) {
                // Cancelamento nao e falha: o estado sera descartado com o escopo.
                throw error
            } catch (error: Throwable) {
                mutableState.update {
                    it.copy(isLoading = false, isWaitingLong = false, error = RecipeAiError.RequestFailed)
                }
            } finally {
                longWaitJob.cancel()
            }
        }
    }

    private fun adaptQuickItem(measureSeparator: String) {
        val state = mutableState.value
        val inputText = state.quickConversionText(measureSeparator)
        if (inputText.isBlank()) {
            mutableState.update { it.copy(error = RecipeAiError.EmptyQuickInput) }
            return
        }
        if (state.quickTargetOption == QuickTargetOption.Other && state.quickCustomTargetUnit.isBlank()) {
            mutableState.update { it.copy(error = RecipeAiError.EmptyTargetUnit) }
            return
        }
        if (!networkMonitor.isOnline()) {
            mutableState.update { it.copy(error = RecipeAiError.NoConnection) }
            return
        }
        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true, error = null) }
            val longWaitJob = launch {
                delay(LONG_WAIT_MS)
                mutableState.update { it.copy(isWaitingLong = true) }
            }
            try {
                when (
                    val result = adaptRecipe(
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
                        longWaitJob.cancel()
                        mutableState.update {
                            it.copy(
                                isLoading = false,
                                isWaitingLong = false,
                                adaptedRecipe = result.recipe,
                                baseAdaptedRecipe = result.recipe,
                                scaleFactor = 1.0,
                                remainingToday = result.remaining,
                                error = null,
                            )
                        }
                        // A cota ja foi consumida no servidor: publicar o sucesso primeiro e
                        // isolar a gravacao do historico evita que uma falha ao salvar (disco
                        // cheio, constraint do Room) transforme uma adaptacao ja cobrada em erro.
                        try {
                            saveHistorySnapshot(
                                inputText = inputText,
                                recipe = result.recipe,
                                entryType = ConversionHistoryEntryType.QuickConversion,
                            )
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: Throwable) {
                            // Perder o historico e aceitavel; a receita ja adaptada permanece na tela.
                        }
                    }

                    is RecipeAiResult.Failure -> {
                        longWaitJob.cancel()
                        mutableState.update {
                            it.copy(
                                isLoading = false,
                                isWaitingLong = false,
                                error = result.reason.toUiError(),
                                remainingToday = result.reason.remainingAfterFailure(it.remainingToday),
                                maxInputChars = result.reason.maxInputCharsAfterFailure(it.maxInputChars),
                            )
                        }
                    }
                }
            } catch (error: CancellationException) {
                // Cancelamento nao e falha: o estado sera descartado com o escopo.
                throw error
            } catch (error: Throwable) {
                mutableState.update {
                    it.copy(isLoading = false, isWaitingLong = false, error = RecipeAiError.RequestFailed)
                }
            } finally {
                longWaitJob.cancel()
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
                    onboardingCompleted = state.onboardingCompleted,
                    kitchenSetupCompleted = state.kitchenSetupCompleted,
                ),
            )
        }
    }

    private suspend fun saveHistorySnapshot(
        inputText: String,
        recipe: AdaptedRecipe,
        entryType: ConversionHistoryEntryType,
    ) {
        historyRepository.save(
            NewConversionHistoryEntry(
                createdAtEpochMillis = System.currentTimeMillis(),
                inputText = inputText,
                resultText = if (entryType == ConversionHistoryEntryType.SavedRecipe) {
                    RecipeAiJsonParser.recipeJson(recipe)
                } else {
                    recipe.toHistorySnapshot()
                },
                schemaVersion = recipe.schemaVersion,
                hasApproximation = recipe.groups.any { group -> group.items.any { it.approximate } },
                entryType = entryType,
            ),
        )
    }
}

data class RecipeAiUiState(
    val quickInput: String = "1 e 1/2 xicara",
    val quickIngredientName: String = "farinha de trigo",
    val quickTargetOption: QuickTargetOption = QuickTargetOption.Gram,
    val quickCustomTargetUnit: String = "",
    val recipeInput: String = "",
    val targetPreset: TargetPreset = TargetPreset.BrMetric,
    val languageTag: String = "pt-BR",
    val preferredMassUnit: CulinaryUnit = CulinaryUnit.Gram,
    val preferredVolumeUnit: CulinaryUnit = CulinaryUnit.Milliliter,
    val preferredTemperatureUnit: CulinaryUnit = CulinaryUnit.Celsius,
    val useKitchenScale: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.Light,
    val onboardingCompleted: Boolean = false,
    val kitchenSetupCompleted: Boolean = false,
    val preferencesLoaded: Boolean = false,
    val isLoading: Boolean = false,
    val adaptedRecipe: AdaptedRecipe? = null,
    val baseAdaptedRecipe: AdaptedRecipe? = null,
    val scaleFactor: Double = 1.0,
    val currentRecipeSaved: Boolean = false,
    val error: RecipeAiError? = null,
    val maxInputChars: Int = MAX_INPUT_CHARS,
    val remainingToday: Int? = null,
    val isWaitingLong: Boolean = false,
) {
    fun quickConversionText(separator: String = "de"): String {
        val measure = quickInput.trim()
        val ingredient = quickIngredientName.trim()
        return when {
            measure.isBlank() -> ingredient
            ingredient.isBlank() -> measure
            else -> "$measure $separator $ingredient"
        }
    }

    fun targetFor(
        inputType: RecipeInputType,
    ): br.com.receitanamedida.core.ai.model.RecipeAdaptationTarget {
        val specificUnit = quickTargetSpecificUnit
        val baseTarget = if (inputType == RecipeInputType.SingleItem && specificUnit != null) {
            targetPreset.target.copy(
                profile = "specific_unit",
                dryIngredients = specificUnit,
                liquids = specificUnit,
                specificUnit = specificUnit,
            )
        } else {
            targetPreset.target.withKitchenScaleIfNeeded(
                useKitchenScale = useKitchenScale && targetPreset.supportsKitchenScale,
            )
        }
        return baseTarget
    }

    private val quickTargetSpecificUnit: String?
        get() = when (quickTargetOption) {
            QuickTargetOption.Other -> quickCustomTargetUnit.trim().takeIf { it.isNotBlank() }
            else -> quickTargetOption.specificUnit
        }
}

sealed interface RecipeAiError {
    data object EmptyRecipeInput : RecipeAiError
    data object EmptyQuickInput : RecipeAiError
    data object EmptyTargetUnit : RecipeAiError
    data object RequestFailed : RecipeAiError
    data class DailyLimitReached(val limit: Int) : RecipeAiError
    data class AppQuotaReached(val limit: Int) : RecipeAiError
    data class InputTooLong(val limit: Int) : RecipeAiError
    data object NoConnection : RecipeAiError
    data object AccessVerificationFailed : RecipeAiError
}

private fun RecipeAiFailureReason.toUiError(): RecipeAiError = when (this) {
    is RecipeAiFailureReason.DailyLimitReached -> RecipeAiError.DailyLimitReached(limit)
    is RecipeAiFailureReason.AppQuotaReached -> RecipeAiError.AppQuotaReached(limit)
    is RecipeAiFailureReason.InputTooLong -> RecipeAiError.InputTooLong(limit)
    RecipeAiFailureReason.AccessVerificationFailed -> RecipeAiError.AccessVerificationFailed
    RecipeAiFailureReason.Unknown -> RecipeAiError.RequestFailed
}

// Quando a Function recusa por limite diario, ela sabe que o saldo e zero; sem isto o cliente
// manteria o ultimo valor conhecido e a tela continuaria anunciando adaptacoes que nao existem.
private fun RecipeAiFailureReason.remainingAfterFailure(current: Int?): Int? =
    if (this is RecipeAiFailureReason.DailyLimitReached) 0 else current

private fun RecipeAiFailureReason.maxInputCharsAfterFailure(current: Int): Int =
    if (this is RecipeAiFailureReason.InputTooLong) limit else current

private fun String.historyLabelFor(
    inputType: RecipeInputType,
    recipe: AdaptedRecipe,
): String =
    if (inputType == RecipeInputType.Recipe) {
        recipe.title?.takeIf { it.isNotBlank() }
            ?: lineSequence().firstOrNull { it.isNotBlank() }?.trim()
            ?: this
    } else {
        this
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

private fun AdaptedRecipe.toHistorySnapshot(): String =
    buildString {
        title?.let {
            appendLine(it)
            appendLine()
        }
        groups.forEach { group ->
            if (isNotEmpty()) appendLine()
            appendLine(group.name)
            group.items.forEach { item ->
                appendLine("- ${item.historyLine()}")
            }
        }
        preparation?.adaptedText?.takeIf { it.isNotBlank() }?.let {
            appendLine()
            appendLine(it)
        }
    }.trim()

private fun AdaptedIngredientItem.historyLine(): String =
    buildString {
        if (approximate) append("~")
        if (convertedQuantity != null && convertedUnit != null) {
            append(convertedQuantity.formatAmount())
            append(' ')
            append(convertedUnit)
            append(' ')
        }
        append(name)
    }

private fun Double.formatAmount(): String =
    if (this % 1.0 == 0.0) toInt().toString() else toString().replace('.', ',')
