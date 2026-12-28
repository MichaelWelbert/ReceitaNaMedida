package br.com.receitanamedida.presentation.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.receitanamedida.R
import br.com.receitanamedida.presentation.ui.shared.RecipeCard
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeRadius
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme
import java.util.Locale

@Composable
fun RecipeHomeHeader(
    languageTag: String,
    onSettings: () -> Unit,
    onPremium: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = RecipeTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RecipeTopBrand(
            languageTag = languageTag,
            modifier = Modifier.weight(weight = 1f, fill = false),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onPremium != null) {
                Surface(
                    onClick = onPremium,
                    shape = RecipeRadius.pill,
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, colors.accent),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    Text(
                        text = stringResource(R.string.premium_title),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = RecipeSpacing.sm),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Surface(
                onClick = onSettings,
                modifier = Modifier.size(RecipeDimen.headerActionSize),
                shape = RecipeRadius.pill,
                color = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = stringResource(R.string.home_settings_content_description),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun RecipeTopBrand(
    languageTag: String,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Image(
        painter = painterResource(homeLogoResource(languageTag, isDark)),
        contentDescription = stringResource(R.string.app_name),
        modifier = modifier.size(width = 135.dp, height = 48.dp),
        contentScale = ContentScale.Fit,
    )
}

@DrawableRes
internal fun homeLogoResource(languageTag: String, isDark: Boolean): Int {
    val language = Locale.forLanguageTag(languageTag).language.lowercase(Locale.ROOT)
    return when (language) {
        "en" -> if (isDark) R.drawable.home_logo_recipe_en_dark else R.drawable.home_logo_recipe_en_light
        "es" -> if (isDark) R.drawable.home_logo_recipe_es_dark else R.drawable.home_logo_recipe_es_light
        else -> if (isDark) R.drawable.home_logo_recipe_pt_dark else R.drawable.home_logo_recipe_pt_light
    }
}

@Composable
fun RecipeHomeTitle(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val colors = RecipeTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(RecipeSpacing.sm),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = colors.onSurfaceStrong,
        )
        Text(
            text = subtitle,
            color = colors.onSurfaceMuted,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
fun RecipeSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = RecipeTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurfaceStrong,
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    color = colors.accentInk,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun RecipeActionCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = RecipeTheme.colors
    RecipeCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(RecipeDimen.actionCardPadding),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(RecipeDimen.actionTileSize)
                    .clip(RecipeRadius.actionTile)
                    .background(colors.accent),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(RecipeDimen.actionIconSize),
                    contentScale = ContentScale.Fit,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(RecipeSpacing.xxs),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurfaceStrong,
                )
                Text(
                    text = subtitle,
                    color = colors.onSurfaceMuted,
                    maxLines = 2,
                )
            }
            Box(
                modifier = Modifier
                    .size(RecipeDimen.actionChevronSize)
                    .clip(RecipeRadius.pill)
                    .background(colors.accentTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.accentInk,
                )
            }
        }
    }
}
