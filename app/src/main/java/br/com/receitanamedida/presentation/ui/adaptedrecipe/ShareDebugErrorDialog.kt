package br.com.receitanamedida.presentation.ui.adaptedrecipe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import br.com.receitanamedida.R
import br.com.receitanamedida.presentation.ui.shared.RecipeButton
import br.com.receitanamedida.presentation.ui.shared.RecipeButtonVariant
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeElevation
import br.com.receitanamedida.presentation.ui.theme.RecipeRadius
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme

internal fun Throwable.shareDebugMessage(): String = buildString {
    append(this@shareDebugMessage::class.java.name)
    message?.takeIf { it.isNotBlank() }?.let { append(": ").append(it) }
    cause?.let { cause ->
        append("\nCaused by: ").append(cause::class.java.name)
        cause.message?.takeIf { it.isNotBlank() }?.let { append(": ").append(it) }
    }
    append("\n\n")
    stackTrace.take(12).forEach { frame ->
        append("at ").append(frame).append('\n')
    }
}

@Composable
internal fun ShareDebugErrorDialog(
    errorMessage: String,
    onCopied: () -> Unit,
    onDismiss: () -> Unit,
) {
    val clipboardManager = LocalClipboardManager.current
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
                    text = stringResource(R.string.result_share_debug_title),
                    modifier = Modifier.padding(start = RecipeSpacing.xxs),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.result_share_debug_message),
                    modifier = Modifier.padding(top = RecipeSpacing.md, start = RecipeSpacing.xxs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = RecipeTheme.colors.onSurfaceMuted,
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = RecipeSpacing.xl),
                    shape = RecipeRadius.settingsList,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = RecipeElevation.none,
                ) {
                    Text(
                        text = errorMessage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(RecipeSpacing.lg),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = RecipeSpacing.x3),
                    horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
                ) {
                    RecipeButton(
                        text = stringResource(R.string.result_share_debug_copy),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            clipboardManager.setText(AnnotatedString(errorMessage))
                            onCopied()
                        },
                        variant = RecipeButtonVariant.Neutral,
                    )
                    RecipeButton(
                        text = stringResource(R.string.result_done),
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss,
                    )
                }
            }
        }
    }
}
