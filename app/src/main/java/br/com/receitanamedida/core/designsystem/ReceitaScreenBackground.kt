package br.com.receitanamedida.core.designsystem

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

internal val LocalReceitaSharedScreenBackground = staticCompositionLocalOf { false }

@Composable
fun ReceitaSharedScreenBackground(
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
            ReceitaTopIdentityCircle(Modifier.align(Alignment.TopEnd))
        }
        CompositionLocalProvider(LocalReceitaSharedScreenBackground provides true) {
            content()
        }
    }
}

@Composable
fun ReceitaScreenBackground(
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
            ReceitaTopIdentityCircle(Modifier.align(Alignment.TopCenter))
        }
        content(windowInsets.asPaddingValues())
    }
}

@Composable
fun ReceitaTopIdentityCircle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .offset(
                x = ReceitaDimen.topIdentityCircleOffsetX,
                y = ReceitaDimen.topIdentityCircleOffsetY,
            )
            .size(ReceitaDimen.topIdentityCircle)
            .background(ReceitaTheme.colors.accent, RoundedCornerShape(percent = 50)),
    )
}
