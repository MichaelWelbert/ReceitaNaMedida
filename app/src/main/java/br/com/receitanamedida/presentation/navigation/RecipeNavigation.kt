package br.com.receitanamedida.presentation.navigation

import android.content.res.Configuration
import android.os.LocaleList
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.receitanamedida.R
import br.com.receitanamedida.domain.model.AdaptedRecipe
import br.com.receitanamedida.domain.model.ConversionHistoryEntryType
import br.com.receitanamedida.domain.model.ThemeMode
import br.com.receitanamedida.presentation.ads.AdsCoordinator
import br.com.receitanamedida.presentation.ui.adaptedrecipe.AdaptedRecipeScreen
import br.com.receitanamedida.presentation.ui.history.HistoryViewModel
import br.com.receitanamedida.presentation.ui.history.SavedRecipeDetailScreen
import br.com.receitanamedida.presentation.ui.history.SavedRecipesScreen
import br.com.receitanamedida.presentation.ui.home.HomeScreen
import br.com.receitanamedida.presentation.ui.kitchensetup.KitchenSetupScreen
import br.com.receitanamedida.presentation.ui.onboarding.OnboardingScreen
import br.com.receitanamedida.presentation.ui.premium.PremiumOfferSheet
import br.com.receitanamedida.presentation.ui.premium.QuotaLimitSheet
import br.com.receitanamedida.presentation.ui.quickconversion.QuickConversionScreen
import br.com.receitanamedida.presentation.ui.quickconversion.QuickConversionViewModel
import br.com.receitanamedida.presentation.ui.recipeadaptation.AdaptRecipeScreen
import br.com.receitanamedida.presentation.ui.recipeadaptation.AdaptRecipeViewModel
import br.com.receitanamedida.presentation.ui.settings.RecipeConfirmDialog
import br.com.receitanamedida.presentation.ui.settings.SettingsScreen
import br.com.receitanamedida.presentation.ui.settings.SettingsViewModel
import br.com.receitanamedida.presentation.ui.shared.RecipeAiError
import br.com.receitanamedida.presentation.ui.shared.RecipeAiUiEvent
import br.com.receitanamedida.presentation.ui.shared.RecipeSharedScreenBackground
import br.com.receitanamedida.presentation.ui.shared.message
import br.com.receitanamedida.presentation.ui.theme.ReceitaNaMedidaTheme
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.merge
import java.io.File
import java.io.OutputStream
import java.util.Locale
import java.util.UUID

@Composable
private fun RecipeLocalizedContent(
    languageTag: String,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val locale = Locale.forLanguageTag(languageTag)
    val configuration = Configuration(LocalConfiguration.current).apply {
        setLocale(locale)
        setLocales(LocaleList(locale))
    }
    val localizedContext = context.createConfigurationContext(configuration)

    // Keep the Activity available after replacing LocalContext with translated resources.
    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalActivity provides activity,
    ) {
        content()
    }
}

