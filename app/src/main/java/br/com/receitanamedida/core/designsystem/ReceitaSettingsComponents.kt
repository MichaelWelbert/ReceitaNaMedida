package br.com.receitanamedida.core.designsystem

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.unit.dp
import br.com.receitanamedida.R
import br.com.receitanamedida.core.ai.model.TargetPreset
import br.com.receitanamedida.core.domain.model.ThemeMode

@Composable
fun ReceitaSettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    framed: Boolean = true,
    content: @Composable ReceitaSettingsListScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            modifier = Modifier.padding(start = ReceitaSpacing.xxs, bottom = ReceitaSpacing.md),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (framed) {
            ReceitaSettingsListScope.List(content)
        } else {
            ReceitaSettingsListScope.content()
        }
    }
}

object ReceitaSettingsListScope {
    @Composable
    fun List(content: @Composable ReceitaSettingsListScope.() -> Unit) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = ReceitaRadius.settingsList,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = ReceitaElevation.none,
            shadowElevation = ReceitaElevation.none,
        ) {
            Column(Modifier.padding(horizontal = ReceitaDimen.settingsListHorizontalPadding)) {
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
fun ReceitaSettingsItem(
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
    val colors = ReceitaTheme.colors
    val contentColor = if (destructive) colors.accentDeep else MaterialTheme.colorScheme.onSurface
    val iconContainer = MaterialTheme.colorScheme.surfaceVariant
    val iconColor = if (destructive) colors.accentInk else MaterialTheme.colorScheme.onSurfaceVariant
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
                .padding(vertical = ReceitaDimen.settingsItemVerticalPadding),
            horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null || iconRes != null) {
                ReceitaSettingsIcon(
                    icon = icon,
                    iconRes = iconRes,
                    containerColor = iconContainer,
                    tint = iconColor,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.xxs),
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
                    modifier = Modifier.size(ReceitaDimen.settingsChevronSize),
                )
            }
        }
    }
}

