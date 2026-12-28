package br.com.receitanamedida.presentation.ui.home

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import br.com.receitanamedida.R
import br.com.receitanamedida.presentation.navigation.AppScreen
import br.com.receitanamedida.presentation.navigation.RecipeNavigationState
import br.com.receitanamedida.presentation.ui.quickconversion.QuickConversionScreen
import br.com.receitanamedida.presentation.ui.quickconversion.QuickConversionState
import br.com.receitanamedida.presentation.ui.theme.ReceitaNaMedidaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "pt-rBR-w411dp-h891dp")
class HomeScreenTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test
    fun opensQuickConversionAndReturnsHome() {
        val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        val context = controller.get()
        context.setContent {
            ReceitaNaMedidaTheme {
                val nav = remember { RecipeNavigationState(AppScreen.Home) }
                when (nav.screen) {
                    AppScreen.Home -> HomeScreen(
                        languageTag = "pt-BR",
                        isPremium = true,
                        onQuickConversion = { nav.navigateTo(AppScreen.QuickConversion) },
                        onAdaptRecipe = {},
                        onSettings = {},
                    )
                    AppScreen.QuickConversion -> QuickConversionScreen(
                        state = QuickConversionState(),
                        remainingToday = null,
                        historyEntries = emptyList(),
                        showResultDialog = false,
                        onResultDismiss = {},
                        onBack = nav::popBackStack,
                        onInputChange = {},
                        onIngredientNameChange = {},
                        onQuickTargetChange = {},
                        onQuickCustomTargetChange = {},
                        onConvert = {},
                        adsCoordinator = null,
                        onRemoveAds = {},
                    )
                    else -> Unit
                }
            }
        }

        val title = context.getString(R.string.home_quick_conversion_title)
        val convert = context.getString(R.string.quick_action_convert)
        compose.onNodeWithText(title).assertIsDisplayed().performClick()
        compose.onNodeWithText(convert).assertIsDisplayed()
        val back = context.getString(R.string.result_back_content_description)
        compose.onNodeWithContentDescription(back).performClick()
        compose.onNodeWithText(title).assertIsDisplayed()
        controller.pause().stop().destroy()
    }
}
