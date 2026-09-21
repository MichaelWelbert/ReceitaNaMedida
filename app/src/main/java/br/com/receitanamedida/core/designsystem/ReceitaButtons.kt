package br.com.receitanamedida.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight

enum class ReceitaButtonVariant {
    Primary,
    Secondary,
    Neutral,
}

enum class ReceitaButtonSize {
    Standard,
    Compact,
}

@Composable
fun ReceitaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: ReceitaButtonVariant = ReceitaButtonVariant.Primary,
    size: ReceitaButtonSize = ReceitaButtonSize.Standard,
    fullWidth: Boolean = true,
) {
    val colors = ReceitaTheme.colors
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val containerColor = when {
        !enabled -> MaterialTheme.colorScheme.surfaceVariant
        variant == ReceitaButtonVariant.Primary -> colors.accent
        variant == ReceitaButtonVariant.Secondary -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = when {
        !enabled -> colors.onSurfaceMuted
        variant == ReceitaButtonVariant.Primary -> colors.onAccent
        variant == ReceitaButtonVariant.Secondary -> colors.accentInk
        else -> MaterialTheme.colorScheme.onSurface
    }
    val contentPadding = when (size) {
        ReceitaButtonSize.Standard -> PaddingValues(vertical = ReceitaDimen.buttonVerticalPadding)
        ReceitaButtonSize.Compact -> PaddingValues(
            horizontal = ReceitaSpacing.lg,
            vertical = ReceitaSpacing.sm,
        )
    }

    Surface(
        onClick = onClick,
        modifier = modifier.receitaSoftCardShadow(
            enabled = !isDark,
            cornerRadius = ReceitaDimen.controlRadius,
        ),
        enabled = enabled,
        shape = ReceitaRadius.control,
        color = containerColor,
        contentColor = contentColor,
        shadowElevation = ReceitaElevation.none,
    ) {
        Box(
            modifier = Modifier
                .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
                .padding(contentPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
