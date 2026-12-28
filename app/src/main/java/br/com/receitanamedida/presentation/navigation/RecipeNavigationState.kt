package br.com.receitanamedida.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import br.com.receitanamedida.presentation.ui.settings.SettingsState

internal class RecipeNavigationState(
    initial: AppScreen = AppScreen.Onboarding,
    stack: List<String> = emptyList(),
    forward: Boolean = true,
    selectedId: Long? = null,
) {
    private var screenName by mutableStateOf(initial.name)
    private var backStackNames by mutableStateOf(stack)
    var isForwardNavigation by mutableStateOf(forward)
        private set
    var selectedHistoryEntryId by mutableStateOf(selectedId)
    val screen: AppScreen get() = AppScreen.valueOf(screenName)
    val canGoBack: Boolean get() = backStackNames.isNotEmpty()

    fun resolve(state: SettingsState): AppScreen = when {
        !state.preferencesLoaded -> screen
        !state.onboardingCompleted -> AppScreen.Onboarding
        !state.kitchenSetupCompleted && screen in setOf(AppScreen.Onboarding, AppScreen.KitchenSetup) -> {
            AppScreen.KitchenSetup
        }

        state.kitchenSetupCompleted && screen in setOf(AppScreen.Onboarding, AppScreen.KitchenSetup) -> {
            AppScreen.Home
        }

        else -> screen
    }

    fun navigateTo(destination: AppScreen) {
        val currentScreen = screen
        if (destination == currentScreen) return
        backStackNames = backStackNames + currentScreen.name
        isForwardNavigation = true
        screenName = destination.name
    }

    fun popBackStack() {
        val previous = backStackNames.lastOrNull() ?: return
        backStackNames = backStackNames.dropLast(1)
        isForwardNavigation = false
        screenName = previous
    }

    fun replaceRoot(destination: AppScreen) {
        if (screenName == destination.name && backStackNames.isEmpty()) return
        backStackNames = emptyList()
        isForwardNavigation = true
        screenName = destination.name
        selectedHistoryEntryId = null
    }

    companion object {
        val Saver = listSaver<RecipeNavigationState, Any>(
            save = {
                listOf(it.screenName, it.isForwardNavigation, it.selectedHistoryEntryId ?: -1L) + it.backStackNames
            },
            restore = { saved ->
                RecipeNavigationState(
                    initial = AppScreen.valueOf(saved[0] as String),
                    forward = saved[1] as Boolean,
                    selectedId = (saved[2] as Long).takeIf { it >= 0 },
                    stack = saved.drop(3).map { it as String },
                )
            },
        )
    }
}

@Composable
internal fun rememberRecipeNavigationState() =
    rememberSaveable(saver = RecipeNavigationState.Saver) { RecipeNavigationState() }
