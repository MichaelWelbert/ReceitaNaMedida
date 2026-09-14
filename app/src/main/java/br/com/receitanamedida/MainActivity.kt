package br.com.receitanamedida

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.receitanamedida.core.domain.model.ConversionStatus
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.feature.conversion.QuickConversionUiState
import br.com.receitanamedida.feature.conversion.QuickConversionViewModel
import br.com.receitanamedida.feature.history.HistoryViewModel
import br.com.receitanamedida.feature.ingredientlist.IngredientListUiState
import br.com.receitanamedida.feature.ingredientlist.IngredientListViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ReceitaNaMedidaApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReceitaNaMedidaApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    MaterialTheme {
        Scaffold(
            topBar = { TopAppBar(title = { Text("Receita na Medida") }) },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                        label = { Text("Lista") },
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.Scale, contentDescription = null) },
                        label = { Text("Rapida") },
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.History, contentDescription = null) },
                        label = { Text("Historico") },
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text("Ajustes") },
                    )
                }
            },
        ) { padding ->
            Surface(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    0 -> IngredientListRoute(padding)
                    1 -> QuickConversionRoute(padding)
                    2 -> HistoryRoute(padding)
                    else -> SettingsScreen(padding)
                }
            }
        }
    }
}

@Composable
private fun IngredientListRoute(
    padding: PaddingValues,
    viewModel: IngredientListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    IngredientListScreen(
        padding = padding,
        state = state,
        onInputChange = viewModel::updateInputText,
        onConvert = viewModel::convert,
        onMultiplier = viewModel::selectMultiplier,
    )
}

