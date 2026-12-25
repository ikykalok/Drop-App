package com.ikykalok.Drop.ui.screens.settings

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ikykalok.Drop.BuildConfig
import com.ikykalok.Drop.R
import com.ikykalok.Drop.ui.theme.dropColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val outlineColor = MaterialTheme.colorScheme.outline

    fun openUrl(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(context, "Could not open browser", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchUpiPayment() {
        val upiId = "7014180967@fam"
        val upiUri = Uri.parse("upi://pay?pa=$upiId&pn=Alok&cu=INR")
        val upiIntent = Intent(Intent.ACTION_VIEW, upiUri)
        try {
            context.startActivity(Intent.createChooser(upiIntent, "Pay with UPI"))
        } catch (_: ActivityNotFoundException) {
            copyUpiToClipboard(context, upiId)
        } catch (_: Exception) {
            copyUpiToClipboard(context, upiId)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "About",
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
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Header
            val logoRequest = remember {
                ImageRequest.Builder(context)
                    .data(R.drawable.ic_drop_logo)
                    .size(224)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = logoRequest,
                contentDescription = "Drop Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(24.dp))
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Drop",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Side-by-side Version & RELEASE pills
            val aboutDropColors = MaterialTheme.dropColors
            val isCuratedPaperOrMono = aboutDropColors.isNotype || aboutDropColors.isMonochrome || aboutDropColors.isNothing
            val versionPillBg = if (isCuratedPaperOrMono) MaterialTheme.colorScheme.primaryContainer else Color(0xFFFEF08A)
            val versionPillFg = if (isCuratedPaperOrMono) MaterialTheme.colorScheme.onPrimaryContainer else Color(0xFF1F1A1B)
            val releasePillBg = if (isCuratedPaperOrMono) MaterialTheme.colorScheme.secondaryContainer else Color(0xFFE9D5FF)
            val releasePillFg = if (isCuratedPaperOrMono) MaterialTheme.colorScheme.onSecondaryContainer else Color(0xFF1F1A1B)

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = versionPillBg,
                    border = BorderStroke(1.5.dp, outlineColor)
                ) {
                    Text(
                        text = BuildConfig.VERSION_NAME,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = versionPillFg,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = releasePillBg,
                    border = BorderStroke(1.5.dp, outlineColor)
                ) {
                    Text(
                        text = "RELEASE",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = releasePillFg,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // CONTRIBUTORS Section
            AboutSectionLabel(text = "CONTRIBUTORS")
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                val avatarRequest = remember {
                    ImageRequest.Builder(context)
                        .data(R.drawable.ic_contributor_avatar)
                        .size(160)
                        .crossfade(false)
                        .build()
                }
                AsyncImage(
                    model = avatarRequest,
                    contentDescription = "Contributor GitHub Profile",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, outlineColor, CircleShape)
                        .clickable { openUrl("https://github.com/ikykalok") }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // DEVELOPER Section
            AboutSectionLabel(text = "DEVELOPER")
            Spacer(modifier = Modifier.height(10.dp))
            AboutSectionCard(outlineColor = outlineColor) {
                AboutLinkRow(
                    title = "Website",
                    subtitle = "drop.itsalok.in",
                    iconBgColor = Color(0xFFE3F2FD),
                    outlineColor = outlineColor,
                    onClick = { openUrl("https://drop.itsalok.in") }
                ) {
                    val rowIconInk = if (isCuratedPaperOrMono) MaterialTheme.colorScheme.onSurface else Color(0xFF1F1A1B)
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = rowIconInk,
                        modifier = Modifier.size(22.dp)
                    )
                }

                AboutRowDivider()

                AboutLinkRow(
                    title = "GitHub",
                    subtitle = "github.com/ikykalok",
                    iconBgColor = Color(0xFFEDE7F6),
                    outlineColor = outlineColor,
                    onClick = { openUrl("https://github.com/ikykalok") }
                ) {
                    GitHubVectorIcon(modifier = Modifier.size(20.dp))
                }

                AboutRowDivider()

                AboutLinkRow(
                    title = "Instagram",
                    subtitle = "@ikyk.alok",
                    iconBgColor = Color(0xFFFCE4EC),
                    outlineColor = outlineColor,
                    onClick = { openUrl("https://instagram.com/ikyk.alok") }
                ) {
                    InstagramVectorIcon(modifier = Modifier.size(20.dp))
                }

                AboutRowDivider()

                AboutLinkRow(
                    title = "X (Twitter)",
                    subtitle = "@ikykAlok",
                    iconBgColor = Color(0xFFFFF8E1),
                    outlineColor = outlineColor,
                    onClick = { openUrl("https://x.com/ikykAlok") }
                ) {
                    XVectorIcon(modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // SUPPORT Section
            AboutSectionLabel(text = "SUPPORT")
            Spacer(modifier = Modifier.height(10.dp))
            AboutSectionCard(outlineColor = outlineColor) {
                AboutLinkRow(
                    title = "Buy Me a Coffee",
                    subtitle = "buymeacoffee.com/ikyk",
                    iconBgColor = Color(0xFFFFEDE0),
                    outlineColor = outlineColor,
                    onClick = { openUrl("https://buymeacoffee.com/ikyk") }
                ) {
                    val coffeeIconInk = if (isCuratedPaperOrMono) MaterialTheme.colorScheme.onSurface else Color(0xFF1F1A1B)
                    Icon(
                        imageVector = Icons.Default.LocalCafe,
                        contentDescription = null,
                        tint = coffeeIconInk,
                        modifier = Modifier.size(20.dp)
                    )
                }

                AboutRowDivider()

                AboutLinkRow(
                    title = "UPI",
                    subtitle = "7014180967@fam",
                    iconBgColor = Color(0xFFE0F2F1),
                    outlineColor = outlineColor,
                    onClick = { launchUpiPayment() }
                ) {
                    Text(
                        text = "BHIM\nUPI",
                        fontSize = 8.sp,
                        lineHeight = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isCuratedPaperOrMono) MaterialTheme.colorScheme.onSurface else Color(0xFF1F1A1B),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
        }
    }
}

private fun copyUpiToClipboard(context: Context, upiId: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("UPI ID", upiId))
    Toast.makeText(context, "UPI ID copied: $upiId", Toast.LENGTH_SHORT).show()
}

@Composable
private fun AboutSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp)
    )
}

@Composable
private fun AboutSectionCard(
    outlineColor: Color,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(2.dp, outlineColor),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            content()
        }
    }
}

@Composable
private fun AboutRowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    )
}

