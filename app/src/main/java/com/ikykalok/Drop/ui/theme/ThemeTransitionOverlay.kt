package com.ikykalok.Drop.ui.theme

import android.graphics.Path as AndroidPath
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Stable
interface ThemeTransitionController {
    fun triggerThemeTransition(
        originInRoot: Offset,
        rimColor: Color,
        durationMs: Int = 1500,
        onApplyTheme: () -> Unit
    )
}

val LocalThemeTransitionController = staticCompositionLocalOf<ThemeTransitionController?> { null }

// Balanced liquid-momentum curve: smooth bloom from the tap, visible mid-screen sweep, silky finish
private val InkSpreadEasing = CubicBezierEasing(0.38f, 0.05f, 0.25f, 1.0f)
private const val INK_POINTS = 80
private const val DROPLET_COUNT = 9

@Immutable
private class InkWaveTables(seed: Int) {
    val cosTable = FloatArray(INK_POINTS)
    val sinTable = FloatArray(INK_POINTS)
    val primaryLobes = FloatArray(INK_POINTS)
    val secondaryDrift = FloatArray(INK_POINTS)

    // Precomputed satellite droplet parameters (zero allocation in Canvas draw loop)
    val dropCos = FloatArray(DROPLET_COUNT)
    val dropSin = FloatArray(DROPLET_COUNT)
    val dropBaseLobeFactor = FloatArray(DROPLET_COUNT)
    val dropAppearT = FloatArray(DROPLET_COUNT)
    val dropLeadOffset = FloatArray(DROPLET_COUNT)
    val dropMaxRadiusDp = FloatArray(DROPLET_COUNT)

    init {
        val rng = Random(seed * 2654435761L + 1013904223L)
        val p1 = rng.nextFloat() * (2f * PI.toFloat())
        val p2 = rng.nextFloat() * (2f * PI.toFloat())
        val p3 = rng.nextFloat() * (2f * PI.toFloat())
        val p4 = rng.nextFloat() * (2f * PI.toFloat())
        val p5 = rng.nextFloat() * (2f * PI.toFloat())

        // Rich multi-harmonic amplitudes for bold organic lobes and recessed coves
        val a1 = 0.09f + rng.nextFloat() * 0.05f
        val a2 = 0.09f + rng.nextFloat() * 0.05f
        val a3 = 0.06f + rng.nextFloat() * 0.04f
        val a4 = 0.035f + rng.nextFloat() * 0.03f
        val a5 = 0.025f + rng.nextFloat() * 0.02f

        val step = (2.0 * PI) / INK_POINTS
        for (i in 0 until INK_POINTS) {
            val theta = (i * step).toFloat()
            cosTable[i] = cos(theta)
            sinTable[i] = sin(theta)
            primaryLobes[i] =
                a1 * sin(2f * theta + p1) +
                a2 * sin(3f * theta + p2) +
                a3 * sin(5f * theta + p3) +
                a4 * sin(7f * theta + p4) +
                a5 * cos(9f * theta + p5)
            secondaryDrift[i] =
                0.045f * cos(4f * theta + p2) +
                0.030f * sin(6f * theta + p4)
        }

        // Distribute satellite droplets cleanly around the circumference ahead of advancing lobes
        val sectorStep = (2f * PI.toFloat()) / DROPLET_COUNT
        for (k in 0 until DROPLET_COUNT) {
            val angle = k * sectorStep + (rng.nextFloat() - 0.5f) * sectorStep * 0.65f
            dropCos[k] = cos(angle)
            dropSin[k] = sin(angle)
            dropBaseLobeFactor[k] = (
                1f +
                    a1 * sin(2f * angle + p1) +
                    a2 * sin(3f * angle + p2) +
                    a3 * sin(5f * angle + p3) +
                    a4 * sin(7f * angle + p4) +
                    a5 * cos(9f * angle + p5)
                ).coerceIn(0.68f, 1.38f)
            dropAppearT[k] = 0.08f + rng.nextFloat() * 0.30f
            dropLeadOffset[k] = 0.11f + rng.nextFloat() * 0.16f
            dropMaxRadiusDp[k] = 5f + rng.nextFloat() * 10f
        }
    }
}

