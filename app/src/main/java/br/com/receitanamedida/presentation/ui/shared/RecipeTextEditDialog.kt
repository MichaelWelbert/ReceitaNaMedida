package br.com.receitanamedida.presentation.ui.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import br.com.receitanamedida.R
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeElevation
import br.com.receitanamedida.presentation.ui.theme.RecipeRadius
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme

@Composable
internal fun RecipeTextEditDialog(
    title: String,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding(),
            shape = RecipeRadius.dialog,
            color = MaterialTheme.colorScheme.background,
            shadowElevation = RecipeElevation.dialog,
        ) {
            Column(modifier = Modifier.padding(RecipeDimen.dialogPadding)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = RecipeTheme.colors.onSurfaceStrong,
                )
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = RecipeSpacing.xl),
                    value = value,
                    onValueChange = onValueChange,
                    label = { Text(label) },
                    singleLine = true,
                )
                RecipeButton(
                    text = stringResource(R.string.quick_done),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = RecipeSpacing.x3),
                    onClick = onDismiss,
                )
            }
        }
    }
}
