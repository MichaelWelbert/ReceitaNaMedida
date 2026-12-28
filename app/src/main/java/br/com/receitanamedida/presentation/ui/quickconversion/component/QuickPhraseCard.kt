package br.com.receitanamedida.presentation.ui.quickconversion.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.receitanamedida.R
import br.com.receitanamedida.presentation.ui.shared.RecipeCard
import br.com.receitanamedida.presentation.ui.theme.RecipeRadius
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme

@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun QuickPhraseCard(
    quantity: String,
    ingredient: String,
    target: String,
    onQuantityClick: () -> Unit,
    onIngredientClick: () -> Unit,
    onTargetClick: () -> Unit,
) {
    RecipeCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 24.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RecipeSpacing.xxs),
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
        modifier = Modifier.padding(end = RecipeSpacing.sm),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
        color = RecipeTheme.colors.onSurfaceStrong,
    )
}

@Composable
private fun PhraseSlot(text: String, onClick: () -> Unit) {
    val colors = RecipeTheme.colors
    Surface(
        onClick = onClick,
        shape = RecipeRadius.settingsIcon,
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
                        start = Offset(RecipeSpacing.sm.toPx(), size.height - stroke / 2),
                        end = Offset(size.width - RecipeSpacing.sm.toPx(), size.height - stroke / 2),
                        strokeWidth = stroke,
                    )
                }
                .padding(horizontal = RecipeSpacing.lg, vertical = RecipeSpacing.sm),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            softWrap = true,
            textAlign = TextAlign.Center,
        )
    }
}
