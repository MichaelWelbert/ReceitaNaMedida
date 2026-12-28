package br.com.receitanamedida.domain.repository

import br.com.receitanamedida.domain.model.MeasurementProfile
import br.com.receitanamedida.domain.model.MeasurementProfileId
import java.util.Locale

interface MeasurementProfileRepository {
    fun profiles(): List<MeasurementProfile>
    fun profile(id: MeasurementProfileId): MeasurementProfile
    fun suggestedProfileId(locale: Locale): MeasurementProfileId
    fun suggestedProfileIdForCurrentDevice(): MeasurementProfileId
}