@Composable
fun ReceitaSettingsSwitchItem(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    icon: ImageVector? = null,
    @DrawableRes iconRes: Int? = null,
    iconContainerColor: Color? = null,
) {
    val colors = ReceitaTheme.colors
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
                .padding(vertical = ReceitaDimen.settingsItemVerticalPadding),
            horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null || iconRes != null) {
                ReceitaSettingsIcon(
                    icon = icon,
                    iconRes = iconRes,
                    containerColor = iconContainerColor
                        ?: if (iconRes != null) colors.accentTint else MaterialTheme.colorScheme.surfaceVariant,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.xxs),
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
fun ReceitaMeasurementProfileCard(
    preset: TargetPreset,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDescription: Boolean = true,
    showTypeTag: Boolean = true,
    iconContainerColor: Color? = null,
) {
    val colors = ReceitaTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        shape = ReceitaRadius.settingsList,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = ReceitaElevation.card,
    ) {
        Column(
            modifier = Modifier.padding(ReceitaDimen.settingsListHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.md),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = ReceitaDimen.settingsItemVerticalPadding,
                        bottom = if (!showDescription && !showTypeTag) {
                            ReceitaDimen.settingsItemVerticalPadding
                        } else {
                            0.dp
                        },
                    ),
                horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(ReceitaDimen.settingsIconContainerSize)
                        .background(
                            iconContainerColor ?: colors.accentTint,
                            ReceitaRadius.settingsIcon,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_mesure),
                        contentDescription = null,
                        modifier = Modifier.size(ReceitaDimen.settingsRasterIconSize),
                        contentScale = ContentScale.Fit,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.xxs),
                ) {
                    Text(
                        text = stringResource(R.string.settings_measure_profile),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceMuted,
                    )
                    Text(
                        text = stringResource(preset.measureProfileLabelRes()),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onSurfaceStrong,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.onSurfaceMuted,
                    modifier = Modifier.size(ReceitaDimen.settingsChevronSize),
                )
            }
            if (showDescription) {
                Text(
                    text = stringResource(preset.measureProfileDescriptionRes()),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceMuted,
                )
            }
            if (showTypeTag) {
                Surface(
                    modifier = Modifier.padding(bottom = ReceitaDimen.settingsItemVerticalPadding),
                    shape = ReceitaRadius.pill,
                    color = colors.accentTint,
                    contentColor = colors.accentInk,
                ) {
                    Text(
                        text = stringResource(preset.measureProfileTypeRes()),
                        modifier = Modifier.padding(horizontal = ReceitaSpacing.lg, vertical = ReceitaSpacing.sm),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReceitaSettingsIcon(
    icon: ImageVector?,
    @DrawableRes iconRes: Int?,
    containerColor: Color,
    tint: Color,
) {
    Box(
        modifier = Modifier
            .size(ReceitaDimen.settingsIconContainerSize)
            .background(containerColor, ReceitaRadius.settingsIcon),
        contentAlignment = Alignment.Center,
    ) {
        if (iconRes != null) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(ReceitaDimen.settingsRasterIconSize),
                contentScale = ContentScale.Fit,
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(ReceitaDimen.settingsIconSize),
            )
        }
    }
}

@Composable
fun ReceitaThemePickerDialog(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    ReceitaChoiceDialog(
        title = stringResource(R.string.settings_theme),
        onDismiss = onDismiss,
    ) {
        ThemeMode.entries.forEachIndexed { index, mode ->
            ReceitaDialogOption(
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
fun ReceitaTargetPresetDialog(
    selected: TargetPreset,
    onSelect: (TargetPreset) -> Unit,
    onDismiss: () -> Unit,
) {
    ReceitaChoiceDialog(
        title = stringResource(R.string.settings_measure_profile),
        onDismiss = onDismiss,
    ) {
        TargetPreset.entries.forEachIndexed { index, preset ->
            ReceitaDialogOption(
                title = stringResource(preset.measureProfileLabelRes()),
                supporting = stringResource(preset.measureProfileDescriptionRes()),
                selected = selected == preset,
                onClick = { onSelect(preset) },
            )
            if (index != TargetPreset.entries.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}

@Composable
fun ReceitaSimpleChoiceDialog(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ReceitaChoiceDialog(
        title = title,
        onDismiss = onDismiss,
    ) {
        options.forEachIndexed { index, option ->
            ReceitaDialogOption(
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
fun ReceitaChoiceDialog(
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
                .padding(horizontal = ReceitaDimen.dialogHorizontalPadding),
            shape = ReceitaRadius.dialog,
            color = MaterialTheme.colorScheme.background,
            shadowElevation = ReceitaElevation.dialog,
        ) {
            Column(modifier = Modifier.padding(ReceitaDimen.dialogPadding)) {
                Text(
                    text = title,
                    modifier = Modifier.padding(start = ReceitaSpacing.xxs),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Column(
                    modifier = Modifier.padding(top = ReceitaSpacing.xl),
                ) {
                    content()
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = ReceitaSpacing.x3),
                    onClick = onDismiss,
                    shape = ReceitaRadius.control,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = ReceitaDimen.buttonVerticalPadding),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.dialog_cancel),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReceitaConfirmDialog(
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
                .padding(horizontal = ReceitaDimen.dialogHorizontalPadding),
            shape = ReceitaRadius.dialog,
            color = MaterialTheme.colorScheme.background,
            shadowElevation = ReceitaElevation.dialog,
        ) {
            Column(modifier = Modifier.padding(ReceitaDimen.dialogPadding)) {
                Text(
                    text = title,
                    modifier = Modifier.padding(start = ReceitaSpacing.xxs),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = message,
                    modifier = Modifier.padding(top = ReceitaSpacing.xl, start = ReceitaSpacing.xxs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ReceitaTheme.colors.onSurfaceMuted,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = ReceitaSpacing.x3),
                    horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.lg),
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss,
                        shape = ReceitaRadius.control,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = ReceitaDimen.buttonVerticalPadding),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.dialog_cancel),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        onClick = onConfirm,
                        shape = ReceitaRadius.control,
                        color = ReceitaTheme.colors.accent,
                        contentColor = ReceitaTheme.colors.onAccent,
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = ReceitaDimen.buttonVerticalPadding),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = confirmLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceitaDialogOption(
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
            .padding(horizontal = ReceitaSpacing.xxs, vertical = ReceitaSpacing.xl),
        horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.xl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ReceitaRadio(selected = selected)
        Column(verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.xxs)) {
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
                    color = ReceitaTheme.colors.onSurfaceMuted,
                )
            }
        }
    }
}

@Composable
private fun ReceitaRadio(selected: Boolean) {
    val borderColor = if (selected) ReceitaTheme.colors.accent else ReceitaTheme.colors.onSurfaceMuted
    Box(
        modifier = Modifier
            .size(ReceitaDimen.radioSize)
            .border(BorderStroke(ReceitaDimen.radioBorderWidth, borderColor), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(ReceitaDimen.radioDotSize)
                .background(if (selected) ReceitaTheme.colors.accent else Color.Transparent, CircleShape),
        )
    }
}

@StringRes
fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.System -> R.string.theme_system
    ThemeMode.Light -> R.string.theme_light
    ThemeMode.Dark -> R.string.theme_dark
}

@StringRes
private fun TargetPreset.measureProfileLabelRes(): Int = when (this) {
    TargetPreset.BrMetric -> R.string.profile_br_metric_label
    TargetPreset.EsMetric -> R.string.profile_es_metric_label
    TargetPreset.UsCulinary -> R.string.profile_us_culinary_label
    TargetPreset.Preserve -> R.string.profile_preserve_label
}

@StringRes
private fun TargetPreset.measureProfileDescriptionRes(): Int = when (this) {
    TargetPreset.BrMetric -> R.string.profile_br_metric_description
    TargetPreset.EsMetric -> R.string.profile_es_metric_description
    TargetPreset.UsCulinary -> R.string.profile_us_culinary_description
    TargetPreset.Preserve -> R.string.profile_preserve_description
}

@StringRes
private fun TargetPreset.measureProfileTypeRes(): Int = when (this) {
    TargetPreset.Preserve -> R.string.profile_type_preserve
    else -> R.string.profile_type_regional
}
