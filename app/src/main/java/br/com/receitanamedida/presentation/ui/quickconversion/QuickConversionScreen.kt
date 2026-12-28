package br.com.receitanamedida.presentation.ui.quickconversion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import br.com.receitanamedida.R
import br.com.receitanamedida.domain.model.ConversionHistoryEntry
import br.com.receitanamedida.domain.model.QuickTargetOption
import br.com.receitanamedida.presentation.ads.AdsCoordinator
import br.com.receitanamedida.presentation.ui.quickconversion.component.QuickHistorySection
import br.com.receitanamedida.presentation.ui.quickconversion.component.QuickLoadingOverlay
import br.com.receitanamedida.presentation.ui.quickconversion.component.QuickPhraseCard
import br.com.receitanamedida.presentation.ui.quickconversion.component.QuickResultDialog
import br.com.receitanamedida.presentation.ui.settings.RecipeSimpleChoiceDialog
import br.com.receitanamedida.presentation.ui.shared.IntegratedAdPlacement
import br.com.receitanamedida.presentation.ui.shared.RecipeAdSlot
import br.com.receitanamedida.presentation.ui.shared.RecipeButton
import br.com.receitanamedida.presentation.ui.shared.RecipeScreenBackground
import br.com.receitanamedida.presentation.ui.shared.RecipeTextEditDialog
import br.com.receitanamedida.presentation.ui.shared.ScreenHeader
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing

@Composable
internal fun QuickConversionScreen(
    state: QuickConversionState,
    remainingToday: Int?,
    historyEntries: List<ConversionHistoryEntry>,
    showResultDialog: Boolean,
    onResultDismiss: () -> Unit,
    onBack: () -> Unit,
    onInputChange: (String) -> Unit,
    onIngredientNameChange: (String) -> Unit,
    onQuickTargetChange: (QuickTargetOption) -> Unit,
    onQuickCustomTargetChange: (String) -> Unit,
    onConvert: () -> Unit,
    adsCoordinator: AdsCoordinator?,
    onRemoveAds: () -> Unit,
) {
    var showQuantityDialog by remember { mutableStateOf(false) }
    var showIngredientDialog by remember { mutableStateOf(false) }
    var showTargetDialog by remember { mutableStateOf(false) }
    var showCustomTargetDialog by remember { mutableStateOf(false) }

    RecipeScreenBackground { insets ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = RecipeDimen.screenPadding,
                        top = insets.calculateTopPadding() + RecipeDimen.homeTopInset,
                        end = RecipeDimen.screenPadding,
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
                        .padding(top = RecipeDimen.homeListTopPadding),
                    verticalArrangement = Arrangement.spacedBy(RecipeSpacing.x3),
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
                    )
                    if (state.adaptedRecipe != null && adsCoordinator != null) {
                        RecipeAdSlot(
                            coordinator = adsCoordinator,
                            placement = IntegratedAdPlacement.QuickConversion,
                            onRemoveAds = onRemoveAds,
                        )
                    }
                    Spacer(modifier = Modifier.height(insets.calculateBottomPadding() + RecipeDimen.homeListBottomPadding))
                }

                Spacer(modifier = Modifier.height(RecipeSpacing.x3))
                RecipeButton(
                    text = when {
                        state.isLoading && state.isWaitingLong ->
                            stringResource(R.string.adapt_action_long_wait)
                        state.isLoading -> stringResource(R.string.quick_action_converting)
                        else -> stringResource(R.string.quick_action_convert)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = insets.calculateBottomPadding() + RecipeSpacing.lg),
                    onClick = onConvert,
                    enabled = !state.isLoading,
                )
            }

            if (state.isLoading) {
                QuickLoadingOverlay()
            }

        }
    }

    if (showQuantityDialog) {
        RecipeTextEditDialog(
            title = stringResource(R.string.quick_quantity_title),
            label = stringResource(R.string.quick_quantity_hint),
            value = state.quickInput,
            onValueChange = onInputChange,
            onDismiss = { showQuantityDialog = false },
        )
    }

    if (showIngredientDialog) {
        RecipeTextEditDialog(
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
        RecipeSimpleChoiceDialog(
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
        RecipeTextEditDialog(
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
                remainingToday = remainingToday,
                onDismiss = onResultDismiss,
            )
        }
    }
}
