package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.RiskCategory
import com.example.ui.theme.BrightElectricBlue
import com.example.ui.theme.CardFrosted
import com.example.ui.theme.CardFrostedSolid
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassWhiteStrong
import com.example.ui.theme.HoloCyanLight
import com.example.ui.theme.HoloLensDark
import com.example.ui.theme.IceCanvasBottom
import com.example.ui.theme.IceCanvasMid
import com.example.ui.theme.IceCanvasTop
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.RiskHigh
import com.example.ui.theme.RiskLow
import com.example.ui.theme.RiskModerate
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftLavenderBlue
import com.example.ui.theme.SoftVioletAccent
import com.example.ui.theme.TextOnBlue

@Composable
fun MedicalGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(IceCanvasTop, IceCanvasMid, IceCanvasBottom)
                )
            )
    ) {
        // Silky ambient atmospheric glow without cluttered grid lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CyanGlow.copy(alpha = 0.14f),
                        BrightElectricBlue.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.28f),
                    radius = size.maxDimension * 0.52f
                ),
                radius = size.maxDimension * 0.52f,
                center = Offset(size.width * 0.5f, size.height * 0.28f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SoftVioletAccent.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.72f),
                    radius = size.maxDimension * 0.42f
                ),
                radius = size.maxDimension * 0.42f,
                center = Offset(size.width * 0.85f, size.height * 0.72f)
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    borderColor: Color = GlassBorder,
    glowAccent: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier.shadow(
            elevation = if (glowAccent) 10.dp else 5.dp,
            shape = shape,
            ambientColor = BrightElectricBlue.copy(alpha = 0.09f),
            spotColor = BrightElectricBlue.copy(alpha = 0.08f)
        ),
        shape = shape,
        color = if (glowAccent) GlassWhiteStrong else CardFrosted,
        border = BorderStroke(1.dp, if (glowAccent) GlassBorderBright else borderColor)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun ZurheeBrandLogo(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 36.dp else 40.dp)
                .clip(CircleShape)
                .background(SoftLavenderBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MonitorHeart,
                contentDescription = "ZURHEE MED лого",
                tint = BrightElectricBlue,
                modifier = Modifier.size(if (compact) 19.dp else 21.dp)
            )
        }
        Text(
            text = "Зүрхээ мэд",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = PrimaryText
        )
    }
}

@Composable
fun EcgWaveformCanvas(
    modifier: Modifier = Modifier,
    lineColor: Color = TextOnBlue
) {
    val transition = rememberInfiniteTransition(label = "ecg")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ecgPhase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val midY = h * 0.56f
        val points = listOf(
            0.00f to 0.0f,
            0.12f to 0.0f,
            0.18f to -0.14f,
            0.24f to 0.0f,
            0.30f to 0.22f,
            0.36f to -0.72f,
            0.42f to 0.48f,
            0.48f to -0.12f,
            0.55f to 0.0f,
            0.66f to -0.24f,
            0.76f to 0.0f,
            0.84f to -0.14f,
            0.90f to 0.0f,
            1.00f to 0.0f
        )
        val path = Path()
        points.forEachIndexed { idx, (px, py) ->
            val x = px * w
            val y = midY + py * h * 0.58f
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = lineColor.copy(alpha = 0.92f),
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
        val dotX = w * phase
        val dotIndex = (phase * (points.size - 1)).toInt().coerceIn(0, points.lastIndex)
        val dotY = midY + points[dotIndex].second * h * 0.58f
        drawCircle(
            color = lineColor.copy(alpha = 0.30f),
            radius = 5.dp.toPx(),
            center = Offset(dotX, dotY)
        )
        drawCircle(
            color = lineColor,
            radius = 2.4.dp.toPx(),
            center = Offset(dotX, dotY)
        )
    }
}

@Composable
fun DemoModeBadge(
    modifier: Modifier = Modifier,
    label: String = "Демо ML"
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = SoftLavenderBlue,
        border = BorderStroke(1.dp, Color.White)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Science,
                contentDescription = null,
                tint = BrightElectricBlue,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = ElectricCobalt
            )
        }
    }
}

@Composable
fun RiskBadge(
    riskCategory: RiskCategory,
    modifier: Modifier = Modifier
) {
    val color = riskColor(riskCategory)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = riskCategory.badgeMn,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
    }
}

