package com.ikykalok.Drop.ui.screens.settings

import android.graphics.Color as AndroidColor
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.InvertColors
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikykalok.Drop.domain.model.ThemeMode
import com.ikykalok.Drop.ui.theme.BrutalistInk
import com.ikykalok.Drop.ui.theme.DefaultThemeColor
import com.ikykalok.Drop.ui.theme.LocalThemeTransitionController
import com.ikykalok.Drop.ui.theme.NothingDarkTokens
import com.ikykalok.Drop.ui.theme.NothingDotMatrixFont
import com.ikykalok.Drop.ui.theme.NothingLightTokens
import com.ikykalok.Drop.ui.theme.NothingRed
import com.ikykalok.Drop.ui.theme.NotypeTokens
import com.ikykalok.Drop.ui.theme.SpecialEliteFontFamily
import com.ikykalok.Drop.ui.theme.isNothingTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeColorsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentMode = uiState.themeMode
    val isNothing = MaterialTheme.isNothingTheme
    val defaultArgb = remember { DefaultThemeColor.toArgb() }
    val selectedColorArgb = if (uiState.themeColorArgb == 0) defaultArgb else uiState.themeColorArgb
    val selectedColor = Color(selectedColorArgb)
    val isDynamic = uiState.dynamicColorEnabled && selectedColorArgb == defaultArgb
    val transitionController = LocalThemeTransitionController.current
    val fallbackRimColor = MaterialTheme.colorScheme.primary

    fun selectTheme(mode: ThemeMode, tapOrigin: Offset) {
        if (mode == currentMode) return
        val rimColor = when (mode) {
            ThemeMode.NEO_PASTEL -> BrutalistInk
            ThemeMode.NOTHING, ThemeMode.NOTHING_LIGHT -> NothingRed
            ThemeMode.NOTYPE -> NotypeTokens.FjordGreen
            ThemeMode.MONOCHROME, ThemeMode.MONOCHROME_OLED -> Color(0xFF808080)
            ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.AMOLED, ThemeMode.SYSTEM -> fallbackRimColor
        }
        val controller = transitionController
        if (controller != null) {
            controller.triggerThemeTransition(
                originInRoot = tapOrigin,
                rimColor = rimColor,
                onApplyTheme = { viewModel.setThemeMode(mode) }
            )
        } else {
            viewModel.setThemeMode(mode)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = if (isNothing) "THEME & COLOURS" else "Theme & Colours",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item(key = "theme_modes") {
                    Text(
                        text = "Theme Mode",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
                    )

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val cardWidth = ((maxWidth - 12.dp) / 2f).coerceAtLeast(120.dp)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                NeoPastelModeCard(
                                    modifier = Modifier.width(cardWidth),
                                    isSelected = currentMode == ThemeMode.NEO_PASTEL,
                                    onClick = { origin -> selectTheme(ThemeMode.NEO_PASTEL, origin) }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                NothingModeCard(
                                    modifier = Modifier.weight(1f),
                                    title = "NOTHING",
                                    darkPreview = true,
                                    isSelected = currentMode == ThemeMode.NOTHING,
                                    onClick = { origin -> selectTheme(ThemeMode.NOTHING, origin) }
                                )
                                NothingModeCard(
                                    modifier = Modifier.weight(1f),
                                    title = "NOTHING LIGHT",
                                    darkPreview = false,
                                    isSelected = currentMode == ThemeMode.NOTHING_LIGHT,
                                    onClick = { origin -> selectTheme(ThemeMode.NOTHING_LIGHT, origin) }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ThemeModeCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Follow system",
                                    icon = Icons.Rounded.BrightnessAuto,
                                    isSelected = currentMode == ThemeMode.SYSTEM,
                                    onClick = { origin -> selectTheme(ThemeMode.SYSTEM, origin) }
                                )
                                ThemeModeCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Light",
                                    icon = Icons.Rounded.LightMode,
                                    isSelected = currentMode == ThemeMode.LIGHT,
                                    onClick = { origin -> selectTheme(ThemeMode.LIGHT, origin) }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ThemeModeCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Dark",
                                    icon = Icons.Rounded.DarkMode,
                                    isSelected = currentMode == ThemeMode.DARK,
                                    onClick = { origin -> selectTheme(ThemeMode.DARK, origin) }
                                )
                                ThemeModeCard(
                                    modifier = Modifier.weight(1f),
                                    title = "AMOLED",
                                    icon = Icons.Rounded.Contrast,
                                    isSelected = currentMode == ThemeMode.AMOLED,
                                    onClick = { origin -> selectTheme(ThemeMode.AMOLED, origin) }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ThemeModeCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Monochrome",
                                    icon = Icons.Rounded.InvertColors,
                                    isSelected = currentMode == ThemeMode.MONOCHROME,
                                    onClick = { origin -> selectTheme(ThemeMode.MONOCHROME, origin) }
                                )
                                ThemeModeCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Monochrome OLED",
                                    icon = Icons.Rounded.InvertColors,
                                    isSelected = currentMode == ThemeMode.MONOCHROME_OLED,
                                    onClick = { origin -> selectTheme(ThemeMode.MONOCHROME_OLED, origin) }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                NotypeModeCard(
                                    modifier = Modifier.width(cardWidth),
                                    isSelected = currentMode == ThemeMode.NOTYPE,
                                    onClick = { origin -> selectTheme(ThemeMode.NOTYPE, origin) }
                                )
                            }
                        }
                    }
                }

                item(key = "divider") {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                }

                item(key = "colour_palette") {
                    Text(
                        text = "Colour Palette",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(0.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            val isPaletteLocked =
                                currentMode == ThemeMode.NEO_PASTEL ||
                                    currentMode == ThemeMode.NOTHING ||
                                    currentMode == ThemeMode.NOTHING_LIGHT ||
                                    currentMode == ThemeMode.MONOCHROME ||
                                    currentMode == ThemeMode.MONOCHROME_OLED ||
                                    currentMode == ThemeMode.NOTYPE

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(enabled = !isPaletteLocked) {
                                        val nextDynamic = !isDynamic
                                        viewModel.setDynamicColorEnabled(nextDynamic)
                                        if (nextDynamic) {
                                            viewModel.setThemeColorArgb(defaultArgb)
                                        } else {
                                            viewModel.setThemeColorArgb(Color(0xFF1E88E5).toArgb())
                                        }
                                    }
                                    .padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                            .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Palette,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Dynamic",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isPaletteLocked) {
                                            Text(
                                                text = "Locked in current theme mode",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                Switch(
                                    checked = isDynamic && !isPaletteLocked,
                                    enabled = !isPaletteLocked,
                                    onCheckedChange = { checked ->
                                        viewModel.setDynamicColorEnabled(checked)
                                        if (checked) {
                                            viewModel.setThemeColorArgb(defaultArgb)
                                        } else {
                                            viewModel.setThemeColorArgb(Color(0xFF1E88E5).toArgb())
                                        }
                                    }
                                )
                            }

                            AnimatedVisibility(visible = !isDynamic && !isPaletteLocked) {
                                HueColorPicker(
                                    initialColor = if (selectedColorArgb == defaultArgb) Color(0xFF1E88E5) else selectedColor,
                                    onColorCommit = { color ->
                                        viewModel.setDynamicColorEnabled(false)
                                        viewModel.setThemeColorArgb(color.toArgb())
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeModeTileFrame(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    borderWidth: Dp,
    borderColor: Color,
    onClickWithOrigin: (Offset) -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    var rootPos by remember { mutableStateOf(Offset.Zero) }
    var tileSize by remember { mutableStateOf(IntSize.Zero) }
    var lastTouchInRoot by remember { mutableStateOf<Offset?>(null) }

    Box(
        modifier = modifier
            .height(106.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(backgroundColor)
            .border(borderWidth, borderColor, RoundedCornerShape(22.dp))
            .onGloballyPositioned { coords ->
                rootPos = coords.positionInRoot()
                tileSize = coords.size
            }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val down = event.changes.firstOrNull { it.pressed }
                        if (down != null) {
                            lastTouchInRoot = rootPos + down.position
                        }
                    }
                }
            }
            .clickable {
                val origin = lastTouchInRoot ?: Offset(
                    rootPos.x + tileSize.width / 2f,
                    rootPos.y + tileSize.height / 2f
                )
                lastTouchInRoot = null
                onClickWithOrigin(origin)
            }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
private fun NeoPastelModeCard(
    modifier: Modifier = Modifier,
    isSelected: Boolean,
    onClick: (Offset) -> Unit
) {
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) 2.5.dp else 1.5.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "neoPastelBorderWidth"
    )
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val bgColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val dotInk = Color(0xFF141310)

    ThemeModeTileFrame(
        modifier = modifier,
        backgroundColor = bgColor,
        borderWidth = borderWidth,
        borderColor = borderColor,
        onClickWithOrigin = onClick
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.height(30.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFDF097))
                            .border(1.5.dp, dotInk, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEADDFF))
                            .border(1.5.dp, dotInk, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFD9D2))
                            .border(1.5.dp, dotInk, CircleShape)
                    )
                }
            }
            Text(
                text = "Neo Pastel",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun NothingModeCard(
    modifier: Modifier = Modifier,
    title: String,
    darkPreview: Boolean,
    isSelected: Boolean,
    onClick: (Offset) -> Unit,
) {
    val previewTokens = if (darkPreview) NothingDarkTokens else NothingLightTokens
    ThemeModeTileFrame(
        modifier = modifier,
        backgroundColor = previewTokens.surface1,
        borderWidth = if (isSelected) 2.5.dp else 1.5.dp,
        borderColor = if (isSelected) NothingRed else previewTokens.border,
        onClickWithOrigin = onClick
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .height(30.dp)
                    .clip(CircleShape)
                    .background(previewTokens.canvas)
                    .border(1.dp, previewTokens.border, CircleShape)
                    .padding(horizontal = 12.dp)
            ) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(NothingRed))
                Text(
                    text = "OS",
                    fontFamily = NothingDotMatrixFont,
                    fontSize = 13.sp,
                    letterSpacing = 1.4.sp,
                    color = previewTokens.textPrimary
                )
            }
            Text(
                text = title,
                fontFamily = NothingDotMatrixFont,
                fontSize = 13.sp,
                letterSpacing = 1.sp,
                color = previewTokens.textPrimary
            )
        }
    }
}