@Composable
private fun IngredientListScreen(
    padding: PaddingValues,
    state: IngredientListUiState,
    onInputChange: (String) -> Unit,
    onConvert: () -> Unit,
    onMultiplier: (Double) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Lista de ingredientes", style = MaterialTheme.typography.titleLarge)
        }
        item {
            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                value = state.inputText,
                onValueChange = onInputChange,
                label = { Text("Ingredientes") },
                minLines = 6,
            )
        }
        item {
            MultiplierRow(
                selected = state.scaleFactor,
                onMultiplier = onMultiplier,
            )
        }
        item {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onConvert,
            ) {
                Text("Converter lista")
            }
        }
        if (state.resultText.isNotBlank()) {
            item {
                Text("Resultado", style = MaterialTheme.typography.titleMedium)
                if (state.pendingCount > 0) {
                    Text(
                        text = "${state.pendingCount} item precisa revisao",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            items(state.lines) { line ->
                ResultLine(
                    text = line.displayText,
                    status = line.status,
                    detail = line.review?.message,
                )
            }
        }
    }
}

@Composable
private fun MultiplierRow(
    selected: Double,
    onMultiplier: (Double) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf(0.5, 1.0, 1.5, 2.0, 3.0).forEach { factor ->
            AssistChip(
                onClick = { onMultiplier(factor) },
                label = { Text("${factor.formatMultiplier()}x") },
                leadingIcon = if (factor == selected) {
                    { Text("*") }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun ResultLine(
    text: String,
    status: ConversionStatus,
    detail: String?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
        val statusText = when (status) {
            ConversionStatus.Converted -> "convertido"
            ConversionStatus.Approximate -> "aproximado"
            ConversionStatus.Preserved -> "mantido"
            ConversionStatus.NeedsReview -> "revisao"
            ConversionStatus.Invalid -> "invalido"
        }
        Text(
            text = detail ?: statusText,
            color = if (status == ConversionStatus.NeedsReview || status == ConversionStatus.Invalid) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun QuickConversionRoute(
    padding: PaddingValues,
    viewModel: QuickConversionViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    QuickConversionScreen(
        padding = padding,
        state = state,
        onQuantity = viewModel::updateQuantity,
        onIngredient = viewModel::updateIngredient,
        onFromUnit = viewModel::selectFromUnit,
        onToUnit = viewModel::selectToUnit,
        onConvert = viewModel::convert,
    )
}

@Composable
private fun QuickConversionScreen(
    padding: PaddingValues,
    state: QuickConversionUiState,
    onQuantity: (String) -> Unit,
    onIngredient: (String) -> Unit,
    onFromUnit: (CulinaryUnit) -> Unit,
    onToUnit: (CulinaryUnit) -> Unit,
    onConvert: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Conversao rapida", style = MaterialTheme.typography.titleLarge)
        }
        item {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.quantityText,
                onValueChange = onQuantity,
                label = { Text("Quantidade") },
            )
        }
        item {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.ingredientText,
                onValueChange = onIngredient,
                label = { Text("Ingrediente") },
            )
        }
        item {
            UnitChipRow(
                title = "Origem",
                selected = state.fromUnit,
                units = listOf(CulinaryUnit.Gram, CulinaryUnit.Milliliter, CulinaryUnit.Cup, CulinaryUnit.Tablespoon, CulinaryUnit.Teaspoon, CulinaryUnit.Fahrenheit),
                onUnit = onFromUnit,
            )
        }
        item {
            UnitChipRow(
                title = "Destino",
                selected = state.toUnit,
                units = listOf(CulinaryUnit.Gram, CulinaryUnit.Kilogram, CulinaryUnit.Milliliter, CulinaryUnit.Liter, CulinaryUnit.Celsius),
                onUnit = onToUnit,
            )
        }
        item {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onConvert,
            ) {
                Text("Converter")
            }
        }
        if (state.resultText.isNotBlank() || state.message != null) {
            item {
                Text("Resultado", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = state.resultText.ifBlank { state.message.orEmpty() },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun UnitChipRow(
    title: String,
    selected: CulinaryUnit,
    units: List<CulinaryUnit>,
    onUnit: (CulinaryUnit) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            units.forEach { unit ->
                AssistChip(
                    onClick = { onUnit(unit) },
                    label = { Text(unit.shortLabel) },
                    leadingIcon = if (unit == selected) {
                        { Text("*") }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

@Composable
private fun HistoryRoute(
    padding: PaddingValues,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Historico", style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = viewModel::clear) {
                    Icon(Icons.Default.Delete, contentDescription = "Limpar historico")
                }
            }
        }
        if (state.entries.isEmpty()) {
            item {
                Text("Nenhuma conversao salva.")
            }
        } else {
            items(state.entries) { entry ->
                Column {
                    Text(entry.inputText, style = MaterialTheme.typography.bodyMedium)
                    Text(entry.resultText, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(padding: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Ajustes", style = MaterialTheme.typography.titleLarge)
        Text("Idioma: pt-BR")
        Text("Perfil de medidas: xicara 240 ml, colher 15 ml, cha 5 ml")
        Text("Historico local curto ativado")
        Spacer(modifier = Modifier.height(8.dp))
        Text("Build interno MVP", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private val CulinaryUnit.shortLabel: String
    get() = when (this) {
        CulinaryUnit.Gram -> "g"
        CulinaryUnit.Kilogram -> "kg"
        CulinaryUnit.Milliliter -> "ml"
        CulinaryUnit.Liter -> "l"
        CulinaryUnit.Cup -> "xic"
        CulinaryUnit.Tablespoon -> "sopa"
        CulinaryUnit.Teaspoon -> "cha"
        CulinaryUnit.Celsius -> "C"
        CulinaryUnit.Fahrenheit -> "F"
        CulinaryUnit.Unit -> "un"
        CulinaryUnit.Package -> "pac"
        CulinaryUnit.Pinch -> "pit"
    }

private fun Double.formatMultiplier(): String =
    if (this % 1.0 == 0.0) toInt().toString() else toString().replace('.', ',')

@Preview(showBackground = true)
@Composable
private fun IngredientListPreview() {
    MaterialTheme {
        IngredientListScreen(
            padding = PaddingValues(),
            state = IngredientListUiState(
                inputText = "1 colher (sopa) de sal",
                resultText = "18 g de sal",
            ),
            onInputChange = {},
            onConvert = {},
            onMultiplier = {},
        )
    }
}
