package br.com.receitanamedida

import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.LocaleList
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.receitanamedida.core.ai.model.AdaptedRecipe
import br.com.receitanamedida.core.ai.model.QuickTargetOption
import br.com.receitanamedida.core.ai.model.TargetPreset
import br.com.receitanamedida.core.domain.model.ThemeMode
import br.com.receitanamedida.core.designsystem.ReceitaActionCard
import br.com.receitanamedida.core.designsystem.ReceitaConfirmDialog
import br.com.receitanamedida.core.designsystem.ReceitaDimen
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
                        if (screen != AppScreen.Home && screen != AppScreen.KitchenSetup && screen != AppScreen.Settings) {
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
                            padding = padding,
                            state = state,
                            onInputChange = viewModel::updateQuickInput,
                            onIngredientNameChange = viewModel::updateQuickIngredientName,
                            onTargetChange = viewModel::updateTarget,
                            onQuickTargetChange = viewModel::updateQuickTarget,
                            onConvert = viewModel::adaptQuickInput,
                            onOpenResult = { screen = AppScreen.AdaptedRecipe },
                        )

                        AppScreen.AdaptRecipe -> AdaptRecipeScreen(
                            padding = padding,
                            state = state,
                            onInputChange = viewModel::updateRecipeInput,
                            onTargetChange = viewModel::updateTarget,
                            onAdapt = viewModel::adaptRecipeInput,
                            onOpenResult = { screen = AppScreen.AdaptedRecipe },
                        )

                        AppScreen.AdaptedRecipe -> AdaptedRecipeScreen(
                            padding = padding,
                            state = state,
                            onScaleChange = viewModel::updateScaleFactor,
                            onEdit = { screen = AppScreen.AdaptRecipe },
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
    padding: PaddingValues,
    state: RecipeAiUiState,
    onInputChange: (String) -> Unit,
    onIngredientNameChange: (String) -> Unit,
    onTargetChange: (TargetPreset) -> Unit,
    onQuickTargetChange: (QuickTargetOption) -> Unit,
    onConvert: () -> Unit,
    onOpenResult: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.quickIngredientName,
            onValueChange = onIngredientNameChange,
            label = { Text("Ingrediente, sem quantidade") },
            singleLine = true,
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.quickInput,
            onValueChange = onInputChange,
            label = { Text("Quantidade e medida, sem ingrediente") },
            singleLine = true,
        )
        QuickTargetSelector(
            selected = state.quickTargetOption,
            onTargetChange = onQuickTargetChange,
        )
        TargetPresetSelector(
            title = "Minha preferencia",
            selected = state.targetPreset,
            onTargetChange = onTargetChange,
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onConvert,
            enabled = !state.isLoading,
        ) {
            Text("Converter com IA")
        }
        AiStatus(state = state, onOpenResult = onOpenResult)
    }
}

@Composable
private fun AdaptRecipeScreen(
    padding: PaddingValues,
    state: RecipeAiUiState,
    onInputChange: (String) -> Unit,
    onTargetChange: (TargetPreset) -> Unit,
    onAdapt: () -> Unit,
    onOpenResult: () -> Unit,
) {
    var showTargetOptions by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.recipeInput,
            onValueChange = onInputChange,
            label = { Text("Digite ou cole sua receita") },
            minLines = 8,
        )
        TargetPreferenceSummary(
            title = "Preferencia aplicada",
            selected = state.targetPreset,
            onToggle = { showTargetOptions = !showTargetOptions },
        )
        if (showTargetOptions) {
            TargetPresetSelector(
                title = "Escolha outro tipo de adaptacao",
                selected = state.targetPreset,
                onTargetChange = {
                    onTargetChange(it)
                    showTargetOptions = false
                },
            )
        }
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onAdapt,
            enabled = !state.isLoading,
        ) {
            Text("Adaptar com IA")
        }
        AiStatus(state = state, onOpenResult = onOpenResult)
    }
}

@Composable
private fun AdaptedRecipeScreen(
    padding: PaddingValues,
    state: RecipeAiUiState,
    onScaleChange: (Double) -> Unit,
    onEdit: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val recipe = state.adaptedRecipe
        if (recipe == null) {
            Text("Nenhuma receita adaptada ainda.")
            TextButton(onClick = onEdit) {
                Text("Adaptar uma receita")
            }
            return@Column
        }

        recipe.title?.let {
            Text(it, style = MaterialTheme.typography.headlineSmall)
        }
        Text("Convertida para ${state.targetPreset.label}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        RecipeResult(recipe)
        ScaleControls(
            selected = state.scaleFactor,
            onScaleChange = onScaleChange,
        )
        recipe.preparation?.adaptedText?.let {
            Text("Modo de preparo", style = MaterialTheme.typography.titleMedium)
            Text(text = it, style = MaterialTheme.typography.bodyLarge)
        }
        TextButton(onClick = onEdit) {
            Text("Editar entrada")
        }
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
                    if (item.approximate) append("aprox. ")
                    if (item.convertedQuantity != null && item.convertedUnit != null) {
                        append(item.convertedQuantity.formatAmount())
                        append(' ')
                        append(item.convertedUnit)
                        append(" de ")
                    }
                    append(item.name)
                    if (item.reviewReason != null) {
                        append(" - revisar: ")
                        append(item.reviewReason)
                    }
                }
            },
            footer = if (recipe.reviewRequired) "Ha itens para revisar." else "Resposta validada pelo schema ${recipe.schemaVersion}.",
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
    footer: String,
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
            Text(
                text = footer,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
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