@Composable
private fun ThemeModeCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: (Offset) -> Unit,
) {
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) 2.5.dp else 1.5.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "borderWidth"
    )
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val bgColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    ThemeModeTileFrame(
        modifier = modifier,
        backgroundColor = bgColor,
        borderWidth = borderWidth,
        borderColor = borderColor,
        onClickWithOrigin = onClick
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun NotypeModeCard(
    modifier: Modifier = Modifier,
    isSelected: Boolean,
    onClick: (Offset) -> Unit
) {
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) 2.5.dp else 1.5.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "notypeBorderWidth"
    )
    val borderColor = if (isSelected) NotypeTokens.FjordGreen else NotypeTokens.InkOutline
    val bgColor = if (isSelected) NotypeTokens.CardPaper else NotypeTokens.PaperCanvas

    ThemeModeTileFrame(
        modifier = modifier,
        backgroundColor = bgColor,
        borderWidth = borderWidth,
        borderColor = borderColor,
        onClickWithOrigin = onClick
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Iconic Notype miniature cream pill + 5-bar waveform (4 ink + 1 Fjord Green)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .height(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NotypeTokens.CardPaper)
                    .border(1.dp, NotypeTokens.InkOutline.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp)
            ) {
                val barHeights = listOf(8.dp, 14.dp, 18.dp, 11.dp, 15.dp)
                barHeights.forEachIndexed { idx, h ->
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(h)
                            .clip(CircleShape)
                            .background(if (idx == 4) NotypeTokens.FjordGreen else NotypeTokens.InkPrimary)
                    )
                }
            }
            Text(
                text = "NoType Ink",
                fontFamily = SpecialEliteFontFamily,
                fontSize = 14.sp,
                color = if (isSelected) NotypeTokens.FjordGreen else NotypeTokens.InkPrimary
            )
        }
    }
}

