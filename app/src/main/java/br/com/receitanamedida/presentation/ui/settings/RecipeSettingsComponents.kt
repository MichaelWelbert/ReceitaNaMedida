package br.com.receitanamedida.presentation.ui.settings

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import br.com.receitanamedida.R
import br.com.receitanamedida.domain.model.MeasurementProfile
import br.com.receitanamedida.domain.model.ThemeMode
import br.com.receitanamedida.presentation.ui.measurement.descriptionRes
import br.com.receitanamedida.presentation.ui.measurement.labelRes
import br.com.receitanamedida.presentation.ui.shared.RecipeButton
import br.com.receitanamedida.presentation.ui.shared.RecipeButtonVariant
import br.com.receitanamedida.presentation.ui.shared.recipeSoftCardShadow
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeElevation
import br.com.receitanamedida.presentation.ui.theme.RecipeRadius
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme
import kotlin.collections.sortedBy

@Composable
fun RecipeSettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    framed: Boolean = true,
    content: @Composable RecipeSettingsListScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            modifier = Modifier.padding(start = RecipeSpacing.xxs, bottom = RecipeSpacing.md),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (framed) {
            RecipeSettingsListScope.List(content)
        } else {
            RecipeSettingsListScope.content()
        }
    }
}

object RecipeSettingsListScope {
    @Composable
    fun List(content: @Composable RecipeSettingsListScope.() -> Unit) {
        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .recipeSoftCardShadow(
                    enabled = !isDark,
                    cornerRadius = 20.dp,
                ),
            shape = RecipeRadius.settingsList,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = RecipeElevation.none,
            shadowElevation = RecipeElevation.none,
        ) {
            Column(Modifier.padding(horizontal = RecipeDimen.settingsListHorizontalPadding)) {
                content()
            }
        }
    }

    @Composable
    fun Divider() {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
    }
}

@Composable
fun RecipeSettingsItem(
    title: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    value: String? = null,
    icon: ImageVector? = null,
    @DrawableRes iconRes: Int? = null,
    destructive: Boolean = false,
    chevron: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val colors = RecipeTheme.colors
    val contentColor = if (destructive) colors.dangerInk else MaterialTheme.colorScheme.onSurface
    val iconContainer = MaterialTheme.colorScheme.surfaceVariant
    val iconColor = if (destructive) colors.dangerInk else MaterialTheme.colorScheme.onSurfaceVariant
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.Button,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(clickModifier)
                .padding(vertical = RecipeDimen.settingsItemVerticalPadding),
            horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null || iconRes != null) {
                RecipeSettingsIcon(
                    icon = icon,
                    iconRes = iconRes,
                    containerColor = iconContainer,
                    tint = iconColor,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(RecipeSpacing.xxs),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = contentColor,
                )
                if (supporting != null) {
                    Text(
                        text = supporting,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceMuted,
                    )
                }
            }
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (chevron && onClick != null) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.onSurfaceMuted,
                    modifier = Modifier.size(RecipeDimen.settingsChevronSize),
                )
            }
        }
    }
}

@Composable
fun RecipeSettingsSwitchItem(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    icon: ImageVector? = null,
    @DrawableRes iconRes: Int? = null,
    iconContainerColor: Color? = null,
) {
    val colors = RecipeTheme.colors
    val clickModifier = Modifier.clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        role = Role.Switch,
        onClick = { onCheckedChange(!checked) },
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(clickModifier)
                .padding(vertical = RecipeDimen.settingsItemVerticalPadding),
            horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null || iconRes != null) {
                RecipeSettingsIcon(
                    icon = icon,
                    iconRes = iconRes,
                    containerColor = iconContainerColor
                        ?: if (iconRes != null) colors.accentTint else MaterialTheme.colorScheme.surfaceVariant,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(RecipeSpacing.xxs),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (supporting != null) {
                    Text(
                        text = supporting,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceMuted,
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onAccent,
                    checkedTrackColor = colors.accent,
                    checkedBorderColor = colors.accent,
                    uncheckedThumbColor = colors.onSurfaceMuted,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                    uncheckedBorderColor = MaterialTheme.colorScheme.outline,
                ),
            )
        }
    }
}

@Composable
fun RecipeMeasurementProfileCard(
    profile: MeasurementProfile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDescription: Boolean = true,
    iconContainerColor: Color? = null,
) {
    val colors = RecipeTheme.colors
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .recipeSoftCardShadow(
                enabled = !isDark,
                cornerRadius = 20.dp,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        shape = RecipeRadius.settingsList,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = RecipeElevation.none,
    ) {
        Column(
            modifier = Modifier.padding(RecipeDimen.settingsListHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(RecipeSpacing.md),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = RecipeDimen.settingsItemVerticalPadding,
                        bottom = if (!showDescription) {
                            RecipeDimen.settingsItemVerticalPadding
                        } else {
                            0.dp
                        },
                    ),
                horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(RecipeDimen.settingsIconContainerSize)
                        .background(
                            iconContainerColor ?: colors.accentTint,
                            RecipeRadius.settingsIcon,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_mesure),
                        contentDescription = null,
                        modifier = Modifier.size(RecipeDimen.settingsRasterIconSize),
                        contentScale = ContentScale.Fit,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(RecipeSpacing.xxs),
                ) {
                    Text(
                        text = stringResource(R.string.settings_measure_profile),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceMuted,
                    )
                    Text(
                        text = stringResource(profile.id.labelRes()),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onSurfaceStrong,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.onSurfaceMuted,
                    modifier = Modifier.size(RecipeDimen.settingsChevronSize),
                )
            }
            if (showDescription) {
                Text(
                    text = stringResource(profile.id.descriptionRes()),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceMuted,
                )
            }
        }
    }
}

