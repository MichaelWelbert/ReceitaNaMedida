package br.com.receitanamedida.feature.premium

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import br.com.receitanamedida.feature.recipeai.RecipeAiError
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuotaLimitSheet(
    error: RecipeAiError,
    onDismiss: () -> Unit,
    onWatchRewarded: () -> Unit,
    onOpenPremium: () -> Unit,
) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    fun dismiss() {
        scope.launch {
            state.hide()
            onDismiss()
        }
    }
    val canWatchRewarded = error is RecipeAiError.FreeDailyLimitReached
    val isPremiumLimit = error is RecipeAiError.PremiumMonthlyLimitReached
    val title = when (error) {
        is RecipeAiError.FreeDailyLimitReached -> stringResource(R.string.quota_rewarded_title)
        is RecipeAiError.RewardedLimitReached -> stringResource(R.string.quota_limit_title)
        is RecipeAiError.PremiumMonthlyLimitReached -> stringResource(R.string.quota_premium_limit_title)
        else -> stringResource(R.string.quota_limit_title)
    }
    val message = when (error) {
        is RecipeAiError.FreeDailyLimitReached -> stringResource(R.string.error_free_daily_limit_reached, error.limit)
        is RecipeAiError.RewardedLimitReached -> stringResource(R.string.error_rewarded_limit_reached, error.limit)
        is RecipeAiError.PremiumMonthlyLimitReached -> stringResource(R.string.error_premium_monthly_limit_reached, error.limit)
        else -> ""
    }

    ModalBottomSheet(
        onDismissRequest = ::dismiss,
        sheetState = state,
        shape = ReceitaRadius.dialog,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = {
            Box(
                Modifier
                    .padding(top = ReceitaSpacing.md)
                    .width(36.dp)
                    .height(4.dp)
                    .background(ReceitaTheme.colors.onSurfaceMuted.copy(alpha = .35f), ReceitaRadius.pill),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ReceitaDimen.screenPadding, vertical = ReceitaSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ReceitaSpacing.lg),
        ) {
            Surface(
                modifier = Modifier.padding(top = ReceitaSpacing.sm),
                shape = CircleShape,
                color = ReceitaTheme.colors.accentTint,
                contentColor = ReceitaTheme.colors.accentInk,
            ) {
                Icon(
                    imageVector = if (isPremiumLimit) Icons.Default.WorkspacePremium else Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.padding(ReceitaSpacing.xl),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = ReceitaTheme.colors.onSurfaceStrong,
                textAlign = TextAlign.Center,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = ReceitaTheme.colors.onSurfaceMuted,
                textAlign = TextAlign.Center,
            )
            if (canWatchRewarded) {
                Button(
                    onClick = { dismiss(); onWatchRewarded() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ReceitaTheme.colors.accent,
                        contentColor = ReceitaTheme.colors.onAccent,
                    ),
                ) {
                    Text(stringResource(R.string.quota_watch_ad), fontWeight = FontWeight.Bold)
                }
            }
            if (!isPremiumLimit) {
                OutlinedButton(
                    onClick = { dismiss(); onOpenPremium() },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.quota_view_premium), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