fun riskColor(riskCategory: RiskCategory): Color = when (riskCategory) {
    RiskCategory.LOW -> RiskLow
    RiskCategory.MODERATE -> RiskModerate
    RiskCategory.HIGH -> RiskHigh
}

@Composable
fun MedicalDisclaimerBanner(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CardFrosted,
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(RiskModerate)
            )
            Text(
                text = "ML таамаглал бөгөөд эмчийн оношийг орлохгүй.",
                style = MaterialTheme.typography.bodyMedium,
                color = SecondaryText
            )
        }
    }
}

/**
 * Animated glass-style heart centerpiece matching the clean Pulse Heart Care UI reference:
 * breathing crystal heart orb, subtle ambient glow, white anatomical nodes, and a floating
 * translucent frosted-glass telemetry card with live ECG waveform.
 */
@Composable
fun GlassHeartShowcase(
    overlayLabel: String,
    overlayValue: String,
    overlayUnit: String = "",
    statusColor: Color = BrightElectricBlue,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "glassHeart")
    val heartbeatScale by transition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.032f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heartbeatScale"
    )
    val haloAlpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.60f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloAlpha"
    )

    BoxWithConstraints(modifier = modifier.testTag("holo_anatomy_container")) {
        val orbSize = if (maxWidth < 360.dp) 212.dp else if (maxWidth < 520.dp) 244.dp else 264.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(orbSize + 24.dp),
            contentAlignment = Alignment.Center
        ) {
            // Soft luminous ambient halo behind the glass heart
            Canvas(modifier = Modifier.size(orbSize + 24.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            CyanGlow.copy(alpha = 0.30f * haloAlpha),
                            BrightElectricBlue.copy(alpha = 0.16f * haloAlpha),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.52f
                    ),
                    radius = size.minDimension * 0.52f,
                    center = center
                )
            }

            // Breathing crystal-glass medallion containing the anatomical heart
            Box(
                modifier = Modifier
                    .size(orbSize)
                    .graphicsLayer {
                        scaleX = heartbeatScale
                        scaleY = heartbeatScale
                    }
                    .shadow(
                        elevation = 18.dp,
                        shape = CircleShape,
                        ambientColor = BrightElectricBlue.copy(alpha = 0.22f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(ElectricCobalt.copy(alpha = 0.78f), HoloLensDark)
                        )
                    )
                    .border(
                        width = 2.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.95f),
                                HoloCyanLight.copy(alpha = 0.80f),
                                Color.White.copy(alpha = 0.75f)
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_anatomical_heart),
                    contentDescription = "Зүрхний анатомийн дүрслэл",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )

                // Subtle top-left glass specular reflection sheen
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.Transparent,
                                Color.Transparent
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width * 0.65f, size.height * 0.65f)
                        )
                    )
                }

                // Clean white anatomical marker nodes
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(x = 12.dp, y = 28.dp)
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, HoloCyanLight, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = 24.dp, y = (-10).dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, BrightElectricBlue, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(x = 8.dp, y = (-20).dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, statusColor, CircleShape)
                )
            }

            // Floating Frosted Glass Telemetry Card overlapping lower-right of heart
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 10.dp, bottom = 6.dp)
                    .width(168.dp)
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = ElectricCobalt.copy(alpha = 0.20f)
                    ),
                shape = RoundedCornerShape(22.dp),
                color = Color(0x8A7BB2F5),
                border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.78f))
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x9E8EC4FF),
                                    Color(0x8A3B74E8)
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = overlayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = overlayValue,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            ),
                            color = TextOnBlue
                        )
                        if (overlayUnit.isNotEmpty()) {
                            Text(
                                text = overlayUnit,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.90f),
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                    }
                    EcgWaveformCanvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp),
                        lineColor = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun HoloAnatomyContainer(
    statusColor: Color,
    statusLabel: String,
    pulseMetricText: String,
    modifier: Modifier = Modifier
) {
    GlassHeartShowcase(
        overlayLabel = statusLabel,
        overlayValue = pulseMetricText.substringBefore(" "),
        overlayUnit = pulseMetricText.substringAfter(" ", ""),
        statusColor = statusColor,
        modifier = modifier
    )
}
