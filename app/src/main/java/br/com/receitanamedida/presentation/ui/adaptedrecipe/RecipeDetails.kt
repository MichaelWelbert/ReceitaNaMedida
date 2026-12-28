package br.com.receitanamedida.presentation.ui.adaptedrecipe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.receitanamedida.R
import br.com.receitanamedida.domain.model.AdaptedIngredientItem
import br.com.receitanamedida.domain.model.AdaptedRecipe
import br.com.receitanamedida.presentation.ui.shared.RecipeCard
import br.com.receitanamedida.presentation.ui.shared.recipeSteps
import br.com.receitanamedida.presentation.ui.shared.resultAmountText
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeElevation
import br.com.receitanamedida.presentation.ui.theme.RecipeRadius
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme

@Composable
internal fun AdaptedRecipeHeader(
    recipe: AdaptedRecipe,
    targetLabel: String,
    onBack: () -> Unit,
    onShare: () -> Unit,
    isSharing: Boolean = false,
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
                    .size(RecipeDimen.headerActionSize)
                    .clip(RecipeRadius.pill)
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
                enabled = !isSharing,
                modifier = Modifier
                    .size(RecipeDimen.headerActionSize)
                    .clip(RecipeRadius.pill)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                if (isSharing) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = stringResource(R.string.result_share_content_description),
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Text(
            text = recipe.title ?: stringResource(R.string.result_untitled_recipe),
            modifier = Modifier.padding(top = RecipeSpacing.xl),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = RecipeTheme.colors.onSurfaceStrong,
        )
        Row(
            modifier = Modifier.padding(top = RecipeSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ResultMetaText(text = stringResource(R.string.result_ingredient_count, ingredientCount))
            ResultMetaDot()
            ResultMetaText(text = targetLabel)
        }
    }
}

@Composable
private fun ResultMetaText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.SemiBold,
        color = RecipeTheme.colors.onSurfaceMuted,
    )
}

@Composable
private fun ResultMetaDot() {
    Box(
        modifier = Modifier
            .size(4.dp)
            .clip(RecipeRadius.pill)
            .background(MaterialTheme.colorScheme.outline),
    )
}

@Composable
internal fun RecipeScaleSelector(
    selected: Double,
    onScaleChange: (Double) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = RecipeSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(RecipeSpacing.sm),
    ) {
        Text(
            text = stringResource(R.string.result_scale_title),
            modifier = Modifier.padding(start = RecipeSpacing.xxs),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = RecipeTheme.colors.onSurfaceMuted,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.sm)) {
            listOf(
                R.string.result_scale_half to 0.5,
                R.string.result_scale_one to 1.0,
                R.string.result_scale_one_half to 1.5,
                R.string.result_scale_two to 2.0,
            ).forEach { (labelRes, value) ->
                Surface(
                    modifier = Modifier.weight(1f),
                    onClick = { onScaleChange(value) },
                    shape = RecipeRadius.pill,
                    color = if (selected == value) RecipeTheme.colors.accent else MaterialTheme.colorScheme.surface,
                    contentColor = if (selected == value) RecipeTheme.colors.onAccent else RecipeTheme.colors.onSurfaceStrong,
                    shadowElevation = RecipeElevation.none,
                ) {
                    Text(
                        text = stringResource(labelRes),
                        modifier = Modifier.padding(vertical = RecipeSpacing.lg),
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
internal fun RecipeIngredientsBlock(recipe: AdaptedRecipe) {
    Column(verticalArrangement = Arrangement.spacedBy(RecipeSpacing.md)) {
        Text(
            text = stringResource(R.string.result_ingredients_title),
            modifier = Modifier.padding(start = RecipeSpacing.xxs),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = RecipeTheme.colors.onSurfaceStrong,
        )
        RecipeCard(contentPadding = PaddingValues(horizontal = RecipeSpacing.xl, vertical = 0.dp)) {
            Column(modifier = Modifier.fillMaxWidth()) {
                recipe.groups.forEachIndexed { groupIndex, group ->
                    if (recipe.groups.size > 1) {
                        Text(
                            text = group.name,
                            modifier = Modifier.padding(top = RecipeSpacing.xl, bottom = RecipeSpacing.sm),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = RecipeTheme.colors.onSurfaceMuted,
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
private fun RecipeIngredientRow(item: AdaptedIngredientItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = RecipeSpacing.xl),
        horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = item.resultAmountText(),
            modifier = Modifier.width(86.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = RecipeTheme.colors.accentDeep,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = RecipeTheme.colors.onSurfaceStrong,
            )
            Text(
                text = stringResource(R.string.result_original_measure, item.originalText),
                modifier = Modifier.padding(top = RecipeSpacing.xxs),
                style = MaterialTheme.typography.bodySmall,
                color = RecipeTheme.colors.onSurfaceMuted,
            )
        }
    }
}

@Composable
internal fun RecipePreparationBlock(text: String) {
    val steps = text.recipeSteps()
    Column(verticalArrangement = Arrangement.spacedBy(RecipeSpacing.md)) {
        Text(
            text = stringResource(R.string.result_preparation_title),
            modifier = Modifier.padding(start = RecipeSpacing.xxs),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = RecipeTheme.colors.onSurfaceStrong,
        )
        RecipeCard(contentPadding = PaddingValues(horizontal = RecipeSpacing.xl, vertical = 0.dp)) {
            Column(modifier = Modifier.fillMaxWidth()) {
                steps.forEachIndexed { index, step ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = RecipeSpacing.xl),
                        horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RecipeRadius.pill)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = (index + 1).toString(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = RecipeTheme.colors.accentInk,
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
internal fun RecipeKeptNote() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RecipeRadius.control,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = RecipeTheme.colors.onSurfaceMuted,
    ) {
        Text(
            text = stringResource(R.string.result_preparation_note),
            modifier = Modifier.padding(RecipeSpacing.xl),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
