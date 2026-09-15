package br.com.receitanamedida

import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.LocaleList
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.annotation.StringRes
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.receitanamedida.core.ai.model.AdaptedRecipe
import br.com.receitanamedida.core.ai.model.QuickTargetOption
import br.com.receitanamedida.core.ai.model.TargetPreset
import br.com.receitanamedida.core.domain.model.ThemeMode
import br.com.receitanamedida.core.designsystem.ReceitaActionCard
import br.com.receitanamedida.core.designsystem.ReceitaCard
import br.com.receitanamedida.core.designsystem.ReceitaConfirmDialog
import br.com.receitanamedida.core.designsystem.ReceitaDimen
import br.com.receitanamedida.core.designsystem.ReceitaElevation
import br.com.receitanamedida.core.designsystem.ReceitaHomeHeader
import br.com.receitanamedida.core.designsystem.ReceitaHomeTitle
import br.com.receitanamedida.core.designsystem.ReceitaMeasurementProfileCard
import br.com.receitanamedida.core.designsystem.ReceitaNaMedidaTheme
import br.com.receitanamedida.core.designsystem.ReceitaRadius
import br.com.receitanamedida.core.designsystem.ReceitaScreenBackground
import br.com.receitanamedida.core.designsystem.ReceitaSectionHeader
import br.com.receitanamedida.core.designsystem.ReceitaSettingsIcons
import br.com.receitanamedida.core.designsystem.ReceitaSettingsItem
import br.com.receitanamedida.core.designsystem.ReceitaSettingsListScope
import br.com.receitanamedida.core.designsystem.ReceitaSettingsSection
import br.com.receitanamedida.core.designsystem.ReceitaSettingsSwitchItem
import br.com.receitanamedida.core.designsystem.ReceitaSimpleChoiceDialog
import br.com.receitanamedida.core.designsystem.ReceitaSpacing
import br.com.receitanamedida.core.designsystem.ReceitaSharedScreenBackground
import br.com.receitanamedida.core.designsystem.ReceitaTargetPresetDialog
import br.com.receitanamedida.core.designsystem.ReceitaTheme
import br.com.receitanamedida.core.designsystem.ReceitaThemePickerDialog
import br.com.receitanamedida.core.designsystem.labelRes
import br.com.receitanamedida.core.domain.model.ConversionHistoryEntry
import br.com.receitanamedida.feature.history.HistoryUiState
import br.com.receitanamedida.feature.history.HistoryViewModel
import br.com.receitanamedida.feature.recipeai.RecipeAiUiState
import br.com.receitanamedida.feature.recipeai.RecipeAiViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import java.text.DateFormat
import java.util.Date

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            ReceitaNaMedidaApp(applySystemBars = ::applySystemBars)
        }
    }

    private fun applySystemBars(darkTheme: Boolean) {
        val statusBarStyle = if (darkTheme) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        }
        val navigationBarStyle = if (darkTheme) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, LIGHT_NAVIGATION_BAR_FALLBACK)
        }

        enableEdgeToEdge(
            statusBarStyle = statusBarStyle,
            navigationBarStyle = navigationBarStyle,
        )
    }

    private companion object {
        const val LIGHT_NAVIGATION_BAR_FALLBACK = 0x66000000
    }
}

private enum class AppScreen {
    KitchenSetup,
    Home,
    QuickConversion,
    AdaptRecipe,
    AdaptedRecipe,
    History,
    Settings,
}

