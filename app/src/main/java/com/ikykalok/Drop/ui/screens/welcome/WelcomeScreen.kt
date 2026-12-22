package com.ikykalok.Drop.ui.screens.welcome

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke as DrawStroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikykalok.Drop.R
import com.ikykalok.Drop.domain.model.ThemeMode
import com.ikykalok.Drop.ui.theme.NothingRed
import kotlinx.coroutines.launch

private val DARK_INK = Color(0xFF1C1C1B)
private val SUB_MUTED = Color(0xFF9B9B9B)
private val PURPLE_MASCOT = Color(0xFF7A6CF2)
private val TEAL_MASCOT = Color(0xFF1FB58C)
private val SALMON_MASCOT = Color(0xFFF2735B)
private val BUTTER_MASCOT = Color(0xFFF3C623)
private val HAND_FONT = FontFamily(Font(R.font.caveat))

private const val ONBOARDING_PAGES = 2

@Immutable
private data class OnboardingLook(
    val mode: ThemeMode,
    val cardTint: Color,
    val mascotColor: Color,
    val chipText: String,
    val bodyText: String,
    val title: String,
    val subtitle: String,
    val kind: Int,
    val isDarkPreview: Boolean = false
)

private val ONBOARDING_LOOKS = listOf(
    OnboardingLook(
        mode = ThemeMode.LIGHT,
        cardTint = Color(0xFFECE8FE),
        mascotColor = PURPLE_MASCOT,
        chipText = "LIGHT",
        bodyText = "Bright pages.\nClean white paper.\nEasy daytime\nclarity.",
        title = "Daylight",
        subtitle = "Always light",
        kind = 1
    ),
    OnboardingLook(
        mode = ThemeMode.SYSTEM,
        cardTint = Color(0xFFFDDDD2),
        mascotColor = SALMON_MASCOT,
        chipText = "AUTO",
        bodyText = "Follows your phone.\nLight by day,\ndark by night.\nNothing to set.",
        title = "Auto",
        subtitle = "Matches your phone",
        kind = 0
    ),
    OnboardingLook(
        mode = ThemeMode.NOTHING_LIGHT,
        cardTint = Color(0xFFEBEBEF),
        mascotColor = DARK_INK,
        chipText = "NOTHING LIGHT",
        bodyText = "Pure stone white.\nSharp monochrome.\nIconic red sparks.\nZero clutter.",
        title = "Nothing Light",
        subtitle = "Crisp minimal light",
        kind = 3
    ),
    OnboardingLook(
        mode = ThemeMode.MONOCHROME,
        cardTint = Color(0xFFE6E6E8),
        mascotColor = Color(0xFF5A5A5E),
        chipText = "MONO",
        bodyText = "Zero distractions.\nClean ink & paper.\nPure grayscale\nfocus mode.",
        title = "Monochrome",
        subtitle = "Pure grayscale",
        kind = 1
    ),
    // Neo Pastel dead-center at index 4 (default initial page)
    OnboardingLook(
        mode = ThemeMode.NEO_PASTEL,
        cardTint = Color(0xFFFDF097),
        mascotColor = PURPLE_MASCOT,
        chipText = "NEO PASTEL",
        bodyText = "Warm cream canvas.\nSoft pastel pops.\nBold outlines.\nPlayful & crisp.",
        title = "Neo Pastel",
        subtitle = "Drop's signature look",
        kind = 4
    ),
    OnboardingLook(
        mode = ThemeMode.DARK,
        cardTint = Color(0xFFDDE9E1),
        mascotColor = TEAL_MASCOT,
        chipText = "DARK",
        bodyText = "Lights down low.\nEasy on the eyes\nfor late-night\nfile work.",
        title = "Midnight",
        subtitle = "Always dark",
        kind = 2,
        isDarkPreview = true
    ),
    OnboardingLook(
        mode = ThemeMode.AMOLED,
        cardTint = Color(0xFF1F2229),
        mascotColor = SALMON_MASCOT,
        chipText = "AMOLED",
        bodyText = "Pure obsidian black.\nDeep OLED contrast.\nSaves battery\nevery tap.",
        title = "Pitch Black",
        subtitle = "True OLED black",
        kind = 0,
        isDarkPreview = true
    ),
    OnboardingLook(
        mode = ThemeMode.NOTHING,
        cardTint = Color(0xFF1A1A1D),
        mascotColor = NothingRed,
        chipText = "NOTHING",
        bodyText = "Matte dark finish.\nStark white type.\nBold red accents.\nBuilt different.",
        title = "Nothing Dark",
        subtitle = "Dot-matrix obsidian",
        kind = 3,
        isDarkPreview = true
    ),
    OnboardingLook(
        mode = ThemeMode.MONOCHROME_OLED,
        cardTint = Color(0xFF171717),
        mascotColor = Color(0xFFB4B4B8),
        chipText = "MONO OLED",
        bodyText = "Ink-black screen.\nCrisp white lines.\nMinimal OLED\nprecision.",
        title = "Mono OLED",
        subtitle = "Black & white OLED",
        kind = 2,
        isDarkPreview = true
    )
)