@Composable
private fun AboutLinkRow(
    title: String,
    subtitle: String,
    iconBgColor: Color,
    outlineColor: Color,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    val dropColors = MaterialTheme.dropColors
    val monoOrNothing = dropColors.isMonochrome || dropColors.isNothing || dropColors.isNotype
    val resolvedIconBg = if (monoOrNothing) MaterialTheme.colorScheme.surfaceVariant else iconBgColor
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(resolvedIconBg)
                .border(1.5.dp, outlineColor, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            iconContent()
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GitHubVectorIcon(modifier: Modifier = Modifier) {
    val path = androidx.compose.runtime.remember { Path() }
    val dropColors = MaterialTheme.dropColors
    val ink = if (dropColors.isMonochrome || dropColors.isNothing || dropColors.isNotype) MaterialTheme.colorScheme.onSurface else Color(0xFF1F1A1B)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        path.reset()
        path.apply {
            // Head + ears
            moveTo(w * 0.22f, h * 0.14f)
            lineTo(w * 0.34f, h * 0.24f)
            quadraticTo(w * 0.50f, h * 0.20f, w * 0.66f, h * 0.24f)
            lineTo(w * 0.78f, h * 0.14f)
            quadraticTo(w * 0.84f, h * 0.26f, w * 0.82f, h * 0.36f)
            quadraticTo(w * 0.88f, h * 0.48f, w * 0.82f, h * 0.62f)
            quadraticTo(w * 0.75f, h * 0.74f, w * 0.60f, h * 0.76f)
            lineTo(w * 0.62f, h * 0.90f)
            lineTo(w * 0.38f, h * 0.90f)
            lineTo(w * 0.40f, h * 0.76f)
            quadraticTo(w * 0.25f, h * 0.74f, w * 0.18f, h * 0.62f)
            quadraticTo(w * 0.12f, h * 0.48f, w * 0.18f, h * 0.36f)
            quadraticTo(w * 0.16f, h * 0.26f, w * 0.22f, h * 0.14f)
            close()
        }
        drawPath(path = path, color = ink)
    }
}

@Composable
private fun InstagramVectorIcon(modifier: Modifier = Modifier) {
    val dropColors = MaterialTheme.dropColors
    val ink = if (dropColors.isMonochrome || dropColors.isNothing || dropColors.isNotype) MaterialTheme.colorScheme.onSurface else Color(0xFF1F1A1B)
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * 0.11f, cap = StrokeCap.Round)
        val pad = size.minDimension * 0.08f
        drawRoundRect(
            color = ink,
            topLeft = Offset(pad, pad),
            size = Size(size.width - 2 * pad, size.height - 2 * pad),
            cornerRadius = CornerRadius(size.minDimension * 0.24f, size.minDimension * 0.24f),
            style = stroke
        )
        drawCircle(
            color = ink,
            radius = size.minDimension * 0.21f,
            center = Offset(size.width / 2f, size.height / 2f),
            style = stroke
        )
        drawCircle(
            color = ink,
            radius = size.minDimension * 0.06f,
            center = Offset(size.width * 0.73f, size.height * 0.27f)
        )
    }
}

@Composable
private fun XVectorIcon(modifier: Modifier = Modifier) {
    val dropColors = MaterialTheme.dropColors
    val ink = if (dropColors.isMonochrome || dropColors.isNothing || dropColors.isNotype) MaterialTheme.colorScheme.onSurface else Color(0xFF1F1A1B)
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.13f
        val pad = size.minDimension * 0.12f
        drawLine(
            color = ink,
            start = Offset(pad, pad),
            end = Offset(size.width - pad, size.height - pad),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = ink,
            start = Offset(size.width - pad, pad),
            end = Offset(pad, size.height - pad),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}
