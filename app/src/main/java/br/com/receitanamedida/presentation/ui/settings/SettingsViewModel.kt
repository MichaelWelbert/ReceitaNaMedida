package br.com.receitanamedida.presentation.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.receitanamedida.domain.model.MeasurementProfile
import br.com.receitanamedida.domain.model.SubscriptionPlan
import br.com.receitanamedida.domain.model.ThemeMode
import br.com.receitanamedida.domain.model.UserMeasurementPreference
import br.com.receitanamedida.domain.model.UserPreferences
import br.com.receitanamedida.domain.repository.EntitlementRepository
import br.com.receitanamedida.domain.repository.MeasurementProfileRepository
import br.com.receitanamedida.domain.repository.PreferencesRepository
import br.com.receitanamedida.presentation.ui.shared.RecipeAiError
import br.com.receitanamedida.presentation.ui.shared.RecipeAiUiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val measurementProfiles: MeasurementProfileRepository,
    private val entitlementRepository: EntitlementRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = mutableState.asStateFlow()
    private val mutableEvents = MutableSharedFlow<RecipeAiUiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<RecipeAiUiEvent> = mutableEvents.asSharedFlow()

    init {
        val suggestedProfileId = measurementProfiles.suggestedProfileIdForCurrentDevice()
        val profiles = measurementProfiles.profiles()
            .sortedBy { it.id != suggestedProfileId }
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
            runCatching { entitlementRepository.refresh() }
        }
        viewModelScope.launch {
            entitlementRepository.state.collect { entitlement ->
                mutableState.update { it.copy(entitlement = entitlement) }
            }
        }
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

    fun claimRewardedCredit(rewardEventId: String) {
        viewModelScope.launch {
            try {
                entitlementRepository.claimRewardedCredit(rewardEventId)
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
                entitlementRepository.setDebugPlan(plan)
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
}
