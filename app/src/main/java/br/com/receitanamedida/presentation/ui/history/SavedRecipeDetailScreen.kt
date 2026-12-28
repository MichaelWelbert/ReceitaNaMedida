package br.com.receitanamedida.presentation.ui.history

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
import br.com.receitanamedida.domain.model.ConversionHistoryEntry
import br.com.receitanamedida.presentation.share.shareRecipeImage
import br.com.receitanamedida.presentation.ui.adaptedrecipe.AdaptedRecipeHeader
import br.com.receitanamedida.presentation.ui.adaptedrecipe.RecipeIngredientsBlock
import br.com.receitanamedida.presentation.ui.adaptedrecipe.RecipeKeptNote
import br.com.receitanamedida.presentation.ui.adaptedrecipe.RecipePreparationBlock
import br.com.receitanamedida.presentation.ui.adaptedrecipe.ShareDebugErrorDialog
import br.com.receitanamedida.presentation.ui.adaptedrecipe.shareDebugMessage
import br.com.receitanamedida.presentation.ui.measurement.labelRes
import br.com.receitanamedida.presentation.ui.settings.RecipeConfirmDialog
import br.com.receitanamedida.presentation.ui.shared.RecipeButton
import br.com.receitanamedida.presentation.ui.shared.RecipeButtonVariant
import br.com.receitanamedida.presentation.ui.shared.RecipeScreenBackground
import br.com.receitanamedida.presentation.ui.shared.savedRecipeProfileId
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import java.io.File
import java.io.OutputStream

@Composable
internal fun SavedRecipeDetailScreen(
    writePng: suspend ((OutputStream) -> Unit) -> File,
    entry: ConversionHistoryEntry,
    onBack: () -> Unit,
    onDone: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    onDelete: () -> Unit,
) {
    val recipe = remember(entry) { requireNotNull(entry.recipe) }
    val context = LocalContext.current
    val activity = LocalActivity.current
    val shareScope = rememberCoroutineScope()
    val targetLabel = stringResource(recipe.savedRecipeProfileId().labelRes())
    var isSharing by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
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
                                shareRecipeImage(activity, writePng, context, recipe, targetLabel, null)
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
                    text = stringResource(R.string.saved_recipe_delete),
                    modifier = Modifier.weight(1f),
                    onClick = { showDeleteDialog = true },
                    variant = RecipeButtonVariant.Secondary,
                )
                RecipeButton(
                    text = stringResource(R.string.result_done),
                    modifier = Modifier.weight(1f),
                    onClick = onDone,
                )
            }
        }

        if (showDeleteDialog) {
            RecipeConfirmDialog(
                title = stringResource(R.string.saved_recipe_delete_confirm_title),
                message = stringResource(R.string.saved_recipe_delete_confirm_message, recipe.title ?: entry.inputText),
                confirmLabel = stringResource(R.string.saved_recipe_delete),
                onConfirm = {
                    showDeleteDialog = false
                    onDelete()
                },
                onDismiss = { showDeleteDialog = false },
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