@Composable
private fun ReceitaLocalizedContent(
    languageTag: String,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val locale = Locale.forLanguageTag(languageTag)
    val configuration = Configuration(context.resources.configuration).apply {
        setLocale(locale)
        setLocales(LocaleList(locale))
    }
    val localizedContext = context.createConfigurationContext(configuration)

    CompositionLocalProvider(LocalContext provides localizedContext) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReceitaNaMedidaApp(
    applySystemBars: (Boolean) -> Unit,
    viewModel: RecipeAiViewModel = hiltViewModel(),
    historyViewModel: HistoryViewModel = hiltViewModel(),
) {
    var screen by remember { mutableStateOf(AppScreen.KitchenSetup) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val historyState by historyViewModel.state.collectAsStateWithLifecycle()
    val systemDarkTheme = isSystemInDarkTheme()
    val darkTheme = when (state.themeMode) {
        ThemeMode.System -> systemDarkTheme
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    SideEffect {
        applySystemBars(darkTheme)
    }

    LaunchedEffect(state.preferencesLoaded, state.kitchenSetupCompleted) {
        if (state.preferencesLoaded && state.kitchenSetupCompleted && screen == AppScreen.KitchenSetup) {
            screen = AppScreen.Home
        }
    }

    ReceitaLocalizedContent(languageTag = state.languageTag) {
        ReceitaNaMedidaTheme(darkTheme = darkTheme) {
            ReceitaSharedScreenBackground {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent,
                    topBar = {
                        if (
                            screen != AppScreen.Home &&
                            screen != AppScreen.KitchenSetup &&
                            screen != AppScreen.QuickConversion &&
                            screen != AppScreen.AdaptRecipe &&
                            screen != AppScreen.AdaptedRecipe &&
                            screen != AppScreen.Settings
                        ) {
                            TopAppBar(
                                title = { Text(screenTitle(screen)) },
                                navigationIcon = {
                                    IconButton(onClick = { screen = AppScreen.Home }) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Voltar",
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = Color.Transparent,
                                    scrolledContainerColor = Color.Transparent,
                                ),
                            )
                        }
                    },
                ) { padding ->
                    if (!state.preferencesLoaded) {
                        LoadingPreferencesScreen(padding = padding)
                        return@Scaffold
                    }

                    when (screen) {
                        AppScreen.KitchenSetup -> KitchenSetupScreen(
                            padding = padding,
                            state = state,
                            onTargetChange = viewModel::updateTarget,
                            onContinue = {
                                viewModel.completeKitchenSetup()
                                screen = AppScreen.Home
                            },
                        )

                        AppScreen.Home -> HomeScreen(
                            onQuickConversion = { screen = AppScreen.QuickConversion },
                            onAdaptRecipe = { screen = AppScreen.AdaptRecipe },
                            onHistory = { screen = AppScreen.History },
                            onSettings = { screen = AppScreen.Settings },
                        )

                        AppScreen.QuickConversion -> QuickConversionScreen(
                            state = state,
                            historyEntries = historyState.entries,
                            onBack = { screen = AppScreen.Home },
                            onHistory = { screen = AppScreen.History },
                            onInputChange = viewModel::updateQuickInput,
                            onIngredientNameChange = viewModel::updateQuickIngredientName,
                            onQuickTargetChange = viewModel::updateQuickTarget,
                            onQuickCustomTargetChange = viewModel::updateQuickCustomTargetUnit,
                            onConvert = viewModel::adaptQuickInput,
                        )

                        AppScreen.AdaptRecipe -> AdaptRecipeScreen(
                            state = state,
                            onBack = { screen = AppScreen.Home },
                            onInputChange = viewModel::updateRecipeInput,
                            onTargetChange = viewModel::updateTarget,
                            onUseKitchenScaleChange = viewModel::updateUseKitchenScale,
                            onAdapt = viewModel::adaptRecipeInput,
                            onOpenResult = { screen = AppScreen.AdaptedRecipe },
                        )

                        AppScreen.AdaptedRecipe -> AdaptedRecipeScreen(
                            state = state,
                            onSave = viewModel::saveCurrentAdaptedRecipe,
                            onScaleChange = viewModel::updateScaleFactor,
                            onBack = { screen = AppScreen.AdaptRecipe },
                            onDone = { screen = AppScreen.Home },
                        )

                        AppScreen.History -> HistoryScreen(
                            padding = padding,
                            state = historyState,
                            onClear = historyViewModel::clear,
                        )

                        AppScreen.Settings -> SettingsScreen(
                            state = state,
                            historyCount = historyState.entries.size,
                            onBack = { screen = AppScreen.Home },
                            onTargetChange = viewModel::updateTarget,
                            onThemeChange = viewModel::updateThemeMode,
                            onLanguageChange = viewModel::updateLanguageTag,
                            onUseKitchenScaleChange = viewModel::updateUseKitchenScale,
                            onClearHistory = historyViewModel::clear,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun screenTitle(screen: AppScreen): String = when (screen) {
    AppScreen.KitchenSetup -> "Minha cozinha"
    AppScreen.Home -> "Receita na Medida"
    AppScreen.QuickConversion -> "Converter um item"
    AppScreen.AdaptRecipe -> "Adaptar receita"
    AppScreen.AdaptedRecipe -> "Receita adaptada"
    AppScreen.History -> "Historico"
    AppScreen.Settings -> stringResource(R.string.settings_title)
}

@Composable
private fun LoadingPreferencesScreen(padding: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(12.dp))
        Text("Carregando preferencias...")
    }
}

@Composable
private fun KitchenSetupScreen(
    padding: PaddingValues,
    state: RecipeAiUiState,
    onTargetChange: (TargetPreset) -> Unit,
    onContinue: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Antes de converter, vamos ajustar para os utensilios que voce realmente usa.",
            style = MaterialTheme.typography.titleMedium,
        )
        TargetPresetSelector(
            title = "Como voce costuma medir?",
            selected = state.targetPreset,
            onTargetChange = onTargetChange,
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onContinue,
        ) {
            Text("Usar estas preferencias")
        }
    }
}

@Composable
private fun HomeScreen(
    onQuickConversion: () -> Unit,
    onAdaptRecipe: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
) {
    ReceitaScreenBackground { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = ReceitaDimen.screenPadding,
                    top = insets.calculateTopPadding() + ReceitaDimen.homeTopInset,
                    end = ReceitaDimen.screenPadding,
                ),
        ) {
            ReceitaHomeHeader(onSettings = onSettings)
            ReceitaHomeTitle(
                title = stringResource(R.string.home_title),
                subtitle = stringResource(R.string.home_subtitle),
                modifier = Modifier.padding(top = ReceitaDimen.homeTitleTopPadding),
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    top = ReceitaDimen.homeListTopPadding,
                    bottom = insets.calculateBottomPadding() + ReceitaDimen.homeListBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(ReceitaDimen.homeListItemGap),
            ) {
                item(key = "quick", contentType = "action") {
                    ReceitaActionCard(
                        title = stringResource(R.string.home_quick_conversion_title),
                        subtitle = stringResource(R.string.home_quick_conversion_subtitle),
                        iconRes = R.drawable.ic_bottle,
                        onClick = onQuickConversion,
                    )
                }
                item(key = "recipe", contentType = "action") {
                    ReceitaActionCard(
                        title = stringResource(R.string.home_adapt_recipe_title),
                        subtitle = stringResource(R.string.home_adapt_recipe_subtitle),
                        iconRes = R.drawable.ic_list,
                        onClick = onAdaptRecipe,
                    )
                }
                item(key = "history-title", contentType = "section") {
                    ReceitaSectionHeader(
                        title = stringResource(R.string.home_recent_conversions_title),
                        actionLabel = stringResource(R.string.home_view_all),
                        onAction = onHistory,
                        modifier = Modifier.padding(top = ReceitaDimen.homeSectionTopPadding),
                    )
                }
                item(key = "history-empty", contentType = "empty") {
                    Text(
                        text = stringResource(R.string.home_recent_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = ReceitaTheme.colors.onSurfaceMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickConversionScreen(
    state: RecipeAiUiState,
    historyEntries: List<ConversionHistoryEntry>,
    onBack: () -> Unit,
    onHistory: () -> Unit,
    onInputChange: (String) -> Unit,
    onIngredientNameChange: (String) -> Unit,
    onQuickTargetChange: (QuickTargetOption) -> Unit,
    onQuickCustomTargetChange: (String) -> Unit,
    onConvert: () -> Unit,
) {
    var showQuantityDialog by remember { mutableStateOf(false) }
    var showIngredientDialog by remember { mutableStateOf(false) }
    var showTargetDialog by remember { mutableStateOf(false) }
    var showCustomTargetDialog by remember { mutableStateOf(false) }
    var showResultDialog by remember { mutableStateOf(false) }
    var waitingForQuickResult by remember { mutableStateOf(false) }

    LaunchedEffect(state.isLoading, state.adaptedRecipe, state.errorMessage) {
        if (waitingForQuickResult && !state.isLoading) {
            showResultDialog = state.errorMessage == null && state.adaptedRecipe != null
            waitingForQuickResult = false
        }
    }

    ReceitaScreenBackground { insets ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = ReceitaDimen.screenPadding,
                        top = insets.calculateTopPadding() + ReceitaDimen.homeTopInset,
                        end = ReceitaDimen.screenPadding,
                    ),
            ) {
                ScreenHeader(
                    title = stringResource(R.string.quick_title),
                    subtitle = stringResource(R.string.quick_subtitle),
                    onBack = onBack,
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(top = ReceitaDimen.homeListTopPadding),
                    verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.x3),
                ) {
                    QuickPhraseCard(
                        quantity = state.quickInput,
                        ingredient = state.quickIngredientName,
                        target = state.quickTargetOption.displayLabel(state.quickCustomTargetUnit),
                        onQuantityClick = { showQuantityDialog = true },
                        onIngredientClick = { showIngredientDialog = true },
                        onTargetClick = { showTargetDialog = true },
                    )

                    QuickHistorySection(
                        entries = historyEntries,
                        onViewAll = onHistory,
                    )
                    Spacer(modifier = Modifier.height(insets.calculateBottomPadding() + ReceitaDimen.homeListBottomPadding))
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = insets.calculateBottomPadding() + ReceitaSpacing.lg),
                    onClick = {
                        waitingForQuickResult = true
                        onConvert()
                    },
                    enabled = !state.isLoading,
                    shape = ReceitaRadius.control,
                    color = if (state.isLoading) MaterialTheme.colorScheme.surfaceVariant else ReceitaTheme.colors.accent,
                    contentColor = if (state.isLoading) ReceitaTheme.colors.onSurfaceMuted else ReceitaTheme.colors.onAccent,
                ) {
                    Text(
                        text = if (state.isLoading) {
                            stringResource(R.string.quick_action_converting)
                        } else {
                            stringResource(R.string.quick_action_convert)
                        },
                        modifier = Modifier.padding(vertical = ReceitaDimen.buttonVerticalPadding),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            if (state.isLoading) {
                QuickLoadingOverlay()
            }
        }
    }

    if (showQuantityDialog) {
        ReceitaTextEditDialog(
            title = stringResource(R.string.quick_quantity_title),
            label = stringResource(R.string.quick_quantity_hint),
            value = state.quickInput,
            onValueChange = onInputChange,
            onDismiss = { showQuantityDialog = false },
        )
    }

    if (showIngredientDialog) {
        ReceitaTextEditDialog(
            title = stringResource(R.string.quick_ingredient_title),
            label = stringResource(R.string.quick_ingredient_hint),
            value = state.quickIngredientName,
            onValueChange = onIngredientNameChange,
            onDismiss = { showIngredientDialog = false },
        )
    }

    if (showTargetDialog) {
        val options = QuickTargetOption.entries.map { option ->
            option to stringResource(option.optionLabelRes())
        }
        ReceitaSimpleChoiceDialog(
            title = stringResource(R.string.quick_target_title),
            options = options.map { it.second },
            selected = stringResource(state.quickTargetOption.optionLabelRes()),
            onSelect = { selected ->
                options.firstOrNull { it.second == selected }?.first?.let { option ->
                    onQuickTargetChange(option)
                    if (option == QuickTargetOption.Other) {
                        showCustomTargetDialog = true
                    }
                }
                showTargetDialog = false
            },
            onDismiss = { showTargetDialog = false },
        )
    }

    if (showCustomTargetDialog) {
        ReceitaTextEditDialog(
            title = stringResource(R.string.quick_custom_target_title),
            label = stringResource(R.string.quick_custom_target_hint),
            value = state.quickCustomTargetUnit,
            onValueChange = onQuickCustomTargetChange,
            onDismiss = { showCustomTargetDialog = false },
        )
    }

    if (showResultDialog) {
        state.adaptedRecipe?.let { recipe ->
            QuickResultDialog(
                recipe = recipe,
                onDismiss = { showResultDialog = false },
            )
        }
    }
}

@Composable
private fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
) {
    val colors = ReceitaTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(ReceitaDimen.headerActionSize)
                .clip(ReceitaRadius.pill)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar",
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = title,
            modifier = Modifier.padding(top = ReceitaSpacing.xl),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = colors.onSurfaceStrong,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                modifier = Modifier.padding(top = ReceitaSpacing.sm),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun QuickPhraseCard(
    quantity: String,
    ingredient: String,
    target: String,
    onQuantityClick: () -> Unit,
    onIngredientClick: () -> Unit,
    onTargetClick: () -> Unit,
) {
    ReceitaCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 24.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.xxs),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.Center,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                PhraseText(stringResource(R.string.quick_phrase_have))
                PhraseSlot(
                    text = quantity.ifBlank { stringResource(R.string.quick_placeholder_quantity) },
                    onClick = onQuantityClick,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.Center,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                PhraseText(stringResource(R.string.quick_phrase_of))
                PhraseSlot(
                    text = ingredient.ifBlank { stringResource(R.string.quick_placeholder_ingredient) },
                    onClick = onIngredientClick,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.Center,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                PhraseText(stringResource(R.string.quick_phrase_want))
                PhraseSlot(text = target, onClick = onTargetClick)
                PhraseText(".")
            }
        }
    }
}

@Composable
private fun PhraseText(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(end = ReceitaSpacing.sm),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
        color = ReceitaTheme.colors.onSurfaceStrong,
    )
}

@Composable
private fun PhraseSlot(text: String, onClick: () -> Unit) {
    val colors = ReceitaTheme.colors
    Surface(
        onClick = onClick,
        shape = ReceitaRadius.settingsIcon,
        color = colors.accentTint,
        contentColor = colors.accentInk,
    ) {
        Text(
            text = text,
            modifier = Modifier
                .widthIn(max = 260.dp)
                .drawBehind {
                    val stroke = 2.dp.toPx()
                    drawLine(
                        color = colors.accentSoft,
                        start = Offset(ReceitaSpacing.sm.toPx(), size.height - stroke / 2),
                        end = Offset(size.width - ReceitaSpacing.sm.toPx(), size.height - stroke / 2),
                        strokeWidth = stroke,
                    )
                }
                .padding(horizontal = ReceitaSpacing.lg, vertical = ReceitaSpacing.sm),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            softWrap = true,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun QuickLoadingOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.24f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = ReceitaRadius.dialog,
            color = MaterialTheme.colorScheme.surface,
            contentColor = ReceitaTheme.colors.accentInk,
            shadowElevation = ReceitaElevation.card,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = ReceitaSpacing.xl, vertical = ReceitaSpacing.lg),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.md),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(34.dp),
                    color = ReceitaTheme.colors.accent,
                    trackColor = ReceitaTheme.colors.accentTint,
                    strokeWidth = 4.dp,
                )
                Text(
                    text = stringResource(R.string.quick_action_converting),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = ReceitaTheme.colors.accentDeep,
                )
            }
        }
    }
}

@Composable
private fun QuickResultDialog(
    recipe: AdaptedRecipe,
    onDismiss: () -> Unit,
) {
    val firstItem = recipe.groups.firstOrNull()?.items?.firstOrNull()
    val result = firstItem?.let { item ->
        if (item.convertedQuantity != null && item.convertedUnit != null) {
            "${item.convertedQuantity.formatQuickAmount()} ${item.convertedUnit}"
        } else {
            item.name
        }
    }
    val title = stringResource(R.string.quick_result_title)
    val supporting = stringResource(R.string.quick_result_supporting)
    val emptyResult = stringResource(R.string.quick_result_empty)
    val originalLabel = stringResource(R.string.quick_result_original_label)
    val doneLabel = stringResource(R.string.quick_done)
    val normalizedSourceText = firstItem?.normalizedUnit?.let {
        stringResource(
            R.string.quick_result_from,
            firstItem.normalizedQuantity?.formatQuickAmount().orEmpty(),
            it,
        )
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ReceitaDimen.dialogHorizontalPadding),
            shape = ReceitaRadius.dialog,
            color = MaterialTheme.colorScheme.background,
            contentColor = ReceitaTheme.colors.onSurfaceStrong,
            shadowElevation = ReceitaElevation.dialog,
        ) {
            Column(
                modifier = Modifier.padding(ReceitaDimen.dialogPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .clip(ReceitaRadius.pill)
                        .background(ReceitaTheme.colors.accentTint),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_bottle),
                        contentDescription = null,
                        modifier = Modifier.size(54.dp),
                    )
                }

                Text(
                    text = title,
                    modifier = Modifier.padding(top = ReceitaSpacing.lg),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = ReceitaTheme.colors.onSurfaceStrong,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = supporting,
                    modifier = Modifier.padding(top = ReceitaSpacing.xxs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ReceitaTheme.colors.onSurfaceMuted,
                    textAlign = TextAlign.Center,
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = ReceitaSpacing.x3),
                    shape = ReceitaRadius.actionTile,
                    color = ReceitaTheme.colors.accentTint,
                    contentColor = ReceitaTheme.colors.accentInk,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.22f),
                                    radius = size.minDimension * 0.62f,
                                    center = Offset(size.width * 0.9f, size.height * 0.08f),
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.18f),
                                    radius = size.minDimension * 0.48f,
                                    center = Offset(size.width * 0.08f, size.height * 0.9f),
                                )
                            }
                            .padding(horizontal = ReceitaSpacing.x3, vertical = 22.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = result ?: emptyResult,
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = ReceitaTheme.colors.accentDeep,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                firstItem?.let { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = ReceitaSpacing.xl),
                        shape = ReceitaRadius.control,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        Row(
                            modifier = Modifier.padding(ReceitaSpacing.xl),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.lg),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(ReceitaRadius.settingsIcon)
                                    .background(ReceitaTheme.colors.accentTint),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_bottle),
                                    contentDescription = null,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = originalLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ReceitaTheme.colors.onSurfaceStrong,
                                )
                                Text(
                                    text = item.originalText,
                                    modifier = Modifier.padding(top = ReceitaSpacing.xxs),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ReceitaTheme.colors.onSurfaceMuted,
                                )
                                normalizedSourceText?.let {
                                    Text(
                                        text = it,
                                        modifier = Modifier.padding(top = ReceitaSpacing.xxs),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ReceitaTheme.colors.accentInk,
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = ReceitaSpacing.x3),
                    onClick = onDismiss,
                    shape = ReceitaRadius.control,
                    color = ReceitaTheme.colors.accent,
                    contentColor = ReceitaTheme.colors.onAccent,
                ) {
                    Text(
                        text = doneLabel,
                        modifier = Modifier.padding(vertical = ReceitaDimen.buttonVerticalPadding),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickHistorySection(
    entries: List<ConversionHistoryEntry>,
    onViewAll: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        ReceitaSectionHeader(
            title = stringResource(R.string.home_recent_conversions_title),
            actionLabel = stringResource(R.string.home_view_all),
            onAction = onViewAll,
        )
        if (entries.isEmpty()) {
            Text(
                text = stringResource(R.string.home_recent_empty),
                modifier = Modifier.padding(top = ReceitaSpacing.sm),
                style = MaterialTheme.typography.bodySmall,
                color = ReceitaTheme.colors.onSurfaceMuted,
            )
        } else {
            Column(
                modifier = Modifier.padding(top = ReceitaSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.lg),
            ) {
                entries.take(3).forEach { entry ->
                    QuickHistoryItem(entry = entry)
                }
            }
        }
    }
}

@Composable
private fun QuickHistoryItem(entry: ConversionHistoryEntry) {
    ReceitaCard(contentPadding = PaddingValues(ReceitaSpacing.xl)) {
        Column(verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.sm)) {
            Text(
                text = entry.inputText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = ReceitaTheme.colors.onSurfaceStrong,
                maxLines = 2,
            )
            Text(
                text = entry.resultText.historyResultPreview(),
                style = MaterialTheme.typography.bodySmall,
                color = ReceitaTheme.colors.onSurfaceMuted,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun ReceitaTextEditDialog(
    title: String,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding(),
            shape = ReceitaRadius.dialog,
            color = MaterialTheme.colorScheme.background,
            shadowElevation = ReceitaElevation.dialog,
        ) {
            Column(modifier = Modifier.padding(ReceitaDimen.dialogPadding)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = ReceitaTheme.colors.onSurfaceStrong,
                )
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = ReceitaSpacing.xl),
                    value = value,
                    onValueChange = onValueChange,
                    label = { Text(label) },
                    singleLine = true,
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = ReceitaSpacing.x3),
                    onClick = onDismiss,
                    shape = ReceitaRadius.control,
                    color = ReceitaTheme.colors.accent,
                    contentColor = ReceitaTheme.colors.onAccent,
                ) {
                    Text(
                        text = stringResource(R.string.quick_done),
                        modifier = Modifier.padding(vertical = ReceitaDimen.buttonVerticalPadding),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickTargetOption.displayLabel(customTargetUnit: String): String =
    if (this == QuickTargetOption.Other && customTargetUnit.isNotBlank()) {
        customTargetUnit.trim()
    } else {
        stringResource(optionLabelRes())
    }

@StringRes
private fun QuickTargetOption.optionLabelRes(): Int = when (this) {
    QuickTargetOption.Gram -> R.string.quick_unit_grams
    QuickTargetOption.Milliliter -> R.string.quick_unit_ml
    QuickTargetOption.Ounce -> R.string.quick_unit_ounces
    QuickTargetOption.FluidOunce -> R.string.quick_unit_fl_oz
    QuickTargetOption.Cup -> R.string.quick_unit_cups
    QuickTargetOption.Tablespoon -> R.string.quick_unit_tablespoons
    QuickTargetOption.Teaspoon -> R.string.quick_unit_teaspoons
    QuickTargetOption.Other -> R.string.quick_unit_other
}

@StringRes
private fun TargetPreset.measureProfileLabelRes(): Int = when (this) {
    TargetPreset.BrMetric -> R.string.profile_br_metric_label
    TargetPreset.EsMetric -> R.string.profile_es_metric_label
    TargetPreset.UsCulinary -> R.string.profile_us_culinary_label
    TargetPreset.Preserve -> R.string.profile_preserve_label
}

private fun Double.formatQuickAmount(): String =
    if (this % 1.0 == 0.0) toInt().toString() else toString().replace('.', ',')

private fun String.historyResultPreview(): String =
    lineSequence()
        .map { it.trim() }
        .firstOrNull { it.startsWith("-") }
        ?.removePrefix("-")
        ?.trim()
        ?: lineSequence()
            .map { it.trim() }
            .firstOrNull { line ->
                line.isNotBlank() &&
                    !line.startsWith("Destino:") &&
                    !line.equals("Modo de preparo", ignoreCase = true)
            }
        ?: this

private fun br.com.receitanamedida.core.ai.model.AdaptedIngredientItem.resultAmountText(): String =
    run {
        val prefix = if (approximate && (convertedQuantity != null || normalizedQuantity != null)) "~" else ""
        when {
            convertedQuantity != null && convertedUnit != null -> "$prefix${convertedQuantity.formatAmount()} $convertedUnit"
            normalizedQuantity != null && normalizedUnit != null -> "$prefix${normalizedQuantity.formatAmount()} $normalizedUnit"
            normalizedQuantity != null -> "$prefix${normalizedQuantity.formatAmount()}"
            else -> "-"
        }
    }
private fun String.recipeSteps(): List<String> =
    lineSequence()
        .map { it.trim().trimStart('-', '*', ' ') }
        .map { line -> line.replace(Regex("^\\d+[.)]\\s*"), "") }
        .filter { it.isNotBlank() }
        .toList()
        .ifEmpty { listOf(trim()) }

private fun shareAdaptedRecipe(
    context: android.content.Context,
    recipe: AdaptedRecipe,
    titleFallback: String,
    ingredientsTitle: String,
    preparationTitle: String,
    originalMeasureLabel: String,
    chooserTitle: String,
) {
    val title = recipe.title?.takeIf { it.isNotBlank() } ?: titleFallback
    val plainText = recipe.toSharePlainText(
        title = title,
        ingredientsTitle = ingredientsTitle,
        preparationTitle = preparationTitle,
        originalMeasureLabel = originalMeasureLabel,
    )
    val htmlText = recipe.toShareHtmlText(
        title = title,
        ingredientsTitle = ingredientsTitle,
        preparationTitle = preparationTitle,
        originalMeasureLabel = originalMeasureLabel,
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/html"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, plainText)
        putExtra(Intent.EXTRA_HTML_TEXT, htmlText)
    }
    val chooser = Intent.createChooser(intent, chooserTitle).apply {
        if (context !is Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    context.startActivity(chooser)
}

private fun AdaptedRecipe.toSharePlainText(
    title: String,
    ingredientsTitle: String,
    preparationTitle: String,
    originalMeasureLabel: String,
): String =
    buildString {
        appendLine("*$title*")
        appendLine()
        appendLine("*$ingredientsTitle*")
        groups.forEach { group ->
            if (groups.size > 1) {
                appendLine()
                appendLine(group.name)
            }
            group.items.forEach { item ->
                appendLine("- ${item.resultAmountText()} ${item.name}")
                appendLine("  $originalMeasureLabel: ${item.originalText}")
            }
        }
        preparation?.adaptedText?.takeIf { it.isNotBlank() }?.let { preparation ->
            appendLine()
            appendLine("*$preparationTitle*")
            preparation.recipeSteps().forEachIndexed { index, step ->
                appendLine("${index + 1}. $step")
            }
        }
    }.trim()

private fun AdaptedRecipe.toShareHtmlText(
    title: String,
    ingredientsTitle: String,
    preparationTitle: String,
    originalMeasureLabel: String,
): String =
    buildString {
        append("<h1>${title.htmlEscaped()}</h1>")
        append("<h2>${ingredientsTitle.htmlEscaped()}</h2>")
        groups.forEach { group ->
            if (groups.size > 1) {
                append("<h3>${group.name.htmlEscaped()}</h3>")
            }
            append("<ul>")
            group.items.forEach { item ->
                append("<li>")
                append("<strong>${item.resultAmountText().htmlEscaped()}</strong> ")
                append(item.name.htmlEscaped())
                append("<br><small>${originalMeasureLabel.htmlEscaped()}: ${item.originalText.htmlEscaped()}</small>")
                append("</li>")
            }
            append("</ul>")
        }
        preparation?.adaptedText?.takeIf { it.isNotBlank() }?.let { preparation ->
            append("<h2>${preparationTitle.htmlEscaped()}</h2>")
            append("<ol>")
            preparation.recipeSteps().forEach { step ->
                append("<li>${step.htmlEscaped()}</li>")
            }
            append("</ol>")
        }
    }

private fun String.htmlEscaped(): String =
    replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")

@Composable
private fun AdaptRecipeScreen(
    state: RecipeAiUiState,
    onBack: () -> Unit,
    onInputChange: (String) -> Unit,
    onTargetChange: (TargetPreset) -> Unit,
    onUseKitchenScaleChange: (Boolean) -> Unit,
    onAdapt: () -> Unit,
    onOpenResult: () -> Unit,
) {
    var showProfileDialog by remember { mutableStateOf(false) }
    var waitingForAdaptedRecipe by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current

    LaunchedEffect(state.isLoading, state.adaptedRecipe, state.errorMessage) {
        if (waitingForAdaptedRecipe && !state.isLoading) {
            if (state.errorMessage == null && state.adaptedRecipe != null) {
                onOpenResult()
            }
            waitingForAdaptedRecipe = false
        }
    }

    ReceitaScreenBackground { insets ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = ReceitaDimen.screenPadding,
                        top = insets.calculateTopPadding() + ReceitaDimen.homeTopInset,
                        end = ReceitaDimen.screenPadding,
                    ),
            ) {
                ScreenHeader(
                    title = stringResource(R.string.adapt_recipe_title),
                    subtitle = stringResource(R.string.adapt_recipe_subtitle),
                    onBack = onBack,
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(top = ReceitaDimen.homeListTopPadding),
                    verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.x3),
                ) {
                    RecipeInputEditor(
                        text = state.recipeInput,
                        onTextChange = onInputChange,
                        onPaste = {
                            clipboardManager.getText()?.text?.takeIf { it.isNotBlank() }?.let(onInputChange)
                        },
                        onClear = { onInputChange("") },
                    )
                    ReceitaSettingsSection(
                        title = stringResource(R.string.adapt_profile_title),
                    ) {
                        ReceitaSettingsItem(
                            title = stringResource(state.targetPreset.measureProfileLabelRes()),
                            icon = ReceitaSettingsIcons.measureProfile,
                            onClick = { showProfileDialog = true },
                        )
                        if (state.targetPreset.supportsKitchenScale) {
                            ReceitaSettingsListScope.Divider()
                            ReceitaSettingsSwitchItem(
                                title = stringResource(R.string.settings_kitchen_scale),
                                supporting = stringResource(R.string.settings_kitchen_scale_supporting),
                                checked = state.useKitchenScale,
                                icon = ReceitaSettingsIcons.scale,
                                onCheckedChange = onUseKitchenScaleChange,
                            )
                        }
                    }

                    state.errorMessage?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    Spacer(modifier = Modifier.height(insets.calculateBottomPadding() + ReceitaDimen.homeListBottomPadding))
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = insets.calculateBottomPadding() + ReceitaSpacing.lg),
                    onClick = {
                        waitingForAdaptedRecipe = true
                        onAdapt()
                    },
                    enabled = !state.isLoading,
                    shape = ReceitaRadius.control,
                    color = if (state.isLoading) MaterialTheme.colorScheme.surfaceVariant else ReceitaTheme.colors.accent,
                    contentColor = if (state.isLoading) ReceitaTheme.colors.onSurfaceMuted else ReceitaTheme.colors.onAccent,
                ) {
                    Text(
                        text = if (state.isLoading) {
                            stringResource(R.string.adapt_action_loading)
                        } else {
                            stringResource(R.string.adapt_action)
                        },
                        modifier = Modifier.padding(vertical = ReceitaDimen.buttonVerticalPadding),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            if (state.isLoading) {
                AdaptLoadingOverlay()
            }
        }
    }

    if (showProfileDialog) {
        ReceitaTargetPresetDialog(
            selected = state.targetPreset,
            onSelect = {
                onTargetChange(it)
                showProfileDialog = false
            },
            onDismiss = { showProfileDialog = false },
        )
    }

}

@Composable
private fun RecipeInputEditor(
    text: String,
    onTextChange: (String) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
) {
    ReceitaCard(contentPadding = PaddingValues(horizontal = ReceitaSpacing.lg, vertical = ReceitaSpacing.lg)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = text,
                onValueChange = onTextChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.adapt_recipe_input_placeholder),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.36f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                minLines = 10,
                maxLines = Int.MAX_VALUE,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = ReceitaSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RecipeEditorAction(
                    text = stringResource(R.string.adapt_paste),
                    onClick = onPaste,
                )
                RecipeEditorAction(
                    text = stringResource(R.string.adapt_clear),
                    onClick = onClear,
                )
            }
        }
    }
}

@Composable
private fun RecipeEditorAction(
    text: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = ReceitaRadius.control,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = ReceitaTheme.colors.onSurfaceStrong,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = ReceitaSpacing.lg, vertical = ReceitaSpacing.sm),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun AdaptLoadingOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.24f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = ReceitaRadius.dialog,
            color = MaterialTheme.colorScheme.surface,
            contentColor = ReceitaTheme.colors.accentInk,
            shadowElevation = ReceitaElevation.card,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = ReceitaSpacing.xl, vertical = ReceitaSpacing.lg),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.md),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(34.dp),
                    color = ReceitaTheme.colors.accent,
                    trackColor = ReceitaTheme.colors.accentTint,
                    strokeWidth = 4.dp,
                )
                Text(
                    text = stringResource(R.string.adapt_action_loading),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = ReceitaTheme.colors.accentDeep,
                )
            }
        }
    }
}

