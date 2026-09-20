package br.com.receitanamedida.core.data.measurement

import androidx.test.core.app.ApplicationProvider
import br.com.receitanamedida.core.domain.model.MeasurementProfileId
import com.google.common.truth.Truth.assertThat
import java.util.Locale
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AssetMeasurementProfileRepositoryTest {
    private val repository = AssetMeasurementProfileRepository(ApplicationProvider.getApplicationContext())

    @Test
    fun `maps device countries to their official measurement profiles`() {
        assertThat(repository.suggestedProfileId(locale("pt", "BR")))
            .isEqualTo(MeasurementProfileId.BR_METRIC)
        assertThat(repository.suggestedProfileId(locale("en", "US")))
            .isEqualTo(MeasurementProfileId.US_CUSTOMARY)
        assertThat(repository.suggestedProfileId(locale("ja", "JP")))
            .isEqualTo(MeasurementProfileId.JP_METRIC)
        assertThat(repository.suggestedProfileId(locale("en", "AU")))
            .isEqualTo(MeasurementProfileId.AU_METRIC)
        assertThat(repository.suggestedProfileId(locale("es", "MX")))
            .isEqualTo(MeasurementProfileId.METRIC_INTL)
    }

    private fun locale(language: String, country: String): Locale = Locale.Builder()
        .setLanguage(language)
        .setRegion(country)
        .build()
}
