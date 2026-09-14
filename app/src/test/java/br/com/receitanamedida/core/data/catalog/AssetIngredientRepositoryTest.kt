package br.com.receitanamedida.core.data.catalog

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AssetIngredientRepositoryTest {
    @Test
    fun `loads packaged MVP catalog asset`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val repository = AssetIngredientRepository.load(context)

        assertThat(repository.findByAlias("mel", "pt")?.id).isEqualTo("honey")
        assertThat(repository.directEquivalence("honey", CulinaryUnit.Cup)?.grams).isEqualTo(339.0)
    }
}