@Composable
fun WelcomeScreen(
    onPreviewTheme: (ThemeMode?) -> Unit,
    onFinish: (ThemeMode) -> Unit
) {
    val pager = rememberPagerState { ONBOARDING_PAGES }
    val defaultIndex = remember {
        ONBOARDING_LOOKS.indexOfFirst { it.mode == ThemeMode.NEO_PASTEL }.coerceAtLeast(0)
    }
    val looksPager = rememberPagerState(initialPage = defaultIndex) { ONBOARDING_LOOKS.size }
    val scope = rememberCoroutineScope()
    val page = pager.currentPage
    val go = { to: Int ->
        scope.launch { pager.animateScrollToPage(to) }
        Unit
    }

    BackHandler(page > 0) { go(page - 1) }

    // Live theme preview: Screen 1 stays clean white/light; Screen 2 updates DropTheme live on swipe
    LaunchedEffect(page, looksPager.currentPage) {
        if (page == 0) {
            onPreviewTheme(ThemeMode.NEO_PASTEL)
        } else {
            onPreviewTheme(ONBOARDING_LOOKS[looksPager.currentPage].mode)
        }
    }

    DisposableEffect(Unit) {
        onDispose { onPreviewTheme(null) }
    }

    val activeLook = ONBOARDING_LOOKS[looksPager.currentPage]
    val targetCanvas = if (page == 0) Color.White else MaterialTheme.colorScheme.background
    val targetInk = if (page == 0) DARK_INK else MaterialTheme.colorScheme.onBackground
    val targetSub = if (page == 0) SUB_MUTED else MaterialTheme.colorScheme.onSurfaceVariant
    val targetButtonBg = if (page == 0) DARK_INK else MaterialTheme.colorScheme.primary
    val targetButtonFg = if (page == 0) Color.White else MaterialTheme.colorScheme.onPrimary

    val animatedCanvas = animateColorAsState(targetCanvas, tween(200), label = "onbCanvas").value
    val animatedInk = animateColorAsState(targetInk, tween(200), label = "onbInk").value
    val animatedSub = animateColorAsState(targetSub, tween(200), label = "onbSub").value
    val animatedBtnBg = animateColorAsState(targetButtonBg, tween(200), label = "onbBtnBg").value
    val animatedBtnFg = animateColorAsState(targetButtonFg, tween(200), label = "onbBtnFg").value

    val ctaLabel = if (page == 0) "Get started" else "That's my look"
    val footerLine = if (page == 0) {
        "No account needed. Everything stays on this phone."
    } else {
        "A good fit can change. Switch anytime in Settings."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(animatedCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            HorizontalPager(
                state = pager,
                modifier = Modifier.fillMaxSize()
            ) { index ->
                when (index) {
                    0 -> PageWelcome()
                    else -> PageLook(
                        looks = looksPager,
                        titleColor = animatedInk,
                        subtitleColor = animatedSub,
                        activeDotColor = if (activeLook.mode == ThemeMode.NOTHING || activeLook.mode == ThemeMode.NOTHING_LIGHT) {
                            NothingRed
                        } else {
                            SALMON_MASCOT
                        }
                    )
                }
            }

            if (page > 0) {
                IconButton(
                    onClick = { go(0) },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 8.dp, top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = animatedInk,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            if (page == 0) {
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
                        .clickable { onFinish(ThemeMode.NEO_PASTEL) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(top = 12.dp)
                .fillMaxWidth()
                .height(58.dp)
                .clip(CircleShape)
                .background(animatedBtnBg, CircleShape)
                .clickable {
                    if (page == 0) {
                        go(1)
                    } else {
                        onFinish(activeLook.mode)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = ctaLabel,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = animatedBtnFg,
                maxLines = 1
            )
        }

        Text(
            text = footerLine,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
            color = animatedSub,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 14.dp, start = 16.dp, end = 16.dp)
        )
    }
}

// ── 1. Welcome, with sticky notes ───────────────────────────────────────────────────────────────────────────────────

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

// ── 2. Which look suits you ─────────────────────────────────────────────────────────────────────────────────────────

@Composable
private fun PageLook(
    looks: PagerState,
    titleColor: Color,
    subtitleColor: Color,
    activeDotColor: Color
) {
    val look = ONBOARDING_LOOKS[looks.currentPage]
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(52.dp))
        Text(
            text = "Which Look\nSuits You?",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 31.sp,
                lineHeight = 38.sp,
                letterSpacing = (-0.8).sp
            ),
            color = titleColor,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(8.dp))

        HorizontalPager(
            state = looks,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 56.dp),
            pageSpacing = 12.dp
        ) { index ->
            val item = ONBOARDING_LOOKS[index]
            val cardText = if (item.isDarkPreview) Color.White else DARK_INK
            val cardBorder = if (item.mode == ThemeMode.NEO_PASTEL) DARK_INK else Color.Transparent

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 78.dp)
                        .fillMaxSize()
                        .background(item.cardTint, RoundedCornerShape(34.dp))
                        .then(
                            if (cardBorder != Color.Transparent) {
                                Modifier.border(2.dp, cardBorder, RoundedCornerShape(34.dp))
                            } else {
                                Modifier
                            }
                        )
                )
                LookMascot(
                    kind = item.kind,
                    bodyColor = item.mascotColor,
                    outlineInk = if (item.isDarkPreview) Color.White else DARK_INK,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .padding(top = 6.dp)
                )
                Column(
                    modifier = Modifier
                        .padding(top = 188.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.chipText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = DARK_INK,
                        modifier = Modifier
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                    Text(
                        text = item.bodyText,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            lineHeight = 25.sp
                        ),
                        color = cardText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 12.dp, start = 12.dp, end = 12.dp)
                    )
                }
            }
        }

        Text(
            text = look.title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                letterSpacing = (-0.4).sp
            ),
            color = titleColor,
            modifier = Modifier.padding(top = 10.dp)
        )
        Text(
            text = look.subtitle,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = subtitleColor,
            modifier = Modifier.padding(top = 2.dp)
        )

        Row(
            modifier = Modifier.padding(top = 14.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(ONBOARDING_LOOKS.size) { i ->
                val on = i == looks.currentPage
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(4.dp)
                        .width(if (on) 20.dp else 4.dp)
                        .background(
                            if (on) activeDotColor else subtitleColor.copy(alpha = 0.35f),
                            CircleShape
                        )
                )
            }
        }
    }
}

