package br.com.receitanamedida.presentation.ui.adaptedrecipe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import br.com.receitanamedida.R
import br.com.receitanamedida.presentation.ui.shared.RecipeButton
import br.com.receitanamedida.presentation.ui.shared.RecipeButtonVariant
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeElevation
import br.com.receitanamedida.presentation.ui.theme.RecipeRadius
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme

@Composable
internal fun SaveRecipeDialog(
    initialTitle: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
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
            shadowElevation = RecipeElevation.dialog,
        ) {
            Column(modifier = Modifier.padding(RecipeDimen.dialogPadding)) {
                Text(
                    text = stringResource(R.string.result_save_dialog_title),
                    modifier = Modifier.padding(start = RecipeSpacing.xxs),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.result_save_dialog_message),
                    modifier = Modifier.padding(top = RecipeSpacing.md, start = RecipeSpacing.xxs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = RecipeTheme.colors.onSurfaceMuted,
                )
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = RecipeSpacing.xl),
                    value = title,
                    onValueChange = { title = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.result_save_dialog_field_label)) },
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = RecipeSpacing.x3),
                    horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
                ) {
                    RecipeButton(
                        text = stringResource(R.string.dialog_cancel),
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss,
                        variant = RecipeButtonVariant.Neutral,
                    )
                    RecipeButton(
                        text = stringResource(R.string.result_save),
                        modifier = Modifier.weight(1f),
                        onClick = { onConfirm(title) },
                    )
                }
            }
        }
    }
}
