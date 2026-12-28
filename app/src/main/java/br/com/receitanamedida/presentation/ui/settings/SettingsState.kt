package br.com.receitanamedida.presentation.ui.settings

import br.com.receitanamedida.domain.model.EntitlementState
import br.com.receitanamedida.domain.model.MeasurementProfile
import br.com.receitanamedida.domain.model.MeasurementProfileId
import br.com.receitanamedida.domain.model.ThemeMode

data class SettingsState(
    val measurementProfiles: List<MeasurementProfile> = emptyList(),
    val measurementProfile: MeasurementProfile? = null,
    val suggestedMeasurementProfileId: MeasurementProfileId = MeasurementProfileId.METRIC_INTL,
    val measurementProfileConfirmed: Boolean = false,
    val languageTag: String = "pt-BR",
    val themeMode: ThemeMode = ThemeMode.Light,
    val onboardingCompleted: Boolean = false,
    val kitchenSetupCompleted: Boolean = false,
    val preferencesLoaded: Boolean = false,
    val entitlement: EntitlementState = EntitlementState(),
)