@Composable
private fun LookMascot(
    kind: Int,
    bodyColor: Color,
    outlineInk: Color,
    modifier: Modifier
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val d = density
        val line = 2.2f * d
        val cx = w / 2f
        val cy = h * 0.4f
        val r = if (kind == 1 || kind == 4) 0.2f * w * 0.62f else 0.17f * w * 0.62f
        val ink = DrawStroke(line, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val big = r * 1.55f

        // Legs
        drawPath(
            Path().apply {
                moveTo(cx - big * 0.35f, cy + big * 0.85f)
                lineTo(cx - big * 0.5f, h - 4 * d)
                lineTo(cx - big * 0.85f, h - 4 * d)
                moveTo(cx + big * 0.35f, cy + big * 0.85f)
                lineTo(cx + big * 0.55f, h - 9 * d)
                lineTo(cx + big * 0.9f, h - 9 * d)
            },
            outlineInk,
            style = ink
        )
        // Arms with open hands
        for (side in listOf(-1f, 1f)) {
            val hand = Offset(cx + side * big * 2.1f, cy - big * 0.45f)
            drawPath(
                Path().apply {
                    moveTo(cx + side * big * 0.85f, cy + big * 0.25f)
                    quadraticTo(cx + side * big * 1.8f, cy + big * 0.55f, hand.x, hand.y)
                },
                outlineInk,
                style = ink
            )
            drawCircle(Color.White, 6 * d, hand)
            drawCircle(outlineInk, 6 * d, hand, style = DrawStroke(1.6f * d))
            for (k in -1..1) {
                drawLine(
                    outlineInk,
                    Offset(hand.x + k * 3.5f * d, hand.y - 5 * d),
                    Offset(hand.x + k * 4.5f * d, hand.y - 10 * d),
                    1.6f * d,
                    StrokeCap.Round
                )
            }
        }

        // Body shape
        when (kind) {
            0 -> rotate(45f, Offset(cx, cy)) {
                drawRoundRect(
                    bodyColor,
                    Offset(cx - big * 0.8f, cy - big * 0.8f),
                    Size(big * 1.6f, big * 1.6f),
                    CornerRadius(big * 0.5f)
                )
            }
            1 -> {
                drawRoundRect(
                    bodyColor,
                    Offset(cx - big, cy - big * 0.7f),
                    Size(big * 2f, big * 1.75f),
                    CornerRadius(big * 0.55f)
                )
                for ((x, y, rr) in listOf(
                    Triple(-0.55f, -0.7f, 0.5f),
                    Triple(0f, -0.82f, 0.56f),
                    Triple(0.55f, -0.7f, 0.5f)
                )) {
                    drawCircle(bodyColor, rr * big, Offset(cx + x * big, cy + y * big))
                }
            }
            3 -> {
                // Rounded-square Nothing pill character
                drawRoundRect(
                    bodyColor,
                    Offset(cx - big * 0.95f, cy - big * 0.85f),
                    Size(big * 1.9f, big * 1.7f),
                    CornerRadius(big * 0.45f)
                )
            }
            4 -> {
                // Neo Pastel chunky rounded cloud-square with crisp black outline
                drawRoundRect(
                    bodyColor,
                    Offset(cx - big, cy - big * 0.75f),
                    Size(big * 2f, big * 1.75f),
                    CornerRadius(big * 0.5f)
                )
                drawRoundRect(
                    DARK_INK,
                    Offset(cx - big, cy - big * 0.75f),
                    Size(big * 2f, big * 1.75f),
                    CornerRadius(big * 0.5f),
                    style = DrawStroke(2.0f * d)
                )
            }
            else -> {
                val k = big * 1.2f
                val star = Path().apply {
                    moveTo(cx, cy - k)
                    quadraticTo(cx + 0.45f * k, cy - 0.45f * k, cx + k, cy)
                    quadraticTo(cx + 0.45f * k, cy + 0.45f * k, cx, cy + k)
                    quadraticTo(cx - 0.45f * k, cy + 0.45f * k, cx - k, cy)
                    quadraticTo(cx - 0.45f * k, cy - 0.45f * k, cx, cy - k)
                    close()
                }
                drawPath(star, bodyColor, style = DrawStroke(big * 0.35f, join = StrokeJoin.Round))
                drawPath(star, bodyColor)
            }
        }

        fun eye(c: Offset, rr: Float, lid: Boolean = false) {
            drawCircle(Color.White, rr, c)
            drawCircle(DARK_INK, rr, c, style = DrawStroke(1.6f * d))
            drawCircle(DARK_INK, rr * 0.52f, Offset(c.x + rr * 0.05f, c.y + rr * 0.1f))
            if (lid) {
                drawArc(bodyColor, 180f, 180f, true, Offset(c.x - rr, c.y - rr), Size(rr * 2, rr * 2))
                drawLine(DARK_INK, Offset(c.x - rr, c.y), Offset(c.x + rr, c.y), 1.6f * d, StrokeCap.Round)
            }
        }

        fun smile(c: Offset, rr: Float, smileColor: Color = DARK_INK) {
            drawPath(
                Path().apply {
                    moveTo(c.x - rr, c.y)
                    quadraticTo(c.x, c.y + rr * 1.1f, c.x + rr, c.y)
                },
                smileColor,
                style = DrawStroke(2.4f * d, cap = StrokeCap.Round)
            )
        }

        when (kind) {
            0 -> {
                eye(Offset(cx - big * 0.28f, cy - big * 0.1f), big * 0.3f)
                drawPath(
                    Path().apply {
                        moveTo(cx + big * 0.2f, cy - big * 0.08f)
                        quadraticTo(cx + big * 0.45f, cy - big * 0.32f, cx + big * 0.7f, cy - big * 0.08f)
                    },
                    DARK_INK,
                    style = ink
                )
                smile(Offset(cx + big * 0.1f, cy + big * 0.35f), big * 0.2f)
                val plane = Path().apply {
                    moveTo(cx + big * 3.2f, cy - big * 1.55f)
                    lineTo(cx + big * 2.1f, cy - big * 1.0f)
                    lineTo(cx + big * 2.55f, cy - big * 0.88f)
                    lineTo(cx + big * 2.45f, cy - big * 0.45f)
                    lineTo(cx + big * 2.8f, cy - big * 0.8f)
                    close()
                }
                drawPath(plane, Color(0xFFFCC9BA))
                drawPath(plane, outlineInk, style = DrawStroke(1.5f * d, join = StrokeJoin.Round))
                drawPath(
                    Path().apply {
                        moveTo(cx + big * 1.5f, cy - big * 1.7f)
                        quadraticTo(cx + big * 2.5f, cy - big * 2.05f, cx + big * 3.3f, cy - big * 1.85f)
                    },
                    outlineInk.copy(alpha = 0.5f),
                    style = DrawStroke(
                        1.3f * d,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(3 * d, 4 * d))
                    )
                )
            }
            1, 4 -> {
                eye(Offset(cx - big * 0.4f, cy), big * 0.38f)
                eye(Offset(cx + big * 0.4f, cy), big * 0.38f)
                smile(Offset(cx, cy + big * 0.55f), big * 0.12f)
            }
            3 -> {
                eye(Offset(cx - big * 0.38f, cy - big * 0.05f), big * 0.3f)
                eye(Offset(cx + big * 0.38f, cy - big * 0.05f), big * 0.3f)
                smile(Offset(cx, cy + big * 0.45f), big * 0.14f, Color.White)
            }
            else -> {
                eye(Offset(cx - big * 0.36f, cy), big * 0.26f, lid = true)
                eye(Offset(cx + big * 0.36f, cy), big * 0.26f, lid = true)
                smile(Offset(cx, cy + big * 0.42f), big * 0.14f)
            }
        }
    }
}