@Composable
private fun AdaptedRecipeScreen(
    state: RecipeAiUiState,
    onSave: (String) -> Unit,
    onScaleChange: (Double) -> Unit,
    onBack: () -> Unit,
    onDone: () -> Unit,
) {
    val recipe = state.adaptedRecipe
    val context = LocalContext.current
    var showSaveDialog by remember { mutableStateOf(false) }
    ReceitaScreenBackground { insets ->
        if (recipe == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = ReceitaDimen.screenPadding,
                        top = insets.calculateTopPadding() + ReceitaDimen.homeTopInset,
                        end = ReceitaDimen.screenPadding,
                    ),
            ) {
                ScreenHeader(
                    title = stringResource(R.string.result_empty_title),
                    subtitle = stringResource(R.string.result_empty_subtitle),
                    onBack = onBack,
                )
            }
            return@ReceitaScreenBackground
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = ReceitaDimen.screenPadding,
                    top = insets.calculateTopPadding() + ReceitaDimen.homeTopInset,
                    end = ReceitaDimen.screenPadding,
                ),
        ) {
            AdaptedRecipeHeader(
                recipe = recipe,
                targetPreset = state.targetPreset,
                onBack = onBack,
                onShare = {
                    shareAdaptedRecipe(
                        context = context,
                        recipe = recipe,
                        titleFallback = context.getString(R.string.result_untitled_recipe),
                        ingredientsTitle = context.getString(R.string.result_ingredients_title),
                        preparationTitle = context.getString(R.string.result_preparation_title),
                        originalMeasureLabel = context.getString(R.string.result_share_original_measure_label),
                        chooserTitle = context.getString(R.string.result_share_chooser_title),
                    )
                },
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = ReceitaSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.x3),
            ) {
                RecipeScaleSelector(
                    selected = state.scaleFactor,
                    onScaleChange = onScaleChange,
                )

                RecipeIngredientsBlock(recipe = recipe)

                recipe.preparation?.adaptedText?.takeIf { it.isNotBlank() }?.let { preparation ->
                    RecipePreparationBlock(text = preparation)
                    RecipeKeptNote()
                }

                Spacer(modifier = Modifier.height(insets.calculateBottomPadding() + ReceitaDimen.homeListBottomPadding))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = insets.calculateBottomPadding() + ReceitaSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.md),
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (!state.currentRecipeSaved) {
                            showSaveDialog = true
                        }
                    },
                    shape = ReceitaRadius.control,
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = ReceitaTheme.colors.accentInk,
                    shadowElevation = ReceitaElevation.none,
                ) {
                    Text(
                        text = stringResource(
                            if (state.currentRecipeSaved) R.string.result_saved else R.string.result_save,
                        ),
                        modifier = Modifier.padding(vertical = ReceitaDimen.buttonVerticalPadding),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    onClick = onDone,
                    shape = ReceitaRadius.control,
                    color = ReceitaTheme.colors.accent,
                    contentColor = ReceitaTheme.colors.onAccent,
                ) {
                    Text(
                        text = stringResource(R.string.result_done),
                        modifier = Modifier.padding(vertical = ReceitaDimen.buttonVerticalPadding),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        if (showSaveDialog) {
            SaveRecipeDialog(
                initialTitle = recipe.title ?: stringResource(R.string.result_untitled_recipe),
                onConfirm = { title ->
                    onSave(title)
                    showSaveDialog = false
                },
                onDismiss = { showSaveDialog = false },
            )
        }
    }
}

@Composable
private fun SaveRecipeDialog(
    initialTitle: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ReceitaDimen.dialogHorizontalPadding),
            shape = ReceitaRadius.dialog,
            color = MaterialTheme.colorScheme.background,
            shadowElevation = ReceitaElevation.dialog,
        ) {
            Column(modifier = Modifier.padding(ReceitaDimen.dialogPadding)) {
                Text(
                    text = stringResource(R.string.result_save_dialog_title),
                    modifier = Modifier.padding(start = ReceitaSpacing.xxs),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.result_save_dialog_message),
                    modifier = Modifier.padding(top = ReceitaSpacing.md, start = ReceitaSpacing.xxs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ReceitaTheme.colors.onSurfaceMuted,
                )
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = ReceitaSpacing.xl),
                    value = title,
                    onValueChange = { title = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.result_save_dialog_field_label)) },
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = ReceitaSpacing.x3),
                    horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.lg),
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss,
                        shape = ReceitaRadius.control,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = ReceitaDimen.buttonVerticalPadding),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.dialog_cancel),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        onClick = { onConfirm(title) },
                        shape = ReceitaRadius.control,
                        color = ReceitaTheme.colors.accent,
                        contentColor = ReceitaTheme.colors.onAccent,
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = ReceitaDimen.buttonVerticalPadding),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.result_save),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdaptedRecipeHeader(
    recipe: AdaptedRecipe,
    targetPreset: TargetPreset,
    onBack: () -> Unit,
    onShare: () -> Unit,
) {
    val ingredientCount = recipe.groups.sumOf { it.items.size }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(ReceitaDimen.headerActionSize)
                    .clip(ReceitaRadius.pill)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.result_back_content_description),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
                onClick = onShare,
                modifier = Modifier
                    .size(ReceitaDimen.headerActionSize)
                    .clip(ReceitaRadius.pill)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Icon(
                    Icons.Filled.Share,
                    contentDescription = stringResource(R.string.result_share_content_description),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Text(
            text = recipe.title ?: stringResource(R.string.result_untitled_recipe),
            modifier = Modifier.padding(top = ReceitaSpacing.xl),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = ReceitaTheme.colors.onSurfaceStrong,
        )
        Row(
            modifier = Modifier.padding(top = ReceitaSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ResultMetaText(text = stringResource(R.string.result_ingredient_count, ingredientCount))
            ResultMetaDot()
            ResultMetaText(text = stringResource(targetPreset.measureProfileLabelRes()))
        }
    }
}

