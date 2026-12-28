package br.com.receitanamedida.presentation.ui.kitchensetup

import android.os.LocaleList
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.receitanamedida.R
import br.com.receitanamedida.domain.model.MeasurementProfile
import br.com.receitanamedida.domain.model.MeasurementProfileId
import br.com.receitanamedida.presentation.ui.measurement.descriptionRes
import br.com.receitanamedida.presentation.ui.measurement.exampleRes
import br.com.receitanamedida.presentation.ui.measurement.labelRes
import br.com.receitanamedida.presentation.ui.settings.SettingsState
import br.com.receitanamedida.presentation.ui.shared.RecipeButton
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeRadius
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme

@Composable
internal fun KitchenSetupScreen(
    padding: PaddingValues,
    state: SettingsState,
    onTargetChange: (MeasurementProfile) -> Unit,
    onContinue: () -> Unit,
) {
    LaunchedEffect(state.suggestedMeasurementProfileId) {
        val locales = LocaleList.getAdjustedDefault()
        val locale = if (locales.size() > 0) locales[0] else null
        Log.d(
            "MeasurementProfile",
            "Kitchen setup opened: locale=${locale?.toLanguageTag()} " +
                "country=${locale?.country} " +
                "suggested=${state.suggestedMeasurementProfileId} " +
                "selected=${state.measurementProfile?.id}",
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = RecipeDimen.screenPadding, vertical = 12.dp),
    ) {
        Spacer(modifier = Modifier.height(RecipeDimen.homeTopInset))
        Text(
            text = stringResource(R.string.setup_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(RecipeSpacing.sm))
        Text(
            text = stringResource(R.string.setup_supporting),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(20.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            items(
                state.measurementProfiles.selectedFirst(state.measurementProfile?.id),
                key = { it.id },
            ) { profile ->
                KitchenSetupProfileOption(
                    profile = profile,
                    selected = profile.id == state.measurementProfile?.id,
                    recommended = profile.id == state.suggestedMeasurementProfileId,
                    onClick = { onTargetChange(profile) },
                )
            }
            item(key = "setup_hint") {
                KitchenSetupHint()
            }
        }
        RecipeButton(
            text = stringResource(R.string.setup_continue),
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            onClick = onContinue,
        )
    }
}

@Composable
private fun KitchenSetupProfileOption(
    profile: MeasurementProfile,
    selected: Boolean,
    recommended: Boolean,
    onClick: () -> Unit,
) {
    val colors = RecipeTheme.colors
    val profileTitle = stringResource(profile.id.labelRes())
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RecipeRadius.control,
        color = if (selected) colors.accentTint else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 2.dp,
            color = if (selected) colors.accent else MaterialTheme.colorScheme.outline,
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .border(
                        width = RecipeDimen.radioBorderWidth,
                        color = if (selected) colors.accent else MaterialTheme.colorScheme.outline,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(RecipeDimen.radioDotSize)
                            .background(colors.accent, CircleShape),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = profileTitle,
                        modifier = Modifier.weight(1f, fill = false),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (recommended) {
                        Surface(
                            shape = RecipeRadius.pill,
                            color = colors.accentTint,
                            contentColor = colors.accentInk,
                        ) {
                            Text(
                                text = stringResource(R.string.setup_recommended),
                                modifier = Modifier.padding(
                                    horizontal = RecipeSpacing.sm,
                                    vertical = RecipeSpacing.xxs,
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(profile.id.descriptionRes()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(profile.id.exampleRes()),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceMuted,
                )
            }
        }
    }
}

@Composable
private fun KitchenSetupHint() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RecipeRadius.control,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = RecipeTheme.colors.onSurfaceMuted,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.setup_hint),
                style = MaterialTheme.typography.bodySmall,
                color = RecipeTheme.colors.onSurfaceMuted,
            )
        }
    }
}

private fun List<MeasurementProfile>.selectedFirst(selectedId: MeasurementProfileId?): List<MeasurementProfile> =
    sortedBy { profile -> profile.id != selectedId }
