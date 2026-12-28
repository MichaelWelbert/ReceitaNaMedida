package br.com.receitanamedida.presentation.ui.kitchensetup

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import br.com.receitanamedida.data.repository.AssetMeasurementProfileRepository
import br.com.receitanamedida.domain.model.MeasurementProfileId
import br.com.receitanamedida.presentation.ui.measurement.labelRes
import br.com.receitanamedida.presentation.ui.settings.SettingsState
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "pt-rBR-w411dp-h891dp")
class KitchenSetupScreenTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test
    fun selectingCountriesKeepsRowsInPlaceAfterScrolling() {
        val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        val context = controller.get()
        val repository = AssetMeasurementProfileRepository(context)
        val profiles = repository.profiles()
        val selected = mutableStateOf(repository.profile(MeasurementProfileId.BR_METRIC))
        context.setContent {
            RecipeTheme {
                KitchenSetupScreen(
                    state = SettingsState(
                        measurementProfiles = profiles,
                        measurementProfile = selected.value,
                        suggestedMeasurementProfileId = MeasurementProfileId.BR_METRIC,
                    ),
                    onTargetChange = { selected.value = it },
                    onContinue = {},
                )
            }
        }

        fun row(index: Int) = compose.onNodeWithText(context.getString(profiles[index].id.labelRes()))

        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(3)
        val first = row(3).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val second = row(4).assertIsDisplayed().fetchSemanticsNode().boundsInRoot

        row(4).performClick().assertIsSelected()
        assertThat(row(4).fetchSemanticsNode().boundsInRoot).isEqualTo(second)
        row(3).performClick().assertIsSelected()
        row(4).assertIsNotSelected()
        assertThat(row(3).fetchSemanticsNode().boundsInRoot).isEqualTo(first)
        assertThat(row(4).fetchSemanticsNode().boundsInRoot).isEqualTo(second)
        controller.pause().stop().destroy()
    }
}
