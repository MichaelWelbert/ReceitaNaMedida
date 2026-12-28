package br.com.receitanamedida.presentation.ui.shared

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
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeElevation
import br.com.receitanamedida.presentation.ui.theme.RecipeRadius
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme

enum class RecipeButtonVariant {
    Primary,
    Secondary,
    Neutral,
}

enum class RecipeButtonSize {
    Standard,
    Compact,
}

@Composable
fun RecipeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: RecipeButtonVariant = RecipeButtonVariant.Primary,
    size: RecipeButtonSize = RecipeButtonSize.Standard,
    fullWidth: Boolean = true,
) {
    val colors = RecipeTheme.colors
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val containerColor = when {
        !enabled -> MaterialTheme.colorScheme.surfaceVariant
        variant == RecipeButtonVariant.Primary -> colors.accent
        variant == RecipeButtonVariant.Secondary -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = when {
        !enabled -> colors.onSurfaceMuted
        variant == RecipeButtonVariant.Primary -> colors.onAccent
        variant == RecipeButtonVariant.Secondary -> colors.accentInk
        else -> MaterialTheme.colorScheme.onSurface
    }
    val contentPadding = when (size) {
        RecipeButtonSize.Standard -> PaddingValues(vertical = RecipeDimen.buttonVerticalPadding)
        RecipeButtonSize.Compact -> PaddingValues(
            horizontal = RecipeSpacing.lg,
            vertical = RecipeSpacing.sm,
        )
    }

    Surface(
        onClick = onClick,
        modifier = modifier.recipeSoftCardShadow(
            enabled = !isDark,
            cornerRadius = RecipeDimen.controlRadius,
        ),
        enabled = enabled,
        shape = RecipeRadius.control,
        color = containerColor,
        contentColor = contentColor,
        shadowElevation = RecipeElevation.none,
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