@Composable
internal fun RecipeNavigation(
    writePng: suspend ((OutputStream) -> Unit) -> File,
    applySystemBars: (Boolean) -> Unit,
    adsCoordinator: AdsCoordinator,
    settingsViewModel: SettingsViewModel = hiltViewModel(),
    quickViewModel: QuickConversionViewModel = hiltViewModel(),
    recipeViewModel: AdaptRecipeViewModel = hiltViewModel(),
    historyViewModel: HistoryViewModel = hiltViewModel(),
) {
    val activity = LocalActivity.current
    val navigation = rememberRecipeNavigationState()
    var showPremiumSheet by rememberSaveable { mutableStateOf(false) }
    var modalError by remember { mutableStateOf<RecipeAiError?>(null) }
    var showQuickResultDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarMessages = remember {
        MutableSharedFlow<String>(
            extraBufferCapacity = 1,
            onBufferOverflow = BufferOverflow.DROP_OLDEST,
        )
    }
    val settings by settingsViewModel.state.collectAsStateWithLifecycle()
    val quickState by quickViewModel.state.collectAsStateWithLifecycle()
    val recipeState by recipeViewModel.state.collectAsStateWithLifecycle()
    val remaining = settings.entitlement.knownRemaining
    val historyState by historyViewModel.state.collectAsStateWithLifecycle()
    val selectedHistoryEntry = historyState.savedRecipeEntries.firstOrNull {
        it.id == navigation.selectedHistoryEntryId
    }
    val systemDarkTheme = isSystemInDarkTheme()
    val darkTheme = when (settings.themeMode) {
        ThemeMode.System -> systemDarkTheme
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val screen = navigation.screen
    val resolvedScreen = navigation.resolve(settings)

    SideEffect {
        applySystemBars(darkTheme)
    }

    LaunchedEffect(
        settings.preferencesLoaded,
        settings.onboardingCompleted,
        settings.kitchenSetupCompleted,
    ) {
        if (!settings.preferencesLoaded) return@LaunchedEffect

        when {
            !settings.onboardingCompleted -> navigation.replaceRoot(AppScreen.Onboarding)
            !settings.kitchenSetupCompleted && screen == AppScreen.Onboarding -> navigation.replaceRoot(AppScreen.KitchenSetup)
            settings.kitchenSetupCompleted && screen in setOf(AppScreen.Onboarding, AppScreen.KitchenSetup) -> {
                navigation.replaceRoot(AppScreen.Home)
            }
        }
    }

    BackHandler(enabled = settings.preferencesLoaded && navigation.canGoBack) {
        navigation.popBackStack()
    }

    RecipeLocalizedContent(languageTag = settings.languageTag) {
        ReceitaNaMedidaTheme(darkTheme = darkTheme) {
            val localizedContext = LocalContext.current
            val currentContext by rememberUpdatedState(localizedContext)
            val currentScreen by rememberUpdatedState(resolvedScreen)

            LaunchedEffect(resolvedScreen) {
                if (resolvedScreen != AppScreen.QuickConversion) {
                    showQuickResultDialog = false
                }
            }

            LaunchedEffect(snackbarMessages) {
                snackbarMessages.collectLatest { message ->
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(message)
                }
            }

            LaunchedEffect(settingsViewModel, quickViewModel, recipeViewModel) {
                merge(
                    settingsViewModel.events,
                    quickViewModel.events,
                    recipeViewModel.events,
                ).collect { event ->
                    when (event) {
                        is RecipeAiUiEvent.Error -> when (event.error) {
                            is RecipeAiError.FreeDailyLimitReached,
                            is RecipeAiError.RewardedLimitReached,
                            is RecipeAiError.PremiumMonthlyLimitReached,
                            is RecipeAiError.SavedRecipesLimitReached -> modalError = event.error

                            else -> snackbarMessages.emit(event.error.message(currentContext))
                        }

                        RecipeAiUiEvent.QuickConversionCompleted -> {
                            if (currentScreen == AppScreen.QuickConversion) {
                                showQuickResultDialog = true
                            }
                        }

                        RecipeAiUiEvent.RecipeAdapted -> {
                            if (currentScreen == AppScreen.AdaptRecipe) {
                                navigation.navigateTo(AppScreen.AdaptedRecipe)
                            }
                        }
                    }
                }
            }

            RecipeSharedScreenBackground {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent,
                    snackbarHost = {
                        val hasBottomActions = resolvedScreen in setOf(
                            AppScreen.QuickConversion,
                            AppScreen.AdaptRecipe,
                            AppScreen.AdaptedRecipe,
                            AppScreen.SavedRecipeDetail,
                        )
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.padding(
                                start = RecipeDimen.screenPadding,
                                end = RecipeDimen.screenPadding,
                                bottom = if (hasBottomActions) 84.dp else RecipeSpacing.lg,
                            ),
                        )
                    },
                ) { padding ->
                    AnimatedContent(
                        targetState = settings.preferencesLoaded,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(durationMillis = 220)).togetherWith(
                                fadeOut(animationSpec = tween(durationMillis = 160)),
                            )
                        },
                        label = "initial_loading",
                    ) { preferencesLoaded ->
                        if (!preferencesLoaded) {
                            LoadingPreferencesScreen(padding = padding)
                            return@AnimatedContent
                        }

                        AnimatedContent(
                            targetState = resolvedScreen,
                            transitionSpec = {
                                val direction = if (navigation.isForwardNavigation) 1 else -1
                                (
                                    slideInHorizontally(
                                        animationSpec = tween(durationMillis = 260),
                                        initialOffsetX = { width -> width * direction },
                                    ) + fadeIn(animationSpec = tween(durationMillis = 220))
                                ).togetherWith(
                                    slideOutHorizontally(
                                        animationSpec = tween(durationMillis = 220),
                                        targetOffsetX = { width -> -width * direction },
                                    ) + fadeOut(animationSpec = tween(durationMillis = 160)),
                                )
                            },
                            label = "screen_navigation",
                        ) { currentScreen ->
                        when (currentScreen) {
                            AppScreen.Onboarding -> OnboardingScreen(
                                padding = padding,
                                onComplete = {
                                    settingsViewModel.completeOnboarding()
                                    navigation.replaceRoot(AppScreen.KitchenSetup)
                                },
                            )

                            AppScreen.KitchenSetup -> KitchenSetupScreen(
                                padding = padding,
                                state = settings,
                                onTargetChange = settingsViewModel::updateMeasurementProfile,
                                onContinue = {
                                    settingsViewModel.completeKitchenSetup()
                                    navigation.replaceRoot(AppScreen.Home)
                                },
                            )

                            AppScreen.Home -> HomeScreen(
                                languageTag = settings.languageTag,
                                isPremium = settings.entitlement.isPremium,
                                onQuickConversion = { navigation.navigateTo(AppScreen.QuickConversion) },
                                onAdaptRecipe = { navigation.navigateTo(AppScreen.AdaptRecipe) },
                                onSettings = { navigation.navigateTo(AppScreen.Settings) },
                                adsCoordinator = adsCoordinator,
                                onPremium = { showPremiumSheet = true },
                                onRemoveAds = { showPremiumSheet = true },
                            )

                            AppScreen.QuickConversion -> {
                                val quickMeasureSeparator = stringResource(R.string.quick_phrase_of)
                                QuickConversionScreen(
                                    state = quickState,
                                    remainingToday = remaining,
                                    historyEntries = historyState.quickEntries,
                                    showResultDialog = showQuickResultDialog,
                                    onResultDismiss = { showQuickResultDialog = false },
                                    onBack = navigation::popBackStack,
                                    onInputChange = quickViewModel::updateQuickInput,
                                    onIngredientNameChange = quickViewModel::updateQuickIngredientName,
                                    onQuickTargetChange = quickViewModel::updateQuickTarget,
                                    onQuickCustomTargetChange = quickViewModel::updateQuickCustomTargetUnit,
                                    onConvert = { quickViewModel.adaptQuickInput(quickMeasureSeparator, settings.languageTag) },
                                    adsCoordinator = adsCoordinator,
                                    onRemoveAds = { showPremiumSheet = true },
                                )
                        }

                        AppScreen.AdaptRecipe -> AdaptRecipeScreen(
                            state = recipeState.copy(
                                measurementProfile = settings.measurementProfile,
                                measurementProfiles = settings.measurementProfiles,
                            ),
                            onBack = navigation::popBackStack,
                            onSavedRecipes = {
                                navigation.selectedHistoryEntryId = null
                                navigation.navigateTo(AppScreen.SavedRecipes)
                            },
                            onInputChange = recipeViewModel::updateRecipeInput,
                            onTargetChange = settingsViewModel::updateMeasurementProfile,
                            onAdapt = {
                                recipeViewModel.adaptRecipeInput(settings.languageTag, settings.measurementProfile?.id)
                            },
                            adsCoordinator = adsCoordinator,
                            onRemoveAds = { showPremiumSheet = true },
                        )

                        AppScreen.AdaptedRecipe -> AdaptedRecipeScreen(
                            writePng = writePng,
                            state = recipeState.copy(measurementProfile = settings.measurementProfile),
                            remainingToday = remaining,
                            onSave = recipeViewModel::saveCurrentAdaptedRecipe,
                            onScaleChange = recipeViewModel::updateScaleFactor,
                            onBack = navigation::popBackStack,
                            onShowSnackbar = { snackbarMessages.tryEmit(it) },
                            onDone = {
                                activity?.let { currentActivity ->
                                    adsCoordinator.showRecipeResultInterstitial(
                                        activity = currentActivity,
                                        onContinue = navigation::popBackStack,
                                    )
                                } ?: navigation.popBackStack()
                            },
                        )

                        AppScreen.SavedRecipeDetail -> {
                            val entry = selectedHistoryEntry
                            if (entry?.entryType == ConversionHistoryEntryType.SavedRecipe) {
                                SavedRecipeDetailScreen(
                                    writePng = writePng,
                                    entry = entry,
                                    onBack = navigation::popBackStack,
                                    onDone = navigation::popBackStack,
                                    onShowSnackbar = { snackbarMessages.tryEmit(it) },
                                    onDelete = {
                                        historyViewModel.delete(entry) {
                                            navigation.selectedHistoryEntryId = null
                                            navigation.popBackStack()
                                        }
                                    },
                                )
                            } else {
                                SavedRecipesScreen(
                                    entries = historyState.savedRecipeEntries,
                                    onBack = navigation::popBackStack,
                                    onEntryClick = { savedEntry ->
                                        navigation.selectedHistoryEntryId = savedEntry.id
                                        navigation.navigateTo(AppScreen.SavedRecipeDetail)
                                    },
                                    adsCoordinator = adsCoordinator,
                                    onRemoveAds = { showPremiumSheet = true },
                                )
                            }
                        }

                        AppScreen.SavedRecipes -> SavedRecipesScreen(
                            entries = historyState.savedRecipeEntries,
                            onBack = navigation::popBackStack,
                            onEntryClick = { entry ->
                                navigation.selectedHistoryEntryId = entry.id
                                navigation.navigateTo(AppScreen.SavedRecipeDetail)
                            },
                            adsCoordinator = adsCoordinator,
                            onRemoveAds = { showPremiumSheet = true },
                        )

                        AppScreen.Settings -> SettingsScreen(
                            state = settings,
                            historyCount = historyState.quickEntries.size + historyState.savedRecipeEntries.size,
                            onBack = navigation::popBackStack,
                            onTargetChange = settingsViewModel::updateMeasurementProfile,
                            onThemeChange = settingsViewModel::updateThemeMode,
                            onLanguageChange = settingsViewModel::updateLanguageTag,
                            onClearHistory = historyViewModel::clear,
                            onDebugPlanChange = settingsViewModel::setDebugPlan,
                            adsCoordinator = adsCoordinator,
                            onRemoveAds = { showPremiumSheet = true },
                        )
                    }
                    }
                    }
                }
            }
            if (showPremiumSheet) {
                PremiumOfferSheet(onDismiss = { showPremiumSheet = false })
            }
            when (val error = modalError) {
                is RecipeAiError.FreeDailyLimitReached,
                is RecipeAiError.RewardedLimitReached,
                is RecipeAiError.PremiumMonthlyLimitReached -> QuotaLimitSheet(
                    error = error,
                    onDismiss = { modalError = null },
                    onWatchRewarded = {
                        modalError = null
                        (activity as? android.app.Activity)?.let { currentActivity ->
                            adsCoordinator.showRewarded(
                                activity = currentActivity,
                                onRewarded = { settingsViewModel.claimRewardedCredit(UUID.randomUUID().toString()) },
                                onUnavailable = settingsViewModel::reportRewardedUnavailable,
                            )
                        } ?: settingsViewModel.reportRewardedUnavailable()
                    },
                    onOpenPremium = {
                        modalError = null
                        showPremiumSheet = true
                    },
                )

                is RecipeAiError.SavedRecipesLimitReached -> RecipeConfirmDialog(
                    title = stringResource(R.string.quota_saved_limit_title),
                    message = error.message(localizedContext),
                    confirmLabel = stringResource(R.string.quota_view_premium),
                    onConfirm = {
                        modalError = null
                        showPremiumSheet = true
                    },
                    onDismiss = { modalError = null },
                )

                else -> Unit
            }
        }
    }
}
