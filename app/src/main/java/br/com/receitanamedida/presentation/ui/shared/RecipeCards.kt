package br.com.receitanamedida.presentation.ui.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toAndroidRectF
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.receitanamedida.presentation.ui.theme.RecipeDimen
import br.com.receitanamedida.presentation.ui.theme.RecipeTheme

@Composable
fun RecipeCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val border = if (selected) {
        BorderStroke(width = 1.8.dp, color = RecipeTheme.colors.accent)
    } else {
        null
    }
    val cardModifier = modifier
        .fillMaxWidth()
        .recipeSoftCardShadow(enabled = !isDark && !selected)
    val colors = CardDefaults.cardColors(
        containerColor = if (selected) RecipeTheme.colors.accentTint else MaterialTheme.colorScheme.surface,
    )
    val elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    val shape = RoundedCornerShape(RecipeDimen.actionCardRadius)

    if (onClick == null) {
        Card(
            modifier = cardModifier,
            shape = shape,
            colors = colors,
            border = border,
            elevation = elevation,
            content = { Box(Modifier.padding(contentPadding)) { content() } },
        )
    } else {
        Card(
            onClick = onClick,
            modifier = cardModifier,
            shape = shape,
            colors = colors,
            border = border,
            elevation = elevation,
            content = { Box(Modifier.padding(contentPadding)) { content() } },
        )
    }
}

fun Modifier.recipeSoftCardShadow(
    enabled: Boolean,
    alpha: Int = 0x0E,
    blur: Dp = 12.dp,
    offsetY: Dp = 3.dp,
    cornerRadius: Dp = RecipeDimen.actionCardRadius,
): Modifier {
    if (!enabled) return this
    return drawBehind {
        val shadowColor = Color((alpha shl 24) or 0x00101014)
        val corner = cornerRadius.toPx()
        val shadowBlur = blur.toPx()
        val shadowOffsetY = offsetY.toPx()
        val paint = Paint()
        val frameworkPaint = paint.asFrameworkPaint()

        frameworkPaint.isAntiAlias = true
        frameworkPaint.color = Color.White.toArgb()
        frameworkPaint.setShadowLayer(shadowBlur, 0f, shadowOffsetY, shadowColor.toArgb())

        drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawRoundRect(
                Rect(
                    offset = Offset.Zero,
                    size = Size(size.width, size.height),
                ).toAndroidRectF(),
                corner,
                corner,
                frameworkPaint,
            )
        }
    }
}
