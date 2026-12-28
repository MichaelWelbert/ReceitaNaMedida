package br.com.receitanamedida.presentation.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.receitanamedida.R
import br.com.receitanamedida.presentation.ui.shared.RecipeButton
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeRadius
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme

private data class OnboardingPage(
    @param:DrawableRes val illustrationRes: Int,
    @param:StringRes val titleRes: Int,
    @param:StringRes val descriptionRes: Int,
)

private val onboardingPages = listOf(
    OnboardingPage(
        illustrationRes = R.drawable.il_onboarding_1,
        titleRes = R.string.onboarding_page_one_title,
        descriptionRes = R.string.onboarding_page_one_description,
    ),
    OnboardingPage(
        illustrationRes = R.drawable.il_onboarding_2,
        titleRes = R.string.onboarding_page_two_title,
        descriptionRes = R.string.onboarding_page_two_description,
    ),
    OnboardingPage(
        illustrationRes = R.drawable.il_onboarding_3,
        titleRes = R.string.onboarding_page_three_title,
        descriptionRes = R.string.onboarding_page_three_description,
    ),
)

@Composable
internal fun OnboardingScreen(
    padding: PaddingValues,
    onComplete: () -> Unit,
) {
    var pageIndex by rememberSaveable { mutableIntStateOf(0) }
    var isAdvancing by rememberSaveable { mutableStateOf(true) }
    val colors = RecipeTheme.colors

    BackHandler(enabled = pageIndex > 0) {
        isAdvancing = false
        pageIndex -= 1
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = RecipeDimen.screenPadding, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = onComplete,
                colors = ButtonDefaults.textButtonColors(contentColor = colors.onSurfaceMuted),
            ) {
                Text(
                    text = stringResource(R.string.onboarding_skip),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = pageIndex,
                transitionSpec = {
                    val direction = if (isAdvancing) 1 else -1
                    (
                        slideInHorizontally(
                            animationSpec = tween(durationMillis = 260),
                            initialOffsetX = { width -> width * direction },
                        ) + fadeIn(animationSpec = tween(durationMillis = 220))
                    ).togetherWith(
                        slideOutHorizontally(
                            animationSpec = tween(durationMillis = 220),
                            targetOffsetX = { width -> -width * direction },
                        ) + fadeOut(animationSpec = tween(durationMillis = 160)),
                    )
                },
                label = "onboarding_pager",
            ) { currentPageIndex ->
                val page = onboardingPages[currentPageIndex]
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(page.illustrationRes),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(RecipeDimen.onboardingIllustrationHeight),
                        contentScale = ContentScale.Fit,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(RecipeDimen.onboardingTitleHeight),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(page.titleRes),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(RecipeDimen.onboardingDescriptionHeight),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(page.descriptionRes),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(modifier = Modifier.height(RecipeDimen.onboardingDescriptionToDots))
                    OnboardingPageIndicator(
                        pageCount = onboardingPages.size,
                        selectedIndex = currentPageIndex,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(RecipeDimen.onboardingCtaTopGap))
        RecipeButton(
            text = stringResource(
                if (pageIndex == onboardingPages.lastIndex) {
                    R.string.onboarding_start
                } else {
                    R.string.onboarding_next
                },
            ),
            onClick = {
                if (pageIndex == onboardingPages.lastIndex) {
                    onComplete()
                } else {
                    isAdvancing = true
                    pageIndex += 1
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
        )
    }
}

@Composable
private fun OnboardingPageIndicator(
    pageCount: Int,
    selectedIndex: Int,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .width(if (selected) 26.dp else 9.dp)
                    .height(9.dp)
                    .background(
                        color = if (selected) RecipeTheme.colors.accent else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RecipeRadius.pill,
                    ),
            )
        }
    }
}
