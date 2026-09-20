package br.com.receitanamedida.core.domain.repository

import br.com.receitanamedida.core.domain.model.MeasurementProfile
import br.com.receitanamedida.core.domain.model.MeasurementProfileId
import java.util.Locale

interface MeasurementProfileRepository {
    fun profiles(): List<MeasurementProfile>
    fun profile(id: MeasurementProfileId): MeasurementProfile
    fun suggestedProfileId(locale: Locale): MeasurementProfileId
    fun suggestedProfileIdForCurrentDevice(): MeasurementProfileId
}