@Composable
private fun RecipeSettingsIcon(
    icon: ImageVector?,
    @DrawableRes iconRes: Int?,
    containerColor: Color,
    tint: Color,
) {
    Box(
        modifier = Modifier
            .size(RecipeDimen.settingsIconContainerSize)
            .background(containerColor, RecipeRadius.settingsIcon),
        contentAlignment = Alignment.Center,
    ) {
        if (iconRes != null) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(RecipeDimen.settingsRasterIconSize),
                contentScale = ContentScale.Fit,
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(RecipeDimen.settingsIconSize),
            )
        }
    }
}

@Composable
fun RecipeThemePickerDialog(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    RecipeChoiceDialog(
        title = stringResource(R.string.settings_theme),
        onDismiss = onDismiss,
    ) {
        ThemeMode.entries.forEachIndexed { index, mode ->
            RecipeDialogOption(
                title = stringResource(mode.labelRes()),
                supporting = if (mode == ThemeMode.System) stringResource(R.string.theme_system_hint) else null,
                selected = selected == mode,
                onClick = { onSelect(mode) },
            )
            if (index != ThemeMode.entries.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}

@Composable
fun RecipeMeasurementProfileDialog(
    profiles: List<MeasurementProfile>,
    selected: MeasurementProfile,
    onSelect: (MeasurementProfile) -> Unit,
    onDismiss: () -> Unit,
) {
    val orderedProfiles = profiles.sortedBy { profile -> profile.id != selected.id }
    RecipeChoiceDialog(
        title = stringResource(R.string.settings_measure_profile),
        onDismiss = onDismiss,
    ) {
        orderedProfiles.forEachIndexed { index, profile ->
            RecipeDialogOption(
                title = stringResource(profile.id.labelRes()),
                supporting = stringResource(profile.id.descriptionRes()),
                selected = selected.id == profile.id,
                onClick = { onSelect(profile) },
            )
            if (index != orderedProfiles.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}

@Composable
fun RecipeSimpleChoiceDialog(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    RecipeChoiceDialog(
        title = title,
        onDismiss = onDismiss,
    ) {
        options.forEachIndexed { index, option ->
            RecipeDialogOption(
                title = option,
                supporting = null,
                selected = selected == option,
                onClick = { onSelect(option) },
            )
            if (index != options.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}

@Composable
fun RecipeChoiceDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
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
                    text = title,
                    modifier = Modifier.padding(start = RecipeSpacing.xxs),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Column(
                    modifier = Modifier.padding(top = RecipeSpacing.xl),
                ) {
                    content()
                }
                RecipeButton(
                    text = stringResource(R.string.dialog_cancel),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = RecipeSpacing.x3),
                    onClick = onDismiss,
                    variant = RecipeButtonVariant.Neutral,
                )
            }
        }
    }
}

@Composable
fun RecipeConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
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
                    text = title,
                    modifier = Modifier.padding(start = RecipeSpacing.xxs),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = message,
                    modifier = Modifier.padding(top = RecipeSpacing.xl, start = RecipeSpacing.xxs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = RecipeTheme.colors.onSurfaceMuted,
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
                        text = confirmLabel,
                        modifier = Modifier.weight(1f),
                        onClick = onConfirm,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecipeDialogOption(
    title: String,
    supporting: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = RecipeSpacing.xxs, vertical = RecipeSpacing.xl),
        horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.xl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RecipeRadio(selected = selected)
        Column(verticalArrangement = Arrangement.spacedBy(RecipeSpacing.xxs)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (supporting != null) {
                Text(
                    text = supporting,
                    style = MaterialTheme.typography.bodySmall,
                    color = RecipeTheme.colors.onSurfaceMuted,
                )
            }
        }
    }
}

@Composable
private fun RecipeRadio(selected: Boolean) {
    val borderColor = if (selected) RecipeTheme.colors.accent else RecipeTheme.colors.onSurfaceMuted
    Box(
        modifier = Modifier
            .size(RecipeDimen.radioSize)
            .border(BorderStroke(RecipeDimen.radioBorderWidth, borderColor), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(RecipeDimen.radioDotSize)
                .background(if (selected) RecipeTheme.colors.accent else Color.Transparent, CircleShape),
        )
    }
}

@StringRes
fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.System -> R.string.theme_system
    ThemeMode.Light -> R.string.theme_light
    ThemeMode.Dark -> R.string.theme_dark
}
