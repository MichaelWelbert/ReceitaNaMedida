package br.com.receitanamedida.core.domain

import br.com.receitanamedida.core.domain.model.MeasurementProfile
import br.com.receitanamedida.core.domain.model.MeasurementProfileId
import br.com.receitanamedida.core.domain.repository.MeasurementProfileRepository
import java.util.Locale

class TestMeasurementProfileRepository : MeasurementProfileRepository {
    private val metric = MeasurementProfile(
        id = MeasurementProfileId.METRIC_INTL,
        version = "1.0.0",
        userSelectable = true,
        suggestedCountries = emptySet(),
        primaryMassUnit = "g",
        largeMassUnit = "kg",
        primaryVolumeUnit = "mL",
        largeVolumeUnit = "L",
        cupMilliliters = 250.0,
        tablespoonMilliliters = 15.0,
        teaspoonMilliliters = 5.0,
        temperatureUnit = "C",
        panSizeUnit = "cm",
    )

    override fun profiles(): List<MeasurementProfile> = listOf(metric)
    override fun profile(id: MeasurementProfileId): MeasurementProfile = metric.copy(id = id)
    override fun suggestedProfileId(locale: Locale): MeasurementProfileId = MeasurementProfileId.METRIC_INTL
    override fun suggestedProfileIdForCurrentDevice(): MeasurementProfileId = MeasurementProfileId.METRIC_INTL
}
