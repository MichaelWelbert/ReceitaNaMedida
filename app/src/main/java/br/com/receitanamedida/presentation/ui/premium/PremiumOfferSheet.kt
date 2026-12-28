package br.com.receitanamedida.presentation.ui.premium

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.receitanamedida.R
import br.com.receitanamedida.presentation.ui.shared.RecipeButton
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeRadius
import br.com.receitanamedida.presentation.ui.theme.RecipeSpacing
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumOfferSheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val subscriptionFeedback = remember { Channel<Unit>(capacity = Channel.CONFLATED) }
    val unavailableMessage = stringResource(R.string.premium_subscription_unavailable)

    LaunchedEffect(subscriptionFeedback, unavailableMessage) {
        subscriptionFeedback.receiveAsFlow().collectLatest {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message = unavailableMessage)
        }
    }

    fun dismiss() {
        scope.launch {
            sheetState.hide()
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = ::dismiss,
        sheetState = sheetState,
        shape = RecipeRadius.dialog,
        containerColor = MaterialTheme.colorScheme.background,
        scrimColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = RecipeSpacing.md)
                    .width(36.dp)
                    .height(4.dp)
                    .background(RecipeTheme.colors.onSurfaceMuted.copy(alpha = 0.35f), RecipeRadius.pill),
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
                            start = RecipeDimen.screenPadding,
                            top = RecipeSpacing.sm,
                            end = RecipeDimen.screenPadding,
                            bottom = RecipeSpacing.xl,
                        ),
                    verticalArrangement = Arrangement.spacedBy(RecipeSpacing.xl),
                ) {
                    PremiumHero()
                    PremiumTitleRow(onDismiss = ::dismiss)
                    PremiumBenefits()
                }
                PremiumFooter(
                    onSubscribe = { subscriptionFeedback.trySend(Unit) },
                )
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = RecipeDimen.screenPadding, vertical = 96.dp),
            )
        }
    }
}

@Composable
private fun PremiumHero() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
    ) {
        Surface(
            modifier = Modifier.size(88.dp),
            shape = CircleShape,
            color = RecipeTheme.colors.accentTint,
            contentColor = RecipeTheme.colors.accentInk,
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
            color = RecipeTheme.colors.onSurfaceStrong,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.premium_hero_description),
            style = MaterialTheme.typography.bodyMedium,
            color = RecipeTheme.colors.onSurfaceMuted,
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
            color = RecipeTheme.colors.onSurfaceStrong,
        )
        Surface(
            onClick = onDismiss,
            modifier = Modifier.size(42.dp),
            shape = RecipeRadius.pill,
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
        shape = RecipeRadius.settingsList,
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(horizontal = RecipeSpacing.xl)) {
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
            .padding(vertical = RecipeSpacing.xl),
        horizontalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = RecipeTheme.colors.onSurfaceStrong,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = RecipeTheme.colors.onSurfaceStrong,
        )
    }
}

@Composable
private fun PremiumFooter(onSubscribe: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = RecipeDimen.screenPadding, vertical = RecipeSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(RecipeSpacing.lg),
    ) {
        Text(
            text = stringResource(R.string.premium_billing_note),
            style = MaterialTheme.typography.labelSmall,
            color = RecipeTheme.colors.onSurfaceMuted,
            textAlign = TextAlign.Center,
        )
        RecipeButton(
            text = stringResource(R.string.premium_subscribe),
            modifier = Modifier.fillMaxWidth(),
            onClick = onSubscribe,
        )
    }
}
