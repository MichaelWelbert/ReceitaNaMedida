package br.com.receitanamedida.presentation.navigation

import androidx.compose.runtime.saveable.SaverScope
import br.com.receitanamedida.presentation.ui.settings.SettingsState
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RecipeNavigationTest {
    @Test
    fun onboardingAndSetupAreRemovedWhenTheUserReachesHome() {
        val navigation = RecipeNavigationState()
        val ready = SettingsState(preferencesLoaded = true)
        assertThat(navigation.resolve(ready)).isEqualTo(AppScreen.Onboarding)
        val onboarded = ready.copy(onboardingCompleted = true)
        assertThat(navigation.resolve(onboarded)).isEqualTo(AppScreen.KitchenSetup)
        navigation.replaceRoot(AppScreen.KitchenSetup)
        navigation.replaceRoot(navigation.resolve(onboarded.copy(kitchenSetupCompleted = true)))
        assertThat(navigation.screen).isEqualTo(AppScreen.Home)
        assertThat(navigation.canGoBack).isFalse()
    }

    @Test
    fun savedDetailRetainsTheSelectionAndBackStack() {
        val navigation = RecipeNavigationState(AppScreen.Home)
        navigation.navigateTo(AppScreen.SavedRecipes)
        navigation.selectedHistoryEntryId = 72L
        navigation.navigateTo(AppScreen.SavedRecipeDetail)
        navigation.navigateTo(AppScreen.SavedRecipeDetail)

        val saved = with(RecipeNavigationState.Saver) {
            SaverScope { true }.save(navigation)
        }
        val restored = checkNotNull(RecipeNavigationState.Saver.restore(checkNotNull(saved)))
        assertThat(restored.screen).isEqualTo(AppScreen.SavedRecipeDetail)
        assertThat(restored.selectedHistoryEntryId).isEqualTo(72L)
        restored.popBackStack()
        assertThat(restored.screen).isEqualTo(AppScreen.SavedRecipes)
        restored.popBackStack()
        assertThat(restored.screen).isEqualTo(AppScreen.Home)
        assertThat(restored.canGoBack).isFalse()
    }
}
