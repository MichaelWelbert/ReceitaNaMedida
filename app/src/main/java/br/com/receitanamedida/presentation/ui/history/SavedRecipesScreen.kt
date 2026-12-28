package br.com.receitanamedida.presentation.ui.history

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.receitanamedida.R
import br.com.receitanamedida.domain.model.ConversionHistoryEntry
import br.com.receitanamedida.presentation.ads.AdsCoordinator
import br.com.receitanamedida.presentation.ui.shared.HeaderIconButton
import br.com.receitanamedida.presentation.ui.shared.IntegratedAdPlacement
import br.com.receitanamedida.presentation.ui.shared.RecipeAdSlot
import br.com.receitanamedida.presentation.ui.shared.RecipeCard
import br.com.receitanamedida.presentation.ui.shared.RecipeScreenBackground
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeRadius
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
internal fun SavedRecipesScreen(
    entries: List<ConversionHistoryEntry>,
    onBack: () -> Unit,
    onEntryClick: (ConversionHistoryEntry) -> Unit,
    adsCoordinator: AdsCoordinator,
    onRemoveAds: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filteredEntries = remember(entries, query) {
        entries.filter { entry ->
            query.isBlank() ||
                entry.inputText.contains(query, ignoreCase = true) ||
                entry.resultText.contains(query, ignoreCase = true)
        }
    }

    RecipeScreenBackground { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = RecipeDimen.screenPadding,
                    top = insets.calculateTopPadding() + RecipeDimen.homeTopInset,
                    end = RecipeDimen.screenPadding,
                ),
        ) {
            HeaderIconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.result_back_content_description),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = stringResource(R.string.saved_recipes_title),
                modifier = Modifier.padding(top = RecipeSpacing.xl),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = RecipeTheme.colors.onSurfaceStrong,
            )
            Text(
                text = stringResource(R.string.saved_recipes_subtitle, entries.size),
                modifier = Modifier.padding(top = RecipeSpacing.sm),
                style = MaterialTheme.typography.bodySmall,
                color = RecipeTheme.colors.onSurfaceMuted,
            )
            SavedRecipesSearchBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = RecipeSpacing.xl),
                value = query,
                onValueChange = { query = it },
                placeholder = stringResource(R.string.saved_recipes_search_hint),
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    top = RecipeSpacing.xl,
                    bottom = insets.calculateBottomPadding() + RecipeDimen.homeListBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
            ) {
                if (filteredEntries.isEmpty()) {
                    item(key = "empty") {
                        RecipeCard(contentPadding = PaddingValues(RecipeSpacing.x3)) {
                            Text(
                                text = stringResource(R.string.saved_recipes_empty),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium,
                                color = RecipeTheme.colors.onSurfaceMuted,
                            )
                        }
                    }
                } else {
                    filteredEntries.groupBy { it.savedRecipeDateGroup() }.forEach { (group, groupEntries) ->
                        item(key = "group-${group.labelRes}") {
                            SavedRecipeDayHeader(
                                label = stringResource(group.labelRes),
                                count = groupEntries.size,
                            )
                        }
                        item(key = "items-${group.labelRes}") {
                            RecipeCard(contentPadding = PaddingValues(horizontal = RecipeSpacing.xl)) {
                                Column {
                                    groupEntries.forEachIndexed { index, entry ->
                                        SavedRecipeRow(
                                            entry = entry,
                                            onClick = { onEntryClick(entry) },
                                        )
                                        if (index < groupEntries.lastIndex) {
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(1.dp),
                                                color = MaterialTheme.colorScheme.outlineVariant,
                                                content = {},
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item(key = "ad-saved-recipes", contentType = "ad") {
                    RecipeAdSlot(
                        coordinator = adsCoordinator,
                        placement = IntegratedAdPlacement.SavedRecipes,
                        onRemoveAds = onRemoveAds,
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedRecipesSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.height(50.dp),
        shape = RecipeRadius.control,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = RecipeTheme.colors.onSurfaceStrong,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = RecipeSpacing.x3),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
        ) {
            Icon(
                Icons.Default.Search,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
                tint = RecipeTheme.colors.onSurfaceMuted,
            )
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = RecipeTheme.colors.onSurfaceStrong,
                    fontWeight = FontWeight.SemiBold,
                ),
                cursorBrush = SolidColor(RecipeTheme.colors.accent),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = RecipeTheme.colors.onSurfaceMuted.copy(alpha = 0.72f),
                            )
                        }
                        innerTextField()
                    }
                },
            )
        }
    }
}

@Composable
private fun SavedRecipeDayHeader(
    label: String,
    count: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.md),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = RecipeTheme.colors.onSurfaceMuted,
        )
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(1.dp),
            color = MaterialTheme.colorScheme.outlineVariant,
            content = {},
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = RecipeTheme.colors.onSurfaceMuted,
        )
    }
}

@Composable
private fun SavedRecipeRow(
    entry: ConversionHistoryEntry,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = RecipeSpacing.xl),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RecipeRadius.settingsIcon,
            color = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = RecipeTheme.colors.accentInk,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(R.drawable.ic_saved_recipe),
                    contentDescription = null,
                    modifier = Modifier.size(RecipeDimen.settingsRasterIconSize),
                    contentScale = ContentScale.Fit,
                )
            }
        }
        Text(
            text = entry.inputText,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = RecipeTheme.colors.onSurfaceStrong,
        )
        Text(
            text = entry.savedRecipeWhenLabel(),
            style = MaterialTheme.typography.labelMedium,
            color = RecipeTheme.colors.onSurfaceMuted,
        )
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = RecipeTheme.colors.onSurfaceMuted,
        )
    }
}

private data class SavedRecipeDateGroup(
    val labelRes: Int,
)

private fun ConversionHistoryEntry.savedRecipeDateGroup(): SavedRecipeDateGroup {
    val now = Calendar.getInstance()
    val entry = Calendar.getInstance().apply { timeInMillis = createdAtEpochMillis }
    return when {
        entry.isSameDay(now) -> SavedRecipeDateGroup(R.string.saved_recipes_group_today)
        entry.isSameDay((now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }) ->
            SavedRecipeDateGroup(R.string.saved_recipes_group_yesterday)
        entry.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
            entry.get(Calendar.WEEK_OF_YEAR) == now.get(Calendar.WEEK_OF_YEAR) ->
            SavedRecipeDateGroup(R.string.saved_recipes_group_this_week)
        else -> SavedRecipeDateGroup(R.string.saved_recipes_group_older)
    }
}

private fun ConversionHistoryEntry.savedRecipeWhenLabel(): String {
    val now = Calendar.getInstance()
    val entry = Calendar.getInstance().apply { timeInMillis = createdAtEpochMillis }
    return if (entry.isSameDay(now) || entry.isSameDay((now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) })) {
        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(createdAtEpochMillis))
    } else if (
        entry.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
        entry.get(Calendar.WEEK_OF_YEAR) == now.get(Calendar.WEEK_OF_YEAR)
    ) {
        SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(createdAtEpochMillis))
    } else {
        DateFormat.getDateInstance(DateFormat.SHORT).format(Date(createdAtEpochMillis))
    }
}

private fun Calendar.isSameDay(other: Calendar): Boolean =
    get(Calendar.YEAR) == other.get(Calendar.YEAR) &&
        get(Calendar.DAY_OF_YEAR) == other.get(Calendar.DAY_OF_YEAR)
