package com.ikykalok.Drop.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * Press feedback shared by every tappable surface: subtle 0.97 scale-down
 * under System style or 2dp sink under Neo-Brutalist. A graphics-layer
 * transform, so it never moves layout — the shared-element morph measures
 * the same bounds pressed or not.
 */
@Composable
fun rememberPressAmount(
    interactionSource: InteractionSource,
    enabled: Boolean = true
): State<Float> {
    val pressed by interactionSource.collectIsPressedAsState()
    return animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = tween(100, easing = FastOutSlowInEasing),
        label = "pressAmount"
    )
}

/**
 * The press transform for [pressAmount]: sink 2dp down-right under
 * Neo-Brutalist, scale 0.97 under the System style. A graphics-layer
 * transform, so it never moves layout — the shared-element morph
 * measures the same bounds pressed or not.
 */
fun Modifier.pressTransform(pressAmount: Float, brutalist: Boolean): Modifier =
    graphicsLayer {
        if (brutalist) {
            val sinkPx = 2.dp.toPx() * pressAmount
            translationX = sinkPx
            translationY = sinkPx
        } else {
            val scale = 1f - 0.03f * pressAmount
            scaleX = scale
            scaleY = scale
        }
    }
