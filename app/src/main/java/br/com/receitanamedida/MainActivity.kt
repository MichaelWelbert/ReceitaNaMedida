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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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

private enum class AppScreen {
    Home,
    QuickConversion,
    AdaptRecipe,
    AdaptedRecipe,
    Settings,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReceitaNaMedidaApp() {
    var screen by remember { mutableStateOf(AppScreen.Home) }
    var quickInput by remember { mutableStateOf("1 e 1/2 xicara de farinha para gramas") }
    var recipeInput by remember { mutableStateOf(sampleRecipeInput) }
    var target by remember { mutableStateOf("Gramas e ml") }

    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(screen.title) },
                    navigationIcon = {
                        if (screen != AppScreen.Home) {
                            IconButton(onClick = { screen = AppScreen.Home }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Voltar",
                                )
                            }
                        }
                    },
                    actions = {
                        if (screen == AppScreen.Home) {
                            IconButton(onClick = { screen = AppScreen.Settings }) {
                                Icon(Icons.Default.Settings, contentDescription = "Configuracoes")
                            }
                        }
                    },
                )
            },
        ) { padding ->
            Surface(modifier = Modifier.fillMaxSize()) {
                when (screen) {
                    AppScreen.Home -> HomeScreen(
                        padding = padding,
                        onQuickConversion = { screen = AppScreen.QuickConversion },
                        onAdaptRecipe = { screen = AppScreen.AdaptRecipe },
                    )

                    AppScreen.QuickConversion -> QuickConversionScreen(
                        padding = padding,
                        input = quickInput,
                        onInputChange = { quickInput = it },
                    )

                    AppScreen.AdaptRecipe -> AdaptRecipeScreen(
                        padding = padding,
                        input = recipeInput,
                        target = target,
                        onInputChange = { recipeInput = it },
                        onTargetChange = { target = it },
                        onAdapt = { screen = AppScreen.AdaptedRecipe },
                    )

                    AppScreen.AdaptedRecipe -> AdaptedRecipeScreen(
                        padding = padding,
                        target = target,
                        onEdit = { screen = AppScreen.AdaptRecipe },
                    )

                    AppScreen.Settings -> SettingsScreen(padding)
                }
            }
        }
    }
}

private val AppScreen.title: String
    get() = when (this) {
        AppScreen.Home -> "Receita na Medida"
        AppScreen.QuickConversion -> "Converter um item"
        AppScreen.AdaptRecipe -> "Adaptar receita"
        AppScreen.AdaptedRecipe -> "Receita adaptada"
        AppScreen.Settings -> "Configuracoes"
    }

@Composable
private fun HomeScreen(
    padding: PaddingValues,
    onQuickConversion: () -> Unit,
    onAdaptRecipe: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "O que voce quer fazer?",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
        )
        ActionCard(
            title = "Converter um item",
            subtitle = "Ex.: 1 xicara de farinha para gramas",
            icon = { Icon(Icons.Default.Scale, contentDescription = null) },
            onClick = onQuickConversion,
        )
        ActionCard(
            title = "Adaptar uma receita",
            subtitle = "Cole texto livre; foto e PDF entram depois",
            icon = { Icon(Icons.Default.Restaurant, contentDescription = null) },
            onClick = onAdaptRecipe,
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
    Card(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            icon()
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun QuickConversionScreen(
    padding: PaddingValues,
    input: String,
    onInputChange: (String) -> Unit,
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
            value = input,
            onValueChange = onInputChange,
            label = { Text("O que voce quer converter?") },
            minLines = 3,
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {},
            enabled = false,
        ) {
            Text("Converter com IA")
        }
        ResultPreview(
            title = "Resultado de exemplo",
            lines = listOf("aprox. 180 g de farinha de trigo"),
            footer = "Marco IA-1 vai trocar este preview por fixture validada.",
        )
    }
}

@Composable
private fun AdaptRecipeScreen(
    padding: PaddingValues,
    input: String,
    target: String,
    onInputChange: (String) -> Unit,
    onTargetChange: (String) -> Unit,
    onAdapt: () -> Unit,
) {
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
            value = input,
            onValueChange = onInputChange,
            label = { Text("Digite ou cole sua receita") },
            minLines = 8,
        )
        Text("Como voce quer as medidas?", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Gramas e ml", "Manter como esta").forEach { option ->
                AssistChip(
                    onClick = { onTargetChange(option) },
                    label = { Text(option) },
                    leadingIcon = if (option == target) {
                        { Text("*") }
                    } else {
                        null
                    },
                )
            }
        }
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onAdapt,
        ) {
            Text("Ver receita adaptada")
        }
    }
}

@Composable
private fun AdaptedRecipeScreen(
    padding: PaddingValues,
    target: String,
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
        Text("Convertida para $target", color = MaterialTheme.colorScheme.onSurfaceVariant)
        ResultPreview(
            title = "Massa",
            lines = listOf(
                "3 ovos",
                "aprox. 300 g de acucar",
                "120 ml de oleo",
                "240 ml de leite",
                "aprox. 240 g de farinha de trigo",
            ),
            footer = "Preview temporario ate o schema IA v1 entrar.",
        )
        Text("Ajustar quantidade", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("0,5x", "1x", "1,5x", "2x").forEach { label ->
                AssistChip(onClick = {}, label = { Text(label) })
            }
        }
        Text("Modo de preparo", style = MaterialTheme.typography.titleMedium)
        Text(
            text = "Comeca pegando uma tigela grande e coloca 3 ovos com aprox. 300 g de acucar...",
            style = MaterialTheme.typography.bodyLarge,
        )
        TextButton(onClick = onEdit) {
            Text("Editar entrada")
        }
    }
}

@Composable
private fun ResultPreview(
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
private fun SettingsScreen(padding: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Idioma: pt-BR")
        Text("Medidas preferidas: gramas e ml")
        Text("Temperatura: Celsius")
        Text("Historico local: snapshot estruturado")
    }
}

private const val sampleRecipeInput = """
Bolo de chocolate simples

3 ovos
1 xicara e meia de acucar
1/2 xicara de oleo
1 xicara de leite
2 xicaras de farinha de trigo
1 colher de sopa de fermento
"""

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    MaterialTheme {
        HomeScreen(
            padding = PaddingValues(),
            onQuickConversion = {},
            onAdaptRecipe = {},
        )
    }
}
