package br.com.receitanamedida.core.domain.model

enum class MeasurementProfileId {
    BR_METRIC,
    US_CUSTOMARY,
    CA_METRIC_MIXED,
    UK_METRIC,
    AU_METRIC,
    NZ_METRIC,
    JP_METRIC,
    METRIC_INTL,
    IMPERIAL_LEGACY,
}

data class MeasurementProfile(
    val id: MeasurementProfileId,
    val version: String,
    val userSelectable: Boolean,
    val suggestedCountries: Set<String>,
    val primaryMassUnit: String,
    val largeMassUnit: String,
    val primaryVolumeUnit: String,
    val largeVolumeUnit: String,
    val cupMilliliters: Double,
    val tablespoonMilliliters: Double,
    val teaspoonMilliliters: Double,
    val riceCupMilliliters: Double? = null,
    val temperatureUnit: String,
    val panSizeUnit: String,
    val supportsGasMark: Boolean = false,
)

data class UserMeasurementPreference(
    val profileId: MeasurementProfileId = MeasurementProfileId.BR_METRIC,
    val explicitlySelectedByUser: Boolean = false,
)
