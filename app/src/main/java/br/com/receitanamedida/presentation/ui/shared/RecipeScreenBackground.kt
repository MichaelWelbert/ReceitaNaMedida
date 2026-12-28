package br.com.receitanamedida.presentation.ui.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme

internal val LocalReceitaSharedScreenBackground = staticCompositionLocalOf { false }

@Composable
fun RecipeSharedScreenBackground(
    modifier: Modifier = Modifier,
    showTopCircle: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clipToBounds(),
    ) {
        if (showTopCircle) {
            RecipeTopIdentityCircle(Modifier.align(Alignment.TopEnd))
        }
        CompositionLocalProvider(LocalReceitaSharedScreenBackground provides true) {
            content()
        }
    }
}

@Composable
fun RecipeScreenBackground(
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.systemBars,
    showTopCircle: Boolean = true,
    content: @Composable BoxScope.(PaddingValues) -> Unit,
) {
    val sharedBackground = LocalReceitaSharedScreenBackground.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (sharedBackground) {
                    Modifier
                } else {
                    Modifier.background(MaterialTheme.colorScheme.background)
                },
            )
            .clipToBounds(),
    ) {
        if (showTopCircle && !sharedBackground) {
            RecipeTopIdentityCircle(Modifier.align(Alignment.TopCenter))
        }
        content(windowInsets.asPaddingValues())
    }
}

@Composable
fun RecipeTopIdentityCircle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .offset(
                x = RecipeDimen.topIdentityCircleOffsetX,
                y = RecipeDimen.topIdentityCircleOffsetY,
            )
            .size(RecipeDimen.topIdentityCircle)
            .background(RecipeTheme.colors.accent, RoundedCornerShape(percent = 50)),
    )
}