/**
 * Full-screen hardware-accelerated snapshot host for the organic ink-splatter theme wipe.
 * Owns its animation CoroutineScope outside [DropTheme] so theme recompositions never cancel
 * or reset the active transition.
 */
@Composable
fun ThemeTransitionHost(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val captureLayer = rememberGraphicsLayer()

    var oldSnapshot by remember { mutableStateOf<ImageBitmap?>(null) }
    var transitionOrigin by remember { mutableStateOf(Offset.Zero) }
    var transitionRimColor by remember { mutableStateOf(Color.Transparent) }
    var transitionSeed by remember { mutableIntStateOf(0) }
    val progress = remember { Animatable(0f) }
    var activeJob by remember { mutableStateOf<Job?>(null) }

    val controller = remember {
        object : ThemeTransitionController {
            override fun triggerThemeTransition(
                originInRoot: Offset,
                rimColor: Color,
                durationMs: Int,
                onApplyTheme: () -> Unit
            ) {
                activeJob?.cancel()
                val safeDurationMs = durationMs.coerceIn(100, 5000)
                activeJob = scope.launch {
                    val captured = try {
                        captureLayer.toImageBitmap()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Throwable) {
                        null
                    }

                    if (captured == null) {
                        oldSnapshot = null
                        onApplyTheme()
                        return@launch
                    }

                    transitionOrigin = originInRoot
                    transitionRimColor = rimColor
                    transitionSeed += 1
                    oldSnapshot = captured
                    progress.snapTo(0f)
                    onApplyTheme()

                    // Wait one frame so the new theme is rendered underneath before wiping
                    withFrameNanos { }

                    try {
                        progress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = safeDurationMs,
                                easing = InkSpreadEasing
                            )
                        )
                    } finally {
                        oldSnapshot = null
                    }
                }
            }
        }
    }

    CompositionLocalProvider(LocalThemeTransitionController provides controller) {
        Box(modifier = modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        captureLayer.record {
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(captureLayer)
                    }
            ) {
                content()

                val snapshot = oldSnapshot
                if (snapshot != null && progress.value < 1f) {
                    OrganicInkSpreadOverlay(
                        oldSnapshot = snapshot,
                        origin = transitionOrigin,
                        progress = progress.value,
                        seed = transitionSeed,
                        rimColor = transitionRimColor
                    )
                }
            }
        }
    }
}

