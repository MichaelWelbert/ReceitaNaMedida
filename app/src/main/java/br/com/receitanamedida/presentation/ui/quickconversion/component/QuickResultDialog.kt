package br.com.receitanamedida.presentation.ui.quickconversion.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.receitanamedida.R
import br.com.receitanamedida.domain.model.AdaptedRecipe
import br.com.receitanamedida.domain.model.ConversionHistoryEntry
import br.com.receitanamedida.presentation.ui.home.RecipeSectionHeader
import br.com.receitanamedida.presentation.ui.recipeadaptation.RecipeInputDisplay
import br.com.receitanamedida.presentation.ui.shared.RecipeButton
import br.com.receitanamedida.presentation.ui.shared.RecipeCard
import br.com.receitanamedida.presentation.ui.shared.formatQuickAmount
import br.com.receitanamedida.presentation.ui.shared.historyResultPreview
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeElevation
import br.com.receitanamedida.presentation.ui.theme.RecipeRadius
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme

@Composable
internal fun QuickLoadingOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.24f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RecipeRadius.dialog,
            color = MaterialTheme.colorScheme.surface,
            contentColor = RecipeTheme.colors.accentInk,
            shadowElevation = RecipeElevation.card,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = RecipeSpacing.xl, vertical = RecipeSpacing.lg),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.md),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(34.dp),
                    color = RecipeTheme.colors.accent,
                    trackColor = RecipeTheme.colors.accentTint,
                    strokeWidth = 4.dp,
                )
                Text(
                    text = stringResource(R.string.quick_action_converting),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = RecipeTheme.colors.accentDeep,
                )
            }
        }
    }
}

@Composable
internal fun QuickResultDialog(
    recipe: AdaptedRecipe,
    remainingToday: Int?,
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
                .padding(horizontal = RecipeDimen.dialogHorizontalPadding),
            shape = RecipeRadius.dialog,
            color = MaterialTheme.colorScheme.background,
            contentColor = RecipeTheme.colors.onSurfaceStrong,
            shadowElevation = RecipeElevation.dialog,
        ) {
            Column(
                modifier = Modifier.padding(RecipeDimen.dialogPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .clip(RecipeRadius.pill)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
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
                    modifier = Modifier.padding(top = RecipeSpacing.lg),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = RecipeTheme.colors.onSurfaceStrong,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = supporting,
                    modifier = Modifier.padding(top = RecipeSpacing.xxs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = RecipeTheme.colors.onSurfaceMuted,
                    textAlign = TextAlign.Center,
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = RecipeSpacing.x3),
                    shape = RecipeRadius.actionTile,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = RecipeTheme.colors.accentInk,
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
                            .padding(horizontal = RecipeSpacing.x3, vertical = 22.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = result ?: emptyResult,
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = RecipeTheme.colors.accentDeep,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                if (RecipeInputDisplay.shouldWarnLowBalance(remainingToday)) {
                    val remaining = remainingToday ?: 0
                    Text(
                        text = if (remaining == 0) {
                            stringResource(R.string.adapt_remaining_notice_last)
                        } else {
                            stringResource(R.string.adapt_remaining_notice, remaining)
                        },
                        modifier = Modifier.padding(top = RecipeSpacing.md),
                        style = MaterialTheme.typography.bodySmall,
                        color = RecipeTheme.colors.onSurfaceMuted,
                        textAlign = TextAlign.Center,
                    )
                }

                firstItem?.let { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = RecipeSpacing.xl),
                        shape = RecipeRadius.control,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        Row(
                            modifier = Modifier.padding(RecipeSpacing.xl),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RecipeRadius.settingsIcon)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_bottle),
                                    contentDescription = null,
                                    modifier = Modifier.size(RecipeDimen.settingsRasterIconSize),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = originalLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = RecipeTheme.colors.onSurfaceStrong,
                                )
                                Text(
                                    text = item.originalText,
                                    modifier = Modifier.padding(top = RecipeSpacing.xxs),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RecipeTheme.colors.onSurfaceMuted,
                                )
                                normalizedSourceText?.let {
                                    Text(
                                        text = it,
                                        modifier = Modifier.padding(top = RecipeSpacing.xxs),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = RecipeTheme.colors.accentInk,
                                    )
                                }
                            }
                        }
                    }
                }

                RecipeButton(
                    text = doneLabel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = RecipeSpacing.x3),
                    onClick = onDismiss,
                )
            }
        }
    }
}

@Composable
internal fun QuickHistorySection(
    entries: List<ConversionHistoryEntry>,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        RecipeSectionHeader(
            title = stringResource(R.string.home_recent_conversions_title),
        )
        if (entries.isEmpty()) {
            Text(
                text = stringResource(R.string.home_recent_empty),
                modifier = Modifier.padding(top = RecipeSpacing.sm),
                style = MaterialTheme.typography.bodySmall,
                color = RecipeTheme.colors.onSurfaceMuted,
            )
        } else {
            Column(
                modifier = Modifier.padding(top = RecipeSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
            ) {
                entries.forEach { entry ->
                    QuickHistoryItem(entry = entry)
                }
            }
        }
    }
}

@Composable
private fun QuickHistoryItem(entry: ConversionHistoryEntry) {
    RecipeCard(contentPadding = PaddingValues(RecipeSpacing.xl)) {
        Column(verticalArrangement = Arrangement.spacedBy(RecipeSpacing.sm)) {
            Text(
                text = entry.inputText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = RecipeTheme.colors.onSurfaceStrong,
                maxLines = 2,
            )
            Text(
                text = entry.resultText.historyResultPreview(),
                style = MaterialTheme.typography.bodySmall,
                color = RecipeTheme.colors.onSurfaceMuted,
                maxLines = 2,
            )
        }
    }
}
