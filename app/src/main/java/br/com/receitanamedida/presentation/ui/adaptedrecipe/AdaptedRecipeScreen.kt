package br.com.receitanamedida.presentation.ui.adaptedrecipe

import android.util.Log
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import br.com.receitanamedida.BuildConfig
import br.com.receitanamedida.R
import br.com.receitanamedida.presentation.share.shareRecipeImage
import br.com.receitanamedida.presentation.ui.measurement.labelRes
import br.com.receitanamedida.presentation.ui.recipeadaptation.AdaptRecipeState
import br.com.receitanamedida.presentation.ui.recipeadaptation.RecipeInputDisplay
import br.com.receitanamedida.presentation.ui.shared.RecipeButton
import br.com.receitanamedida.presentation.ui.shared.RecipeButtonVariant
import br.com.receitanamedida.presentation.ui.shared.RecipeScreenBackground
import br.com.receitanamedida.presentation.ui.shared.ScreenHeader
import br.com.receitanamedida.presentation.ui.shared.formatQuickAmount
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import java.io.File
import java.io.OutputStream

@Composable
internal fun AdaptedRecipeScreen(
    writePng: suspend ((OutputStream) -> Unit) -> File,
    state: AdaptRecipeState,
    remainingToday: Int?,
    onSave: (String) -> Unit,
    onScaleChange: (Double) -> Unit,
    onBack: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    onDone: () -> Unit,
) {
    val recipe = state.adaptedRecipe
    val context = LocalContext.current
    val activity = LocalActivity.current
    val shareScope = rememberCoroutineScope()
    var isSharing by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var shareDebugError by remember { mutableStateOf<String?>(null) }
    val shareErrorMessage = stringResource(R.string.result_share_error)
    val shareCopiedMessage = stringResource(R.string.result_share_debug_copied)
    fun reportShareError(debugMessage: String) {
        if (BuildConfig.DEBUG) {
            shareDebugError = debugMessage
        } else {
            onShowSnackbar(shareErrorMessage)
        }
    }
    RecipeScreenBackground { insets ->
        if (recipe == null) {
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
                    title = stringResource(R.string.result_empty_title),
                    subtitle = stringResource(R.string.result_empty_subtitle),
                    onBack = onBack,
                )
            }
            return@RecipeScreenBackground
        }

    val targetLabel = state.measurementProfile?.let { stringResource(it.id.labelRes()) }.orEmpty()
        val scaleChipLabel = if (state.scaleFactor != 1.0) {
            stringResource(R.string.result_share_scale_chip, state.scaleFactor.formatQuickAmount())
        } else {
            null
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = RecipeDimen.screenPadding,
                    top = insets.calculateTopPadding() + RecipeDimen.homeTopInset,
                    end = RecipeDimen.screenPadding,
                ),
        ) {
            AdaptedRecipeHeader(
                recipe = recipe,
                targetLabel = targetLabel,
                onBack = onBack,
                isSharing = isSharing,
                onShare = {
                    if (activity == null) {
                        Log.e("RecipeShare", "Cannot share without the screen Activity")
                        reportShareError("Activity unavailable: LocalActivity.current is null")
                    } else if (!isSharing) {
                        isSharing = true
                        shareScope.launch {
                            try {
                                shareRecipeImage(activity, writePng, context, recipe, targetLabel, scaleChipLabel)
                            } catch (error: TimeoutCancellationException) {
                                Log.e("RecipeShare", "Recipe image generation timed out", error)
                                reportShareError(error.shareDebugMessage())
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (error: Exception) {
                                Log.e("RecipeShare", "Could not share the recipe image", error)
                                reportShareError(error.shareDebugMessage())
                            } finally {
                                isSharing = false
                            }
                        }
                    }
                },
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = RecipeSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(RecipeSpacing.x3),
            ) {
                RecipeScaleSelector(
                    selected = state.scaleFactor,
                    onScaleChange = onScaleChange,
                )

                if (RecipeInputDisplay.shouldWarnLowBalance(remainingToday)) {
                    val remaining = remainingToday ?: 0
                    Text(
                        text = if (remaining == 0) {
                            stringResource(R.string.adapt_remaining_notice_last)
                        } else {
                            stringResource(R.string.adapt_remaining_notice, remaining)
                        },
                        modifier = Modifier.padding(bottom = RecipeSpacing.md),
                        style = MaterialTheme.typography.bodySmall,
                        color = RecipeTheme.colors.onSurfaceMuted,
                    )
                }

                RecipeIngredientsBlock(recipe = recipe)

                recipe.preparation?.adaptedText?.takeIf { it.isNotBlank() }?.let { preparation ->
                    RecipePreparationBlock(text = preparation)
                    RecipeKeptNote()
                }

                Spacer(modifier = Modifier.height(insets.calculateBottomPadding() + RecipeDimen.homeListBottomPadding))
            }

            Spacer(modifier = Modifier.height(RecipeSpacing.x3))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = insets.calculateBottomPadding() + RecipeSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.md),
            ) {
                RecipeButton(
                    text = stringResource(
                        if (state.currentRecipeSaved) R.string.result_saved else R.string.result_save,
                    ),
                    modifier = Modifier.weight(1f),
                    onClick = {
                        showSaveDialog = true
                    },
                    enabled = !state.currentRecipeSaved,
                    variant = RecipeButtonVariant.Secondary,
                )
                RecipeButton(
                    text = stringResource(R.string.result_done),
                    modifier = Modifier.weight(1f),
                    onClick = onDone,
                )
            }
        }

        if (showSaveDialog) {
            SaveRecipeDialog(
                initialTitle = recipe.title ?: stringResource(R.string.result_untitled_recipe),
                onConfirm = { title ->
                    onSave(title)
                    showSaveDialog = false
                },
                onDismiss = { showSaveDialog = false },
            )
        }

        shareDebugError?.let { errorMessage ->
            ShareDebugErrorDialog(
                errorMessage = errorMessage,
                onCopied = { onShowSnackbar(shareCopiedMessage) },
                onDismiss = { shareDebugError = null },
            )
        }
    }
}
