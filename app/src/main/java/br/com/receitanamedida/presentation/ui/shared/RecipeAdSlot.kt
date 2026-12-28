package br.com.receitanamedida.presentation.ui.shared

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.receitanamedida.R
import br.com.receitanamedida.presentation.ads.AdsConfig
import br.com.receitanamedida.presentation.ads.AdsCoordinator
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import kotlin.math.roundToInt

enum class IntegratedAdPlacement {
    Home,
    QuickConversion,
    AdaptRecipe,
    SavedRecipes,
    Settings,
}

@Composable
fun RecipeAdSlot(
    coordinator: AdsCoordinator,
    placement: IntegratedAdPlacement,
    modifier: Modifier = Modifier,
    onRemoveAds: (() -> Unit)? = null,
) {
    val enabled by coordinator.integratedAdsEnabled.collectAsStateWithLifecycle()
    if (!enabled) return

    val isCompact = placement in setOf(
        IntegratedAdPlacement.QuickConversion,
        IntegratedAdPlacement.AdaptRecipe,
    )
    val adHeightDp = if (isCompact) 50 else 250

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(adHeightDp.dp),
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val availableWidthDp = maxWidth.value.roundToInt().coerceAtLeast(1)
                val adSize = AdSize.getInlineAdaptiveBannerAdSize(
                    availableWidthDp,
                    adHeightDp,
                )

                key(availableWidthDp, adHeightDp) {
                    AndroidView(
                        factory = { viewContext ->
                            AdView(viewContext).apply {
                                adUnitId = AdsConfig.TestUnitIds.banner
                                setAdSize(adSize)
                                adListener = object : AdListener() {}
                                loadAd(AdRequest.Builder().build())
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(adHeightDp.dp),
                    )
                }
            }
        }
        if (onRemoveAds != null) {
            Text(
                text = stringResource(R.string.ads_remove_action, stringResource(R.string.app_name)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onRemoveAds)
                    .padding(vertical = 8.dp),
                textAlign = TextAlign.Center,
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                textDecoration = TextDecoration.Underline,
            )
        }
    }
}