@Composable
private fun HueColorPicker(
    initialColor: Color,
    onColorCommit: (Color) -> Unit,
) {
    var hsv by remember {
        val h = FloatArray(3)
        AndroidColor.colorToHSV(initialColor.toArgb(), h)
        mutableStateOf(h)
    }
    LaunchedEffect(initialColor) {
        val currentC = AndroidColor.HSVToColor(hsv)
        if (currentC != initialColor.toArgb()) {
            val h = FloatArray(3)
            AndroidColor.colorToHSV(initialColor.toArgb(), h)
            hsv = h
        }
    }
    var hue by remember { mutableFloatStateOf(hsv[0]) }
    var saturation by remember { mutableFloatStateOf(hsv[1]) }
    var value by remember { mutableFloatStateOf(hsv[2]) }
    LaunchedEffect(hsv) {
        hue = hsv[0]
        saturation = hsv[1]
        value = hsv[2]
    }
    val previewColor = Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, value)))
    val hueBrush = remember {
        Brush.horizontalGradient(
            colors = listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)
        )
    }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(previewColor)
                .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
        )
        Text(
            text = "Hue",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(hueBrush),
            contentAlignment = Alignment.CenterStart
        ) {
            Slider(
                value = hue,
                onValueChange = { hue = it },
                onValueChangeFinished = {
                    hsv = floatArrayOf(hue, saturation, value)
                    onColorCommit(Color(AndroidColor.HSVToColor(hsv)))
                },
                valueRange = 0f..360f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
