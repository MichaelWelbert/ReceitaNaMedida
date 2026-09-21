package br.com.receitanamedida.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.receitanamedida.R

@Composable
fun ReceitaHomeHeader(
    onSettings: () -> Unit,
    onPremium: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = ReceitaTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ReceitaTopBrand()
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onPremium != null) {
                Surface(
                    onClick = onPremium,
                    shape = ReceitaRadius.pill,
                    color = androidx.compose.ui.graphics.Color.Transparent,
                    border = BorderStroke(1.5.dp, colors.accent),
                    contentColor = colors.onSurfaceStrong,
                ) {
                    Text(
                        text = stringResource(R.string.premium_title),
                        modifier = Modifier.padding(horizontal = ReceitaSpacing.lg, vertical = ReceitaSpacing.sm),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.width(ReceitaSpacing.sm))
            }
            IconButton(
                onClick = onSettings,
                modifier = Modifier
                    .size(ReceitaDimen.headerActionSize)
                    .clip(ReceitaRadius.pill)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_config),
                    contentDescription = stringResource(R.string.home_settings_content_description),
                    modifier = Modifier.size(ReceitaDimen.settingsRasterIconSize),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}

@Composable
fun ReceitaTopBrand(modifier: Modifier = Modifier) {
    val colors = ReceitaTheme.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(ReceitaDimen.brandMarkSize)
                .clip(ReceitaRadius.brandMark),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_app_icon),
                contentDescription = null,
                modifier = Modifier.size(ReceitaDimen.brandMarkSize),
                contentScale = ContentScale.Crop,
            )
        }
        Text(
            text = stringResource(R.string.app_name),
            modifier = Modifier.padding(start = ReceitaSpacing.md),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = colors.onSurfaceStrong,
        )
    }
}

@Composable
fun ReceitaHomeTitle(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val colors = ReceitaTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.sm),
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
fun ReceitaSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = ReceitaTheme.colors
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
fun ReceitaActionCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ReceitaTheme.colors
    ReceitaCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(ReceitaDimen.actionCardPadding),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(ReceitaDimen.actionTileSize)
                    .clip(ReceitaRadius.actionTile)
                    .background(colors.accent),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(ReceitaDimen.actionIconSize),
                    contentScale = ContentScale.Fit,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.xxs),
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
                    .size(ReceitaDimen.actionChevronSize)
                    .clip(ReceitaRadius.pill)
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
