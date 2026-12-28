package br.com.receitanamedida.presentation.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import br.com.receitanamedida.BuildConfig
import br.com.receitanamedida.R
import br.com.receitanamedida.domain.model.MeasurementProfile
import br.com.receitanamedida.domain.model.SubscriptionPlan
import br.com.receitanamedida.domain.model.ThemeMode
import br.com.receitanamedida.presentation.ads.AdsCoordinator
import br.com.receitanamedida.presentation.ui.measurement.labelRes
import br.com.receitanamedida.presentation.ui.shared.IntegratedAdPlacement
import br.com.receitanamedida.presentation.ui.shared.RecipeAdSlot
import br.com.receitanamedida.presentation.ui.shared.RecipeScreenBackground
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeRadius
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme

@Composable
internal fun SettingsScreen(
    state: SettingsState,
    historyCount: Int,
    onBack: () -> Unit,
    onTargetChange: (MeasurementProfile) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (String) -> Unit,
    onClearHistory: () -> Unit,
    onDebugPlanChange: (SubscriptionPlan) -> Unit,
    adsCoordinator: AdsCoordinator,
    onRemoveAds: () -> Unit,
) {
    var showThemeDialog by remember { mutableStateOf(false) }
    var showTargetDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showDebugPlanDialog by remember { mutableStateOf(false) }
    val languageOptions = listOf("Português" to "pt-BR", "English" to "en", "Español" to "es")
    val languageValue = languageOptions.firstOrNull { it.second == state.languageTag }?.first
        ?: stringResource(R.string.settings_language_value)

    RecipeScreenBackground { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = RecipeDimen.screenPadding,
                    top = insets.calculateTopPadding() + RecipeDimen.homeTopInset,
                    end = RecipeDimen.screenPadding,
                    bottom = insets.calculateBottomPadding(),
                )
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(RecipeDimen.homeSectionTopPadding),
        ) {
            SettingsHeader(onBack = onBack)

            RecipeSettingsSection(
                title = stringResource(R.string.settings_section_measure_preferences),
                modifier = Modifier.padding(top = RecipeDimen.homeListTopPadding),
                framed = false,
            ) {
                state.measurementProfile?.let { profile ->
                    RecipeMeasurementProfileCard(
                        profile = profile,
                        onClick = { showTargetDialog = true },
                        iconContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
            }

            RecipeSettingsSection(
                title = stringResource(R.string.settings_section_language_measures),
                modifier = Modifier.padding(top = RecipeDimen.homeSectionTopPadding),
            ) {
                RecipeSettingsItem(
                    title = stringResource(R.string.settings_language),
                    value = languageValue,
                    icon = Icons.Default.Language,
                    onClick = { showLanguageDialog = true },
                )
                Divider()
                RecipeSettingsItem(
                    title = stringResource(R.string.settings_theme),
                    value = stringResource(state.themeMode.labelRes()),
                    icon = Icons.Default.DarkMode,
                    onClick = { showThemeDialog = true },
                )
            }

            RecipeSettingsSection(
                title = stringResource(R.string.settings_section_local_data),
                modifier = Modifier.padding(top = RecipeDimen.homeSectionTopPadding),
            ) {
                RecipeSettingsItem(
                    title = stringResource(R.string.settings_history),
                    supporting = stringResource(R.string.settings_history_supporting),
                    value = historyCount.toString(),
                    icon = Icons.Default.Storage,
                    onClick = {},
                )
                Divider()
                RecipeSettingsItem(
                    title = stringResource(R.string.settings_clear_history),
                    icon = Icons.Default.Delete,
                    destructive = true,
                    chevron = false,
                    onClick = { showClearHistoryDialog = true },
                )
            }

            RecipeSettingsSection(
                title = stringResource(R.string.settings_section_about),
                modifier = Modifier.padding(top = RecipeDimen.homeSectionTopPadding),
            ) {
                RecipeSettingsItem(
                    title = stringResource(R.string.settings_version),
                    value = BuildConfig.VERSION_NAME,
                    chevron = false,
                )
                Divider()
                RecipeSettingsItem(
                    title = stringResource(R.string.settings_local_data_title),
                    supporting = stringResource(R.string.settings_local_data_supporting),
                    icon = Icons.Default.Info,
                    chevron = false,
                )
            }

            if (BuildConfig.DEBUG) {
                RecipeSettingsSection(
                    title = stringResource(R.string.settings_section_more),
                    modifier = Modifier.padding(top = RecipeDimen.homeSectionTopPadding),
                ) {
                    RecipeSettingsItem(
                        title = stringResource(R.string.settings_debug_plan),
                        supporting = stringResource(R.string.settings_debug_plan_supporting),
                        value = stringResource(
                            if (state.entitlement.isPremium) R.string.settings_debug_plan_premium
                            else R.string.settings_debug_plan_free,
                        ),
                        icon = Icons.Default.Settings,
                        onClick = { showDebugPlanDialog = true },
                    )
                }
            }
            RecipeAdSlot(
                coordinator = adsCoordinator,
                placement = IntegratedAdPlacement.Settings,
                onRemoveAds = onRemoveAds,
            )
            Spacer(modifier = Modifier.height(insets.calculateBottomPadding() + RecipeDimen.homeListBottomPadding))
        }
    }

    if (showThemeDialog) {
        RecipeThemePickerDialog(
            selected = state.themeMode,
            onSelect = { mode ->
                onThemeChange(mode)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false },
        )
    }

    if (showTargetDialog) {
        state.measurementProfile?.let { selected ->
            RecipeMeasurementProfileDialog(
                profiles = state.measurementProfiles,
                selected = selected,
                onSelect = { profile ->
                    onTargetChange(profile)
                    showTargetDialog = false
                },
                onDismiss = { showTargetDialog = false },
            )
        }
    }

    if (showLanguageDialog) {
        RecipeSimpleChoiceDialog(
            title = stringResource(R.string.settings_language),
            options = languageOptions.map { it.first },
            selected = languageValue,
            onSelect = { selected ->
                languageOptions.firstOrNull { it.first == selected }?.let { onLanguageChange(it.second) }
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false },
        )
    }

    if (showClearHistoryDialog) {
        RecipeConfirmDialog(
            title = stringResource(R.string.clear_history_confirm_title),
            message = stringResource(R.string.clear_history_confirm_message),
            confirmLabel = stringResource(R.string.clear_history_confirm_action),
            onConfirm = {
                onClearHistory()
                showClearHistoryDialog = false
            },
            onDismiss = { showClearHistoryDialog = false },
        )
    }

    if (showDebugPlanDialog) {
        val labels = listOf(
            stringResource(R.string.settings_debug_plan_free) to SubscriptionPlan.Free,
            stringResource(R.string.settings_debug_plan_premium) to SubscriptionPlan.Premium,
        )
        RecipeSimpleChoiceDialog(
            title = stringResource(R.string.settings_debug_plan),
            options = labels.map { it.first },
            selected = labels.first { it.second == state.entitlement.plan }.first,
            onSelect = { label ->
                labels.firstOrNull { it.first == label }?.let { onDebugPlanChange(it.second) }
                showDebugPlanDialog = false
            },
            onDismiss = { showDebugPlanDialog = false },
        )
    }
}

@Composable
private fun SettingsHeader(onBack: () -> Unit) {
    val colors = RecipeTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(RecipeDimen.headerActionSize)
                .clip(RecipeRadius.pill)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.result_back_content_description),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = stringResource(R.string.settings_title),
            modifier = Modifier.padding(start = RecipeSpacing.lg),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = colors.onSurfaceStrong,
        )
    }
}
