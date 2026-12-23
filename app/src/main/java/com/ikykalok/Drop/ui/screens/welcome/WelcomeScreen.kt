package com.ikykalok.Drop.ui.screens.welcome

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke as DrawStroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikykalok.Drop.R

private val DARK_INK = Color(0xFF1C1C1B)
private val SUB_MUTED = Color(0xFF9B9B9B)
private val HAND_FONT = FontFamily(Font(R.font.caveat))

@Composable
fun WelcomeScreen(
    onFinish: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            PageWelcome()

            Text(
                text = "Skip",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = DARK_INK,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 12.dp, top = 8.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onFinish)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }

        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(top = 12.dp)
                .fillMaxWidth()
                .height(58.dp)
                .clip(CircleShape)
                .background(DARK_INK, CircleShape)
                .clickable(onClick = onFinish),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Get started",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                maxLines = 1
            )
        }

        Text(
            text = "No account needed. Everything stays on this phone.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
            color = SUB_MUTED,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 14.dp, start = 16.dp, end = 16.dp)
        )
    }
}

// ── Welcome, with sticky notes ──────────────────────────────────────────────────────────────────────────────────────

@Composable
private fun PageWelcome() {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight

        // Warm center radial glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                Brush.radialGradient(
                    listOf(Color(0x66FFC9B5), Color(0x40FFF0B8), Color.Transparent),
                    Offset(size.width * 0.5f, size.height * 0.66f),
                    size.width * 0.72f
                )
            )
        }

        Text(
            text = "Drop",
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 21.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp
            ),
            color = DARK_INK,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp)
        )

        // Top-left butter yellow sticky note + red pin + underline strokes
        StickyNote(
            fill = Color(0xFFFFF0B0),
            rot = -2f,
            modifier = Modifier
                .offset(x = (-8).dp, y = h * 0.03f)
                .size(112.dp, 124.dp),
            fold = true
        ) {
            Icon(
                imageVector = Icons.Default.PushPin,
                contentDescription = null,
                tint = Color(0xFFE5483B),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 50.dp, y = (-10).dp)
                    .size(24.dp)
                    .graphicsLayer { rotationZ = 22f }
            )
            HandwrittenNoteText(
                text = "Any format.\nZero effort.",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 18.dp, top = 40.dp)
            )
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 22.dp)
                    .size(74.dp, 8.dp)
            ) {
                for (k in 0..1) {
                    drawLine(
                        DARK_INK.copy(alpha = 0.3f),
                        Offset(0f, 2.dp.toPx() + k * 4.dp.toPx()),
                        Offset(size.width, 2.dp.toPx() + k * 3.dp.toPx()),
                        1.2.dp.toPx(),
                        StrokeCap.Round
                    )
                }
            }
        }

        // Top-right warm cream sticky note + purple paperclip + yellow star
        StickyNote(
            fill = Color(0xFFF6F3F0),
            rot = 4f,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 14.dp, y = h * 0.14f)
                .size(112.dp, 130.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AttachFile,
                contentDescription = null,
                tint = Color(0xFF6F6AA8),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 12.dp, y = (-8).dp)
                    .size(30.dp)
            )
            HandwrittenNoteText(
                text = "Converted in\none tap.",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 14.dp, top = 52.dp)
            )
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = Color(0xFFF0B429),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 18.dp, bottom = 14.dp)
                    .size(16.dp)
            )
        }

        // Bottom-left lavender sticky note + tape strip + heart outline
        StickyNote(
            fill = Color(0xFFE7E1F8),
            rot = -3f,
            modifier = Modifier
                .offset(x = (-14).dp, y = h * 0.68f)
                .size(110.dp, 118.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-7).dp)
                    .size(64.dp, 15.dp)
                    .graphicsLayer { rotationZ = -3f }
                    .background(Color(0xFFBBD3EE).copy(alpha = 0.8f), RoundedCornerShape(1.dp))
            )
            HandwrittenNoteText(
                text = "all your tools\nin one app.",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 22.dp, top = 22.dp)
            )
            Icon(
                imageVector = Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = Color(0xFF6F6AA8),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 36.dp, bottom = 14.dp)
                    .size(18.dp)
            )
        }

        // Bottom-right pastel pink sticky note + solid red heart
        StickyNote(
            fill = Color(0xFFFBD9D2),
            rot = 3f,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 16.dp, y = h * 0.72f)
                .size(112.dp, 108.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = Color(0xFFE5483B),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 12.dp, top = 8.dp)
                    .size(22.dp)
            )
            HandwrittenNoteText(
                text = "tiny files,\nbig relief.",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 14.dp, top = 44.dp)
            )
        }

        // Center Hero Headline
        Text(
            text = "Every file tool.\nAll on your phone.\n100% offline.",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 27.sp,
                lineHeight = 36.sp,
                letterSpacing = (-0.6).sp
            ),
            color = DARK_INK,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = h * 0.41f)
                .padding(horizontal = 24.dp)
        )

        // Hand-drawn looping downward arrow
        Canvas(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(x = 6.dp, y = h * 0.70f)
                .size(w * 0.34f, h * 0.27f)
        ) {
            val sx = size.width / 100f
            val sy = size.height / 150f
            fun p(x: Float, y: Float) = Offset(x * sx, y * sy)
            val st = DrawStroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            val ink = DARK_INK.copy(alpha = 0.78f)
            drawPath(
                Path().apply {
                    moveTo(p(100f, 6f).x, p(100f, 6f).y)
                    cubicTo(p(80f, 14f).x, p(80f, 14f).y, p(55f, 18f).x, p(55f, 18f).y, p(34f, 12f).x, p(34f, 12f).y)
                    cubicTo(p(14f, 7f).x, p(14f, 7f).y, p(14f, -2f).x, p(14f, -2f).y, p(26f, 0f).x, p(26f, 0f).y)
                    cubicTo(p(42f, 3f).x, p(42f, 3f).y, p(34f, 28f).x, p(34f, 28f).y, p(36f, 60f).x, p(36f, 60f).y)
                    cubicTo(p(37f, 90f).x, p(37f, 90f).y, p(38f, 112f).x, p(38f, 112f).y, p(40f, 144f).x, p(40f, 144f).y)
                },
                ink,
                style = st
            )
            val tip = p(40f, 146f)
            drawLine(ink, tip, p(26f, 128f), st.width, StrokeCap.Round)
            drawLine(ink, tip, p(54f, 126f), st.width, StrokeCap.Round)
        }
    }
}

@Composable
private fun StickyNote(
    fill: Color,
    rot: Float,
    modifier: Modifier,
    fold: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(3.dp)
    Box(
        modifier
            .graphicsLayer { rotationZ = rot }
            .shadow(3.dp, shape, ambientColor = Color(0x22000000), spotColor = Color(0x22000000))
            .clip(shape)
            .background(fill)
    ) {
        content()
        if (fold) {
            Canvas(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(22.dp)
            ) {
                drawPath(
                    Path().apply {
                        moveTo(size.width, 0f)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    },
                    Color(0xFFF2DC8A)
                )
            }
        }
    }
}

@Composable
private fun HandwrittenNoteText(text: String, modifier: Modifier) {
    Text(
        text = text,
        style = TextStyle(fontFamily = HAND_FONT, fontSize = 17.sp, lineHeight = 19.sp),
        color = DARK_INK.copy(alpha = 0.88f),
        modifier = modifier
    )
}