@Composable
private fun OrganicInkSpreadOverlay(
    oldSnapshot: ImageBitmap,
    origin: Offset,
    progress: Float,
    seed: Int,
    rimColor: Color
) {
    val waveTables = remember(seed) { InkWaveTables(seed) }
    val inkPath = remember { Path() }
    val androidInkPath = remember(inkPath) { inkPath.asAndroidPath() }
    val pointsX = remember { FloatArray(INK_POINTS) }
    val pointsY = remember { FloatArray(INK_POINTS) }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val t = progress.coerceIn(0f, 1f)
        if (t >= 1f) return@Canvas

        val width = size.width
        val height = size.height
        val ox = if (origin == Offset.Unspecified) width * 0.5f else origin.x.coerceIn(0f, width)
        val oy = if (origin == Offset.Unspecified) height * 0.5f else origin.y.coerceIn(0f, height)

        val dTopLeft = hypot(ox, oy)
        val dTopRight = hypot(width - ox, oy)
        val dBottomLeft = hypot(ox, height - oy)
        val dBottomRight = hypot(width - ox, height - oy)
        val maxCornerDist = max(max(dTopLeft, dTopRight), max(dBottomLeft, dBottomRight))

        // Calibrated sweep: covers all 4 corners cleanly right at t = 1.0 without rushing early
        val baseRadius = maxCornerDist * 1.12f * t
        val rampIn = (t / 0.08f).coerceIn(0f, 1f)
        val taperOut = 1f - ((t - 0.86f) / 0.14f).coerceIn(0f, 1f)
        val wobbleStrength = rampIn * taperOut
        val driftPhase = sin(t * PI.toFloat())

        val cosArr = waveTables.cosTable
        val sinArr = waveTables.sinTable
        val lobes = waveTables.primaryLobes
        val drift = waveTables.secondaryDrift

        for (i in 0 until INK_POINTS) {
            val factor = (1f + wobbleStrength * (lobes[i] + driftPhase * drift[i]))
                .coerceIn(0.62f, 1.42f)
            val r = (baseRadius * factor).coerceAtLeast(1f)
            pointsX[i] = ox + r * cosArr[i]
            pointsY[i] = oy + r * sinArr[i]
        }

        // Closed smooth Catmull-Rom -> Cubic Bezier loop (zero allocation per frame)
        inkPath.reset()
        inkPath.moveTo(pointsX[0], pointsY[0])
        for (i in 0 until INK_POINTS) {
            val p0 = if (i == 0) INK_POINTS - 1 else i - 1
            val p1 = i
            val p2 = if (i + 1 >= INK_POINTS) 0 else i + 1
            val p3 = if (i + 2 >= INK_POINTS) (i + 2) - INK_POINTS else i + 2

            val cp1x = pointsX[p1] + (pointsX[p2] - pointsX[p0]) / 6f
            val cp1y = pointsY[p1] + (pointsY[p2] - pointsY[p0]) / 6f
            val cp2x = pointsX[p2] - (pointsX[p3] - pointsX[p1]) / 6f
            val cp2y = pointsY[p2] - (pointsY[p3] - pointsY[p1]) / 6f

            inkPath.cubicTo(cp1x, cp1y, cp2x, cp2y, pointsX[p2], pointsY[p2])
        }
        inkPath.close()

        // Detached round satellite ink droplets popping ahead of the ink wave & getting absorbed cleanly
        if (t > 0.08f && t < 0.94f) {
            val dCos = waveTables.dropCos
            val dSin = waveTables.dropSin
            val dLobe = waveTables.dropBaseLobeFactor
            val dAppear = waveTables.dropAppearT
            val dLead = waveTables.dropLeadOffset
            val dRadDp = waveTables.dropMaxRadiusDp
            val endFade = 1f - ((t - 0.84f) / 0.10f).coerceIn(0f, 1f)

            for (k in 0 until DROPLET_COUNT) {
                val appearT = dAppear[k]
                if (t > appearT) {
                    val popT = ((t - appearT) / 0.13f).coerceIn(0f, 1f)
                    val popScale = 1f - (1f - popT) * (1f - popT)
                    val dropRadiusPx = dRadDp[k].dp.toPx() * popScale * endFade
                    if (dropRadiusPx > 0.6f) {
                        val overtakeFactor = (1f - ((t - appearT) * 1.18f)).coerceAtLeast(0.04f)
                        val dropMult = (dLobe[k] - 1f) * wobbleStrength + 1f + dLead[k] * overtakeFactor
                        val dropDist = baseRadius * dropMult
                        androidInkPath.addCircle(
                            ox + dropDist * dCos[k],
                            oy + dropDist * dSin[k],
                            dropRadiusPx,
                            AndroidPath.Direction.CW
                        )
                    }
                }
            }
        }

        clipPath(path = inkPath, clipOp = ClipOp.Difference) {
            drawImage(
                image = oldSnapshot,
                dstSize = IntSize(width.roundToInt(), height.roundToInt())
            )
        }

        if (rimColor.alpha > 0f && t > 0.01f && t < 0.94f) {
            val rimFade = 1f - ((t - 0.72f) / 0.22f).coerceIn(0f, 1f)
            drawPath(
                path = inkPath,
                color = rimColor.copy(alpha = 0.22f * rimFade),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = inkPath,
                color = rimColor.copy(alpha = 0.48f * rimFade),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}
