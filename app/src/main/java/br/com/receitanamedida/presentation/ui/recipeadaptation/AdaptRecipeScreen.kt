package br.com.receitanamedida.presentation.ui.recipeadaptation

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.receitanamedida.R
import br.com.receitanamedida.domain.model.MeasurementProfile
import br.com.receitanamedida.presentation.ads.AdsCoordinator
import br.com.receitanamedida.presentation.ui.measurement.labelRes
import br.com.receitanamedida.presentation.ui.settings.RecipeMeasurementProfileDialog
import br.com.receitanamedida.presentation.ui.settings.RecipeSettingsItem
import br.com.receitanamedida.presentation.ui.settings.RecipeSettingsSection
import br.com.receitanamedida.presentation.ui.shared.IntegratedAdPlacement
import br.com.receitanamedida.presentation.ui.shared.RecipeAdSlot
import br.com.receitanamedida.presentation.ui.shared.RecipeButton
import br.com.receitanamedida.presentation.ui.shared.RecipeButtonSize
import br.com.receitanamedida.presentation.ui.shared.RecipeButtonVariant
import br.com.receitanamedida.presentation.ui.shared.RecipeCard
import br.com.receitanamedida.presentation.ui.shared.RecipeScreenBackground
import br.com.receitanamedida.presentation.ui.shared.ScreenHeader
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeElevation
import br.com.receitanamedida.presentation.ui.theme.RecipeRadius
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme

@Composable
internal fun AdaptRecipeScreen(
    state: AdaptRecipeState,
    onBack: () -> Unit,
    onSavedRecipes: () -> Unit,
    onInputChange: (String) -> Unit,
    onTargetChange: (MeasurementProfile) -> Unit,
    onAdapt: () -> Unit,
    adsCoordinator: AdsCoordinator,
    onRemoveAds: () -> Unit,
) {
    var showProfileDialog by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current

    RecipeScreenBackground { insets ->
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
                        start = RecipeDimen.screenPadding,
                        top = insets.calculateTopPadding() + RecipeDimen.homeTopInset,
                        end = RecipeDimen.screenPadding,
                    ),
            ) {
                ScreenHeader(
                    title = stringResource(R.string.adapt_recipe_title),
                    subtitle = stringResource(R.string.adapt_recipe_subtitle),
                    onBack = onBack,
                    onHistory = onSavedRecipes,
                    historyContentDescription = stringResource(R.string.saved_recipes_open_content_description),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(top = RecipeDimen.homeListTopPadding),
                    verticalArrangement = Arrangement.spacedBy(RecipeSpacing.x3),
                ) {
                    RecipeInputEditor(
                        text = state.recipeInput,
                        maxLength = state.maxInputChars,
                        onTextChange = onInputChange,
                        onPaste = {
                            clipboardManager.getText()?.text?.takeIf { it.isNotBlank() }?.let(onInputChange)
                        },
                        onClear = { onInputChange("") },
                    )
                    RecipeSettingsSection(
                        title = stringResource(R.string.adapt_profile_title),
                    ) {
                        RecipeSettingsItem(
                            title = state.measurementProfile?.let { stringResource(it.id.labelRes()) }.orEmpty(),
                            iconRes = R.drawable.ic_mesure,
                            onClick = { showProfileDialog = true },
                        )
                    }
                    RecipeAdSlot(
                        coordinator = adsCoordinator,
                        placement = IntegratedAdPlacement.AdaptRecipe,
                        onRemoveAds = onRemoveAds,
                    )

                    Spacer(modifier = Modifier.height(insets.calculateBottomPadding() + RecipeDimen.homeListBottomPadding))
                }

                val canSubmit = RecipeInputDisplay.canSubmit(state.recipeInput.length, state.maxInputChars)
                Spacer(modifier = Modifier.height(RecipeSpacing.x3))
                RecipeButton(
                    text = when {
                        state.isLoading && state.isWaitingLong ->
                            stringResource(R.string.adapt_action_long_wait)
                        state.isLoading -> stringResource(R.string.adapt_action_loading)
                        else -> stringResource(R.string.adapt_action)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = insets.calculateBottomPadding() + RecipeSpacing.lg),
                    onClick = onAdapt,
                    enabled = !state.isLoading && canSubmit,
                )
            }

            if (state.isLoading) {
                AdaptLoadingOverlay()
            }

        }
    }

    if (showProfileDialog) {
        state.measurementProfile?.let { selected ->
            RecipeMeasurementProfileDialog(
                profiles = state.measurementProfiles,
                selected = selected,
                onSelect = {
                    onTargetChange(it)
                    showProfileDialog = false
                },
                onDismiss = { showProfileDialog = false },
            )
        }
    }

}

@Composable
private fun RecipeInputEditor(
    text: String,
    maxLength: Int,
    onTextChange: (String) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
) {
    RecipeCard(contentPadding = PaddingValues(horizontal = RecipeSpacing.lg, vertical = RecipeSpacing.lg)) {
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
                    .padding(top = RecipeSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.sm),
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
                Spacer(modifier = Modifier.weight(1f))
                if (RecipeInputDisplay.shouldShowCounter(text.length, maxLength)) {
                    Text(
                        text = stringResource(
                            R.string.adapt_input_counter,
                            text.length,
                            maxLength,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (RecipeInputDisplay.isOverLimit(text.length, maxLength)) {
                            MaterialTheme.colorScheme.error
                        } else {
                            RecipeTheme.colors.onSurfaceMuted
                        },
                    )
                }
            }
            if (RecipeInputDisplay.isOverLimit(text.length, maxLength)) {
                Text(
                    text = stringResource(R.string.error_input_too_long, maxLength),
                    modifier = Modifier.padding(top = RecipeSpacing.sm),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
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
    RecipeButton(
        text = text,
        onClick = onClick,
        variant = RecipeButtonVariant.Neutral,
        size = RecipeButtonSize.Compact,
        fullWidth = false,
    )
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
                    text = stringResource(R.string.adapt_action_loading),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = RecipeTheme.colors.accentDeep,
                )
            }
        }
    }
}
