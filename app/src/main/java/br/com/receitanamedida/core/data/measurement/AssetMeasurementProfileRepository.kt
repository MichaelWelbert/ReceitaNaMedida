package br.com.receitanamedida.core.data.measurement

import android.content.Context
import android.os.LocaleList
import br.com.receitanamedida.core.domain.model.MeasurementProfile
import br.com.receitanamedida.core.domain.model.MeasurementProfileId
import br.com.receitanamedida.core.domain.repository.MeasurementProfileRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import org.json.JSONObject

@Singleton
class AssetMeasurementProfileRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : MeasurementProfileRepository {
    private val allProfiles: List<MeasurementProfile> by lazy(::readProfiles)
    private val profilesById: Map<MeasurementProfileId, MeasurementProfile> by lazy {
        allProfiles.associateBy(MeasurementProfile::id)
    }

    override fun profiles(): List<MeasurementProfile> = allProfiles.filter(MeasurementProfile::userSelectable)

    override fun profile(id: MeasurementProfileId): MeasurementProfile =
        profilesById[id] ?: profilesById.getValue(MeasurementProfileId.METRIC_INTL)

    override fun suggestedProfileId(locale: Locale): MeasurementProfileId {
        val country = locale.country.uppercase(Locale.ROOT)
        return allProfiles.firstOrNull { country.isNotBlank() && country in it.suggestedCountries }?.id
            ?: MeasurementProfileId.METRIC_INTL
    }

    override fun suggestedProfileIdForCurrentDevice(): MeasurementProfileId = suggestedProfileId(
        LocaleList.getAdjustedDefault()[0]
            ?: context.resources.configuration.locales[0]
            ?: Locale.getDefault(Locale.Category.FORMAT),
    )

    private fun readProfiles(): List<MeasurementProfile> {
        val text = context.assets.open("measurement-profiles-v1.json").bufferedReader().use { it.readText() }
        val document = JSONObject(text)
        val version = document.getString("version")
        return buildList {
            val entries = document.getJSONArray("profiles")
            for (index in 0 until entries.length()) {
                val entry = entries.getJSONObject(index)
                val mass = entry.getJSONObject("mass")
                val volume = entry.getJSONObject("volume")
                val countries = buildSet {
                    val values = entry.getJSONArray("suggested_countries")
                    for (countryIndex in 0 until values.length()) add(values.getString(countryIndex))
                }
                add(
                    MeasurementProfile(
                        id = MeasurementProfileId.valueOf(entry.getString("id")),
                        version = version,
                        userSelectable = entry.getBoolean("user_selectable"),
                        suggestedCountries = countries,
                        primaryMassUnit = mass.getString("primary"),
                        largeMassUnit = mass.getString("large"),
                        primaryVolumeUnit = volume.getString("primary"),
                        largeVolumeUnit = volume.getString("large"),
                        cupMilliliters = entry.getDouble("cup_ml"),
                        tablespoonMilliliters = entry.getDouble("tablespoon_ml"),
                        teaspoonMilliliters = entry.getDouble("teaspoon_ml"),
                        riceCupMilliliters = entry.optDouble("rice_cup_ml").takeIf { !it.isNaN() },
                        temperatureUnit = entry.getString("temperature"),
                        panSizeUnit = entry.getString("pan_size"),
                        supportsGasMark = entry.optBoolean("supports_gas_mark"),
                    ),
                )
            }
        }
    }
}
