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
import br.com.receitanamedida.core.ai.model.SubscriptionPlan
import br.com.receitanamedida.core.ai.model.RecipeAiResult
import br.com.receitanamedida.core.ai.model.RecipeInputType
import br.com.receitanamedida.core.domain.model.ConversionHistoryEntryType
import br.com.receitanamedida.core.domain.model.MeasurementProfile
import br.com.receitanamedida.core.domain.model.MeasurementProfileId
import br.com.receitanamedida.core.domain.model.UserMeasurementPreference
import br.com.receitanamedida.core.domain.model.NewConversionHistoryEntry
import br.com.receitanamedida.core.domain.model.RecipeScale
import br.com.receitanamedida.core.domain.model.ThemeMode
import br.com.receitanamedida.core.domain.model.UserPreferences
import br.com.receitanamedida.core.domain.repository.ConversionHistoryRepository
import br.com.receitanamedida.core.domain.repository.MeasurementProfileRepository
import br.com.receitanamedida.core.domain.repository.PreferencesRepository
import br.com.receitanamedida.core.domain.usecase.AdaptRecipeUseCase
import br.com.receitanamedida.core.entitlement.EntitlementRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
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
    private val measurementProfiles: MeasurementProfileRepository,
    private val entitlementRepository: EntitlementRepository? = null,
) : ViewModel() {
    private val mutableState = MutableStateFlow(RecipeAiUiState())
    val state: StateFlow<RecipeAiUiState> = mutableState.asStateFlow()
    private val mutableEvents = MutableSharedFlow<RecipeAiUiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<RecipeAiUiEvent> = mutableEvents.asSharedFlow()

    init {
        val profiles = measurementProfiles.profiles()
        val suggestedProfileId = measurementProfiles.suggestedProfileIdForCurrentDevice()
        viewModelScope.launch {
            preferencesRepository.preferences.collect { preferences ->
                mutableState.update {
                    it.copy(
                        measurementProfiles = profiles,
                        suggestedMeasurementProfileId = suggestedProfileId,
                        measurementProfile = measurementProfiles.profile(
                            preferences.measurementPreference.profileId,
                        ),
                        languageTag = preferences.languageTag,
                        themeMode = preferences.themeMode,
                        onboardingCompleted = preferences.onboardingCompleted,
                        kitchenSetupCompleted = preferences.kitchenSetupCompleted,
                        measurementProfileConfirmed =
                            preferences.measurementPreference.explicitlySelectedByUser,
                        preferencesLoaded = true,
                    )
                }
            }
        }
        viewModelScope.launch {
            runCatching { entitlementRepository?.refresh() }
        }
        viewModelScope.launch {
            entitlementRepository?.state?.collect { entitlement ->
                mutableState.update { it.copy(entitlement = entitlement) }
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

    fun updateMeasurementProfile(profile: MeasurementProfile) {
        mutableState.update {
            it.copy(
                measurementProfile = profile,
                measurementProfileConfirmed = true,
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
            val limit = state.entitlement.savedRecipesLimit
            val savedCount = historyRepository.count(ConversionHistoryEntryType.SavedRecipe)
            if (limit != null && savedCount >= limit) {
                emitError(RecipeAiError.SavedRecipesLimitReached(limit))
                return@launch
            }
            try {
                saveHistorySnapshot(
                    inputText = finalTitle,
                    recipe = recipe.copy(title = finalTitle),
                    entryType = ConversionHistoryEntryType.SavedRecipe,
                )
                mutableState.update { it.copy(currentRecipeSaved = true) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Throwable) {
                emitError(RecipeAiError.RequestFailed)
            }
        }
    }

    fun claimRewardedCredit(rewardEventId: String) {
        viewModelScope.launch {
            try {
                entitlementRepository?.claimRewardedCredit(rewardEventId)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Throwable) {
                emitError(RecipeAiError.RewardedUnavailable)
            }
        }
    }

    fun setDebugPlan(plan: SubscriptionPlan) {
        viewModelScope.launch {
            try {
                entitlementRepository?.setDebugPlan(plan)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Throwable) {
                emitError(RecipeAiError.RequestFailed)
            }
        }
    }

    fun reportRewardedUnavailable() {
        emitError(RecipeAiError.RewardedUnavailable)
    }

    private fun adapt(inputText: String, inputType: RecipeInputType) {
        if (inputText.isBlank()) {
            emitError(RecipeAiError.EmptyRecipeInput)
            return
        }
        val maxInputChars = mutableState.value.maxInputChars
        if (inputText.length > maxInputChars) {
            emitError(RecipeAiError.InputTooLong(maxInputChars))
            return
        }
        if (!networkMonitor.isOnline()) {
            emitError(RecipeAiError.NoConnection)
            return
        }
        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true) }
            val longWaitJob = launch {
                delay(LONG_WAIT_MS)
                mutableState.update { it.copy(isWaitingLong = true) }
            }
            try {
                when (
                    val result = adaptRecipe(
                        RecipeAiRequest(
                            inputText = inputText,
                            inputType = inputType,
                            outputLanguageTag = mutableState.value.languageTag,
                            measurementProfileId = mutableState.value.measurementProfile?.id?.name,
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
                                entitlement = result.usage ?: it.entitlement,
                            )
                        }
                        entitlementRepository?.update(result.usage)
                        mutableEvents.tryEmit(RecipeAiUiEvent.RecipeAdapted)
                    }

                    is RecipeAiResult.Failure -> {
                        longWaitJob.cancel()
                        val uiError = result.reason.toUiError()
                        mutableState.update {
                            it.copy(
                                isLoading = false,
                                isWaitingLong = false,
                                remainingToday = result.reason.remainingAfterFailure(it.remainingToday),
                                maxInputChars = result.reason.maxInputCharsAfterFailure(it.maxInputChars),
                            )
                        }
                        emitError(uiError)
                    }
                }
            } catch (error: CancellationException) {
                // Cancelamento nao e falha: o estado sera descartado com o escopo.
                throw error
            } catch (error: Throwable) {
                mutableState.update {
                    it.copy(isLoading = false, isWaitingLong = false)
                }
                emitError(RecipeAiError.RequestFailed)
            } finally {
                longWaitJob.cancel()
            }
        }
    }

    private fun adaptQuickItem(measureSeparator: String) {
        val state = mutableState.value
        val inputText = state.quickConversionText(measureSeparator)
        if (inputText.isBlank()) {
            emitError(RecipeAiError.EmptyQuickInput)
            return
        }
        if (state.quickTargetOption == QuickTargetOption.Other && state.quickCustomTargetUnit.isBlank()) {
            emitError(RecipeAiError.EmptyTargetUnit)
            return
        }
        if (!networkMonitor.isOnline()) {
            emitError(RecipeAiError.NoConnection)
            return
        }
        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true) }
            val longWaitJob = launch {
                delay(LONG_WAIT_MS)
                mutableState.update { it.copy(isWaitingLong = true) }
            }
            try {
                when (
                    val result = adaptRecipe(
                        RecipeAiRequest(
                            inputText = inputText,
                            inputType = RecipeInputType.SingleItem,
                            outputLanguageTag = state.languageTag,
                            itemNameText = state.quickIngredientName.trim().takeIf { it.isNotBlank() },
                            quantityText = state.quickInput.trim().takeIf { it.isNotBlank() },
                            targetUnit = state.quickTargetSpecificUnit,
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
                                entitlement = result.usage ?: it.entitlement,
                            )
                        }
                        entitlementRepository?.update(result.usage)
                        mutableEvents.tryEmit(RecipeAiUiEvent.QuickConversionCompleted)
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
                        val uiError = result.reason.toUiError()
                        mutableState.update {
                            it.copy(
                                isLoading = false,
                                isWaitingLong = false,
                                remainingToday = result.reason.remainingAfterFailure(it.remainingToday),
                                maxInputChars = result.reason.maxInputCharsAfterFailure(it.maxInputChars),
                            )
                        }
                        emitError(uiError)
                    }
                }
            } catch (error: CancellationException) {
                // Cancelamento nao e falha: o estado sera descartado com o escopo.
                throw error
            } catch (error: Throwable) {
                mutableState.update {
                    it.copy(isLoading = false, isWaitingLong = false)
                }
                emitError(RecipeAiError.RequestFailed)
            } finally {
                longWaitJob.cancel()
            }
        }
    }

    private fun emitError(error: RecipeAiError) {
        mutableEvents.tryEmit(RecipeAiUiEvent.Error(error))
    }

    private fun savePreferences() {
        val state = mutableState.value
        viewModelScope.launch {
            preferencesRepository.save(
                UserPreferences(
                    measurementPreference = UserMeasurementPreference(
                        profileId = state.measurementProfile?.id
                            ?: measurementProfiles.suggestedProfileIdForCurrentDevice(),
                        explicitlySelectedByUser = state.measurementProfileConfirmed,
                    ),
                    languageTag = state.languageTag,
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
    val measurementProfiles: List<MeasurementProfile> = emptyList(),
    val measurementProfile: MeasurementProfile? = null,
    val suggestedMeasurementProfileId: MeasurementProfileId = MeasurementProfileId.METRIC_INTL,
    val measurementProfileConfirmed: Boolean = false,
    val languageTag: String = "pt-BR",
    val themeMode: ThemeMode = ThemeMode.Light,
    val onboardingCompleted: Boolean = false,
    val kitchenSetupCompleted: Boolean = false,
    val preferencesLoaded: Boolean = false,
    val isLoading: Boolean = false,
    val adaptedRecipe: AdaptedRecipe? = null,
    val baseAdaptedRecipe: AdaptedRecipe? = null,
    val scaleFactor: Double = 1.0,
    val currentRecipeSaved: Boolean = false,
    val maxInputChars: Int = MAX_INPUT_CHARS,
    val remainingToday: Int? = null,
    val entitlement: br.com.receitanamedida.core.ai.model.EntitlementState =
        br.com.receitanamedida.core.ai.model.EntitlementState(),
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

    val quickTargetSpecificUnit: String?
        get() = when (quickTargetOption) {
            QuickTargetOption.Other -> quickCustomTargetUnit.trim().takeIf { it.isNotBlank() }
            else -> quickTargetOption.specificUnit
        }
}

sealed interface RecipeAiUiEvent {
    data class Error(val error: RecipeAiError) : RecipeAiUiEvent
    data object RecipeAdapted : RecipeAiUiEvent
    data object QuickConversionCompleted : RecipeAiUiEvent
}

sealed interface RecipeAiError {
    data object EmptyRecipeInput : RecipeAiError
    data object EmptyQuickInput : RecipeAiError
    data object EmptyTargetUnit : RecipeAiError
    data object RequestFailed : RecipeAiError
    data class DailyLimitReached(val limit: Int) : RecipeAiError
    data class FreeDailyLimitReached(val limit: Int) : RecipeAiError
    data class RewardedLimitReached(val limit: Int) : RecipeAiError
    data class PremiumMonthlyLimitReached(val limit: Int) : RecipeAiError
    data class SavedRecipesLimitReached(val limit: Int) : RecipeAiError
    data object RewardedUnavailable : RecipeAiError
    data class AppQuotaReached(val limit: Int) : RecipeAiError
    data class InputTooLong(val limit: Int) : RecipeAiError
    data object NoConnection : RecipeAiError
    data object AccessVerificationFailed : RecipeAiError
}

private fun RecipeAiFailureReason.toUiError(): RecipeAiError = when (this) {
    is RecipeAiFailureReason.DailyLimitReached -> RecipeAiError.DailyLimitReached(limit)
    is RecipeAiFailureReason.FreeDailyLimitReached -> RecipeAiError.FreeDailyLimitReached(limit)
    is RecipeAiFailureReason.RewardedLimitReached -> RecipeAiError.RewardedLimitReached(limit)
    is RecipeAiFailureReason.PremiumMonthlyLimitReached -> RecipeAiError.PremiumMonthlyLimitReached(limit)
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
