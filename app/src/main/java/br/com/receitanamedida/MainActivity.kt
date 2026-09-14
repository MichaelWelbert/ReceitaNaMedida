package br.com.receitanamedida

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.receitanamedida.core.ai.model.AdaptedRecipe
import br.com.receitanamedida.core.ai.model.QuickTargetOption
import br.com.receitanamedida.core.ai.model.TargetPreset
import br.com.receitanamedida.core.designsystem.ReceitaDimen
import br.com.receitanamedida.core.designsystem.ReceitaNaMedidaTheme
import br.com.receitanamedida.core.designsystem.ReceitaTheme
import br.com.receitanamedida.core.domain.model.ConversionHistoryEntry
import br.com.receitanamedida.feature.history.HistoryUiState
import br.com.receitanamedida.feature.history.HistoryViewModel
import br.com.receitanamedida.feature.recipeai.RecipeAiUiState
import br.com.receitanamedida.feature.recipeai.RecipeAiViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.text.DateFormat
import java.util.Date

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ReceitaNaMedidaApp()
        }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReceitaNaMedidaApp(
    viewModel: RecipeAiViewModel = hiltViewModel(),
    historyViewModel: HistoryViewModel = hiltViewModel(),
) {
    var screen by remember { mutableStateOf(AppScreen.KitchenSetup) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val historyState by historyViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.preferencesLoaded, state.kitchenSetupCompleted) {
        if (state.preferencesLoaded && state.kitchenSetupCompleted && screen == AppScreen.KitchenSetup) {
            screen = AppScreen.Home
        }
    }

    ReceitaNaMedidaTheme {
        Scaffold(
            topBar = {
                if (screen != AppScreen.Home && screen != AppScreen.KitchenSetup) {
                    TopAppBar(
                        title = { Text(screen.title) },
                        navigationIcon = {
                            IconButton(onClick = { screen = AppScreen.Home }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Voltar",
                                )
                            }
                        },
                    )
                }
            },
        ) { padding ->
            Surface(modifier = Modifier.fillMaxSize()) {
                if (!state.preferencesLoaded) {
                    LoadingPreferencesScreen(padding = padding)
                    return@Surface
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
                        padding = padding,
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
                        padding = padding,
                        state = state,
                        onTargetChange = viewModel::updateTarget,
                    )
                }
            }
        }
    }
}

private val AppScreen.title: String
    get() = when (this) {
        AppScreen.KitchenSetup -> "Minha cozinha"
        AppScreen.Home -> "Receita na Medida"
        AppScreen.QuickConversion -> "Converter um item"
        AppScreen.AdaptRecipe -> "Adaptar receita"
        AppScreen.AdaptedRecipe -> "Receita adaptada"
        AppScreen.History -> "Historico"
        AppScreen.Settings -> "Configuracoes"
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
    padding: PaddingValues,
    onQuickConversion: () -> Unit,
    onAdaptRecipe: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
) {
    val colors = ReceitaTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .background(MaterialTheme.colorScheme.background)
            .padding(ReceitaDimen.screenPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                    .background(colors.accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Default.Restaurant,
                    contentDescription = null,
                    tint = colors.onAccent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = "Receita na Medida",
                modifier = Modifier.padding(start = 9.dp),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
                onClick = onSettings,
                modifier = Modifier
                    .size(44.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Configuracoes")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "O que voce quer fazer?",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "Converta a medida de um ingrediente ou adapte uma receita inteira a sua cozinha.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
        ActionCard(
            title = "Converter medida",
            subtitle = "Xicara, grama, ml, oz e outras unidades",
            icon = { Icon(Icons.Default.Scale, contentDescription = null) },
            onClick = onQuickConversion,
        )
        ActionCard(
            title = "Adaptar receita",
            subtitle = "Digite ou cole ingredientes e preparo",
            icon = { Icon(Icons.Default.Restaurant, contentDescription = null) },
            onClick = onAdaptRecipe,
        )
        Text(
            text = "Conversoes recentes",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
        ActionCard(
            title = "Historico",
            subtitle = "Reveja conversoes e receitas adaptadas",
            icon = { Icon(Icons.Default.History, contentDescription = null) },
            onClick = onHistory,
        )
    }
}

@Composable
private fun ActionCard(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    val colors = ReceitaTheme.colors
    Card(
        onClick = onClick,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(ReceitaDimen.actionCardRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(ReceitaDimen.actionTileSize)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(22.dp))
                    .background(colors.tile),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center,
                ) {
                    icon()
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(colors.accentTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.accentInk,
                )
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
    padding: PaddingValues,
    state: RecipeAiUiState,
    onTargetChange: (TargetPreset) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Idioma: pt-BR")
        TargetPresetSelector(
            title = "Preferencias da cozinha",
            selected = state.targetPreset,
            onTargetChange = onTargetChange,
        )
        Text("Endpoint IA: BuildConfig.RECIPE_AI_BASE_URL")
    }
}

@Composable
private fun HistoryScreen(
    padding: PaddingValues,
    state: HistoryUiState,
    onClear: () -> Unit,
) {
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
        TextButton(onClick = onClear) {
            Text("Limpar historico")
        }
        state.entries.forEach { entry ->
            HistoryEntryCard(entry = entry)
        }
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
            padding = PaddingValues(),
            onQuickConversion = {},
            onAdaptRecipe = {},
            onHistory = {},
            onSettings = {},
        )
    }
}
