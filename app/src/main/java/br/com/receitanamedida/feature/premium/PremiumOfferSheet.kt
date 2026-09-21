package br.com.receitanamedida.feature.premium

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.receitanamedida.R
import br.com.receitanamedida.core.designsystem.ReceitaDimen
import br.com.receitanamedida.core.designsystem.ReceitaRadius
import br.com.receitanamedida.core.designsystem.ReceitaSpacing
import br.com.receitanamedida.core.designsystem.ReceitaTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumOfferSheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val unavailableMessage = stringResource(R.string.premium_subscription_unavailable)
    fun dismiss() {
        scope.launch {
            sheetState.hide()
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = ::dismiss,
        sheetState = sheetState,
        shape = ReceitaRadius.dialog,
        containerColor = MaterialTheme.colorScheme.background,
        scrimColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = ReceitaSpacing.md)
                    .width(36.dp)
                    .height(4.dp)
                    .background(ReceitaTheme.colors.onSurfaceMuted.copy(alpha = 0.35f), ReceitaRadius.pill),
            )
        },
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight(0.9f)
                .navigationBarsPadding(),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = ReceitaDimen.screenPadding,
                            top = ReceitaSpacing.sm,
                            end = ReceitaDimen.screenPadding,
                            bottom = ReceitaSpacing.xl,
                        ),
                    verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.xl),
                ) {
                    PremiumHero()
                    PremiumTitleRow(onDismiss = ::dismiss)
                    PremiumBenefits()
                }
                PremiumFooter(
                    onSubscribe = {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = unavailableMessage,
                            )
                        }
                    },
                )
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = ReceitaDimen.screenPadding, vertical = 96.dp),
            )
        }
    }
}

@Composable
private fun PremiumHero() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.lg),
    ) {
        Surface(
            modifier = Modifier.size(88.dp),
            shape = CircleShape,
            color = ReceitaTheme.colors.accentTint,
            contentColor = ReceitaTheme.colors.accentInk,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                )
            }
        }
        Text(
            text = stringResource(R.string.premium_hero_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = ReceitaTheme.colors.onSurfaceStrong,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.premium_hero_description),
            style = MaterialTheme.typography.bodyMedium,
            color = ReceitaTheme.colors.onSurfaceMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PremiumTitleRow(onDismiss: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.premium_title),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = ReceitaTheme.colors.onSurfaceStrong,
        )
        Surface(
            onClick = onDismiss,
            modifier = Modifier.size(42.dp),
            shape = ReceitaRadius.pill,
            color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.premium_close_content_description),
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PremiumBenefits() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = ReceitaRadius.settingsList,
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(horizontal = ReceitaSpacing.xl)) {
            PremiumBenefit(
                icon = Icons.Default.Block,
                title = stringResource(R.string.premium_benefit_no_ads),
            )
            androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            PremiumBenefit(
                icon = Icons.Default.AutoAwesome,
                title = stringResource(R.string.premium_benefit_ai),
            )
            androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            PremiumBenefit(
                icon = Icons.Default.Bookmark,
                title = stringResource(R.string.premium_benefit_saved),
            )
        }
    }
}

@Composable
private fun PremiumBenefit(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = ReceitaSpacing.xl),
        horizontalArrangement = Arrangement.spacedBy(ReceitaSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = ReceitaTheme.colors.onSurfaceStrong,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = ReceitaTheme.colors.onSurfaceStrong,
        )
    }
}

@Composable
private fun PremiumFooter(onSubscribe: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = ReceitaDimen.screenPadding, vertical = ReceitaSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.lg),
    ) {
        Text(
            text = stringResource(R.string.premium_billing_note),
            style = MaterialTheme.typography.labelSmall,
            color = ReceitaTheme.colors.onSurfaceMuted,
            textAlign = TextAlign.Center,
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            onClick = onSubscribe,
            shape = ReceitaRadius.control,
            color = ReceitaTheme.colors.accent,
            contentColor = ReceitaTheme.colors.onAccent,
        ) {
            Text(
                text = stringResource(R.string.premium_subscribe),
                modifier = Modifier.padding(vertical = ReceitaDimen.buttonVerticalPadding),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