@Composable
private fun ResultMetaText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.SemiBold,
        color = ReceitaTheme.colors.onSurfaceMuted,
    )
}

@Composable
private fun ResultMetaDot() {
    Box(
        modifier = Modifier
            .size(4.dp)
            .clip(ReceitaRadius.pill)
            .background(MaterialTheme.colorScheme.outline),
    )
}

@Composable
private fun RecipeScaleSelector(
    selected: Double,
    onScaleChange: (Double) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = ReceitaSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.sm),
    ) {
        Text(
            text = stringResource(R.string.result_scale_title),
            modifier = Modifier.padding(start = ReceitaSpacing.xxs),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = ReceitaTheme.colors.onSurfaceMuted,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.sm)) {
            listOf(
                R.string.result_scale_half to 0.5,
                R.string.result_scale_one to 1.0,
                R.string.result_scale_one_half to 1.5,
                R.string.result_scale_two to 2.0,
            ).forEach { (labelRes, value) ->
                Surface(
                    modifier = Modifier.weight(1f),
                    onClick = { onScaleChange(value) },
                    shape = ReceitaRadius.pill,
                    color = if (selected == value) ReceitaTheme.colors.accent else MaterialTheme.colorScheme.surface,
                    contentColor = if (selected == value) ReceitaTheme.colors.onAccent else ReceitaTheme.colors.onSurfaceStrong,
                    shadowElevation = ReceitaElevation.none,
                ) {
                    Text(
                        text = stringResource(labelRes),
                        modifier = Modifier.padding(vertical = ReceitaSpacing.lg),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecipeIngredientsBlock(recipe: AdaptedRecipe) {
    Column(verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.md)) {
        Text(
            text = stringResource(R.string.result_ingredients_title),
            modifier = Modifier.padding(start = ReceitaSpacing.xxs),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = ReceitaTheme.colors.onSurfaceStrong,
        )
        ReceitaCard(contentPadding = PaddingValues(horizontal = ReceitaSpacing.xl, vertical = 0.dp)) {
            Column(modifier = Modifier.fillMaxWidth()) {
                recipe.groups.forEachIndexed { groupIndex, group ->
                    if (recipe.groups.size > 1) {
                        Text(
                            text = group.name,
                            modifier = Modifier.padding(top = ReceitaSpacing.xl, bottom = ReceitaSpacing.sm),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = ReceitaTheme.colors.onSurfaceMuted,
                        )
                    }
                    group.items.forEachIndexed { index, item ->
                        RecipeIngredientRow(item = item)
                        if (groupIndex != recipe.groups.lastIndex || index != group.items.lastIndex) {
                            androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeIngredientRow(item: br.com.receitanamedida.core.ai.model.AdaptedIngredientItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = ReceitaSpacing.xl),
        horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.lg),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = item.resultAmountText(),
            modifier = Modifier.width(86.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = ReceitaTheme.colors.accentDeep,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = ReceitaTheme.colors.onSurfaceStrong,
            )
            Text(
                text = stringResource(R.string.result_original_measure, item.originalText),
                modifier = Modifier.padding(top = ReceitaSpacing.xxs),
                style = MaterialTheme.typography.bodySmall,
                color = ReceitaTheme.colors.onSurfaceMuted,
            )
        }
    }
}

@Composable
private fun RecipePreparationBlock(text: String) {
    val steps = text.recipeSteps()
    Column(verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.md)) {
        Text(
            text = stringResource(R.string.result_preparation_title),
            modifier = Modifier.padding(start = ReceitaSpacing.xxs),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = ReceitaTheme.colors.onSurfaceStrong,
        )
        ReceitaCard(contentPadding = PaddingValues(horizontal = ReceitaSpacing.xl, vertical = 0.dp)) {
            Column(modifier = Modifier.fillMaxWidth()) {
                steps.forEachIndexed { index, step ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = ReceitaSpacing.xl),
                        horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.lg),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(ReceitaRadius.pill)
                                .background(ReceitaTheme.colors.accentTint),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = (index + 1).toString(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = ReceitaTheme.colors.accentInk,
                            )
                        }
                        Text(
                            text = step,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight,
                        )
                    }
                    if (index != steps.lastIndex) {
                        androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeKeptNote() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = ReceitaRadius.control,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = ReceitaTheme.colors.onSurfaceMuted,
    ) {
        Text(
            text = stringResource(R.string.result_preparation_note),
            modifier = Modifier.padding(ReceitaSpacing.xl),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun TargetPresetSelector(
    title: String,
    selected: TargetPreset,
    onTargetChange: (TargetPreset) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TargetPreset.entries.forEach { option ->
                Card(onClick = { onTargetChange(option) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (option == selected) "* ${option.label}" else option.label,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = option.description,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TargetPreferenceSummary(
    title: String,
    selected: TargetPreset,
    onToggle: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Card(onClick = onToggle) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(selected.label, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = selected.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
                Text("Tocar para alterar somente esta receita", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun QuickTargetSelector(
    selected: QuickTargetOption,
    onTargetChange: (QuickTargetOption) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Converter para", style = MaterialTheme.typography.titleSmall)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickTargetOption.entries.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { option ->
                        AssistChip(
                            onClick = { onTargetChange(option) },
                            label = { Text(option.label) },
                            leadingIcon = if (option == selected) {
                                { Text("*") }
                            } else {
                                null
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiStatus(
    state: RecipeAiUiState,
    onOpenResult: () -> Unit,
) {
    if (state.isLoading) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator()
            Text("Adaptando receita...")
        }
    }
    state.errorMessage?.let {
        Text(it, color = MaterialTheme.colorScheme.error)
    }
    if (state.adaptedRecipe != null && !state.isLoading) {
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onOpenResult,
        ) {
            Text("Abrir receita adaptada")
        }
    }
}

@Composable
private fun RecipeResult(recipe: AdaptedRecipe) {
    recipe.groups.forEach { group ->
        ResultCard(
            title = group.name,
            lines = group.items.map { item ->
                buildString {
                    if (item.approximate) append("~")
                    if (item.convertedQuantity != null && item.convertedUnit != null) {
                        append(item.convertedQuantity.formatAmount())
                        append(' ')
                        append(item.convertedUnit)
                        append(" de ")
                    }
                    append(item.name)
                }
            },
            footer = null,
        )
    }
}

@Composable
private fun ScaleControls(
    selected: Double,
    onScaleChange: (Double) -> Unit,
) {
    Text("Ajustar quantidade", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            "0,5x" to 0.5,
            "1x" to 1.0,
            "1,5x" to 1.5,
            "2x" to 2.0,
        ).forEach { (label, value) ->
            AssistChip(
                onClick = { onScaleChange(value) },
                label = { Text(label) },
                leadingIcon = if (selected == value) {
                    { Text("*") }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun ResultCard(
    title: String,
    lines: List<String>,
    footer: String?,
) {
    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            lines.forEach { line ->
                Text(line)
            }
            footer?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    state: RecipeAiUiState,
    historyCount: Int,
    onBack: () -> Unit,
    onTargetChange: (TargetPreset) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (String) -> Unit,
    onUseKitchenScaleChange: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
) {
    var showThemeDialog by remember { mutableStateOf(false) }
    var showTargetDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    val languageOptions = listOf("Português" to "pt-BR", "English" to "en", "Español" to "es")
    val languageValue = languageOptions.firstOrNull { it.second == state.languageTag }?.first
        ?: stringResource(R.string.settings_language_value)

    ReceitaScreenBackground { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = ReceitaDimen.screenPadding,
                    top = insets.calculateTopPadding() + ReceitaDimen.homeTopInset,
                    end = ReceitaDimen.screenPadding,
                )
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(ReceitaDimen.homeSectionTopPadding),
        ) {
            SettingsHeader(onBack = onBack)

            ReceitaSettingsSection(
                title = stringResource(R.string.settings_section_measure_preferences),
                modifier = Modifier.padding(top = ReceitaDimen.homeListTopPadding),
                framed = false,
            ) {
                ReceitaMeasurementProfileCard(
                    preset = state.targetPreset,
                    onClick = { showTargetDialog = true },
                )
                if (state.targetPreset.supportsKitchenScale) {
                    Spacer(modifier = Modifier.height(ReceitaSpacing.lg))
                    ReceitaSettingsListScope.List {
                        ReceitaSettingsSwitchItem(
                            title = stringResource(R.string.settings_kitchen_scale),
                            supporting = stringResource(R.string.settings_kitchen_scale_supporting),
                            checked = state.useKitchenScale,
                            icon = ReceitaSettingsIcons.scale,
                            onCheckedChange = onUseKitchenScaleChange,
                        )
                    }
                }
            }

            ReceitaSettingsSection(
                title = stringResource(R.string.settings_section_language_measures),
                modifier = Modifier.padding(top = ReceitaDimen.homeSectionTopPadding),
            ) {
                ReceitaSettingsItem(
                    title = stringResource(R.string.settings_language),
                    value = languageValue,
                    icon = ReceitaSettingsIcons.language,
                    onClick = { showLanguageDialog = true },
                )
                Divider()
                ReceitaSettingsItem(
                    title = stringResource(R.string.settings_theme),
                    value = stringResource(state.themeMode.labelRes()),
                    icon = ReceitaSettingsIcons.theme,
                    onClick = { showThemeDialog = true },
                )
            }

            ReceitaSettingsSection(
                title = stringResource(R.string.settings_section_local_data),
                modifier = Modifier.padding(top = ReceitaDimen.homeSectionTopPadding),
            ) {
                ReceitaSettingsItem(
                    title = stringResource(R.string.settings_history),
                    supporting = stringResource(R.string.settings_history_supporting),
                    value = historyCount.toString(),
                    icon = ReceitaSettingsIcons.history,
                    onClick = {},
                )
                Divider()
                ReceitaSettingsItem(
                    title = stringResource(R.string.settings_clear_history),
                    icon = ReceitaSettingsIcons.clear,
                    destructive = true,
                    chevron = false,
                    onClick = { showClearHistoryDialog = true },
                )
            }

            ReceitaSettingsSection(
                title = stringResource(R.string.settings_section_about),
                modifier = Modifier.padding(top = ReceitaDimen.homeSectionTopPadding),
            ) {
                ReceitaSettingsItem(
                    title = stringResource(R.string.settings_version),
                    value = BuildConfig.VERSION_NAME,
                    chevron = false,
                )
                Divider()
                ReceitaSettingsItem(
                    title = stringResource(R.string.settings_local_data_title),
                    supporting = stringResource(R.string.settings_local_data_supporting),
                    icon = ReceitaSettingsIcons.info,
                    chevron = false,
                )
            }
            Spacer(modifier = Modifier.height(insets.calculateBottomPadding() + ReceitaDimen.homeListBottomPadding))
        }
    }

    if (showThemeDialog) {
        ReceitaThemePickerDialog(
            selected = state.themeMode,
            onSelect = { mode ->
                onThemeChange(mode)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false },
        )
    }

    if (showTargetDialog) {
        ReceitaTargetPresetDialog(
            selected = state.targetPreset,
            onSelect = { target ->
                onTargetChange(target)
                showTargetDialog = false
            },
            onDismiss = { showTargetDialog = false },
        )
    }

    if (showLanguageDialog) {
        ReceitaSimpleChoiceDialog(
            title = stringResource(R.string.settings_language),
            options = languageOptions.map { it.first },
            selected = languageValue,
            onSelect = { selected ->
                languageOptions.firstOrNull { it.first == selected }?.let { onLanguageChange(it.second) }
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false },
        )
    }

    if (showClearHistoryDialog) {
        ReceitaConfirmDialog(
            title = stringResource(R.string.clear_history_confirm_title),
            message = stringResource(R.string.clear_history_confirm_message),
            confirmLabel = stringResource(R.string.clear_history_confirm_action),
            onConfirm = {
                onClearHistory()
                showClearHistoryDialog = false
            },
            onDismiss = { showClearHistoryDialog = false },
        )
    }
}

@Composable
private fun SettingsHeader(onBack: () -> Unit) {
    val colors = ReceitaTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(ReceitaDimen.headerActionSize)
                .clip(ReceitaRadius.pill)
                .background(colors.accentTint),
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar",
                tint = colors.accentInk,
            )
        }
        Text(
            text = stringResource(R.string.settings_title),
            modifier = Modifier.padding(start = ReceitaSpacing.lg),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = colors.onSurfaceStrong,
        )
    }
}

@Composable
private fun HistoryScreen(
    padding: PaddingValues,
    state: HistoryUiState,
    onClear: () -> Unit,
) {
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.entries.isEmpty()) {
            Text("Nenhum historico salvo ainda.")
            return@Column
        }
        TextButton(onClick = { showClearHistoryDialog = true }) {
            Text("Limpar historico")
        }
        state.entries.forEach { entry ->
            HistoryEntryCard(entry = entry)
        }
    }

    if (showClearHistoryDialog) {
        ReceitaConfirmDialog(
            title = stringResource(R.string.clear_history_confirm_title),
            message = stringResource(R.string.clear_history_confirm_message),
            confirmLabel = stringResource(R.string.clear_history_confirm_action),
            onConfirm = {
                onClear()
                showClearHistoryDialog = false
            },
            onDismiss = { showClearHistoryDialog = false },
        )
    }
}

@Composable
private fun HistoryEntryCard(entry: ConversionHistoryEntry) {
    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(entry.inputText, style = MaterialTheme.typography.titleMedium)
            Text(
                text = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(entry.createdAtEpochMillis)),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            Text(entry.resultText)
            Text(
                text = buildString {
                    append("Schema ")
                    append(entry.schemaVersion)
                    if (entry.hasApproximation) append(" - contem aproximacao")
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

private fun Double.formatAmount(): String =
    if (this % 1.0 == 0.0) toInt().toString() else toString().replace('.', ',')

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    ReceitaNaMedidaTheme {
        HomeScreen(
            onQuickConversion = {},
            onAdaptRecipe = {},
            onHistory = {},
            onSettings = {},
        )
    }
}
