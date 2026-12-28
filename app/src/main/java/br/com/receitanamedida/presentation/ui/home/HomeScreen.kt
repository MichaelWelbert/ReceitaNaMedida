package br.com.receitanamedida.presentation.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import br.com.receitanamedida.R
import br.com.receitanamedida.presentation.ads.AdsCoordinator
import br.com.receitanamedida.presentation.ui.shared.IntegratedAdPlacement
import br.com.receitanamedida.presentation.ui.shared.RecipeAdSlot
import br.com.receitanamedida.presentation.ui.shared.RecipeScreenBackground
import br.com.receitanamedida.presentation.ui.theme.ReceitaNaMedidaTheme
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    ReceitaNaMedidaTheme {
        HomeScreen(
            languageTag = "pt-BR",
            isPremium = false,
            onQuickConversion = {},
            onAdaptRecipe = {},
            onSettings = {},
        )
    }
}
@Composable
internal fun HomeScreen(
    languageTag: String,
    isPremium: Boolean,
    onQuickConversion: () -> Unit,
    onAdaptRecipe: () -> Unit,
    onSettings: () -> Unit,
    adsCoordinator: AdsCoordinator? = null,
    onPremium: () -> Unit = {},
    onRemoveAds: () -> Unit = {},
) {
    RecipeScreenBackground { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = RecipeDimen.screenPadding,
                    top = insets.calculateTopPadding() + RecipeDimen.homeTopInset,
                    end = RecipeDimen.screenPadding,
                ),
        ) {
            RecipeHomeHeader(
                languageTag = languageTag,
                onSettings = onSettings,
                onPremium = onPremium.takeUnless { isPremium },
            )
            RecipeHomeTitle(
                title = stringResource(R.string.home_title),
                subtitle = stringResource(R.string.home_subtitle),
                modifier = Modifier.padding(top = RecipeDimen.homeTitleTopPadding),
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    top = RecipeDimen.homeListTopPadding,
                    bottom = insets.calculateBottomPadding() + RecipeDimen.homeListBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(RecipeDimen.homeListItemGap),
            ) {
                item(key = "quick", contentType = "action") {
                    RecipeActionCard(
                        title = stringResource(R.string.home_quick_conversion_title),
                        subtitle = stringResource(R.string.home_quick_conversion_subtitle),
                        iconRes = R.drawable.ic_bottle,
                        onClick = onQuickConversion,
                    )
                }
                item(key = "recipe", contentType = "action") {
                    RecipeActionCard(
                        title = stringResource(R.string.home_adapt_recipe_title),
                        subtitle = stringResource(R.string.home_adapt_recipe_subtitle),
                        iconRes = R.drawable.ic_list,
                        onClick = onAdaptRecipe,
                    )
                }
                item(key = "ad-home", contentType = "ad") {
                    adsCoordinator?.let { coordinator ->
                        RecipeAdSlot(
                            coordinator = coordinator,
                            placement = IntegratedAdPlacement.Home,
                            onRemoveAds = onRemoveAds,
                        )
                    }
                }
            }
        }
    }
}
