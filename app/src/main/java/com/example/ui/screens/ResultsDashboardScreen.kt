package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ml.CardioMlEngine
import com.example.data.model.CardioAssessmentDoc
import com.example.data.model.RiskCategory
import com.example.data.model.ShapContribution
import com.example.ui.components.GlassCard
import com.example.ui.components.HoloAnatomyContainer
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.components.RiskBadge
import com.example.ui.components.riskColor
import com.example.ui.theme.BrightElectricBlue
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassWhiteStrong
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.RiskHigh
import com.example.ui.theme.RiskLow
import com.example.ui.theme.RiskModerate
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftLavenderBlue
import com.example.ui.theme.SoftVioletAccent
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceTrack
import com.example.ui.theme.TextOnBlue
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun ResultsDashboardScreen(
    assessment: CardioAssessmentDoc?,
    onStartNewAssessment: () -> Unit,
    onExplainWithAi: (CardioAssessmentDoc) -> Unit,
    onOpenRecommendations: () -> Unit,
    onNavigateBack: () -> Unit
) {
    BackHandler { onNavigateBack() }

    if (assessment == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GlassCard(
                modifier = Modifier.widthIn(max = 420.dp),
                glowAccent = true
            ) {
                Text(
                    text = "Үнэлгээ хийгдээгүй байна",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryText
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Үзүүлэлтүүдээ оруулж шинжилгээ хийнэ үү.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onStartNewAssessment,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrightElectricBlue,
                        contentColor = TextOnBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Үнэлгээ эхлүүлэх")
                }
            }
        }
        return
    }

    val prediction = remember(assessment) { CardioMlEngine.reconstructFromDoc(assessment) }
    val statusColor = riskColor(prediction.riskCategory)
    val isUrgentBp = assessment.systolicBp >= 180 || assessment.diastolicBp >= 120

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(modifier = Modifier.widthIn(max = 960.dp)) {
            val isWide = maxWidth >= 720.dp

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Clean Minimal Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = GlassWhiteStrong,
                            border = BorderStroke(1.dp, Color.White),
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(5.dp, CircleShape)
                        ) {
                            IconButton(
                                onClick = onNavigateBack,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Буцах",
                                    tint = PrimaryText
                                )
                            }
                        }
                        Text(
                            text = "Үр дүн",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryText
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = GlassWhiteStrong,
                        border = BorderStroke(1.dp, Color.White),
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(5.dp, CircleShape)
                    ) {
                        IconButton(
                            onClick = onStartNewAssessment,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Шинэ үнэлгээ",
                                tint = BrightElectricBlue
                            )
                        }
                    }
                }

                // Urgent BP alert if >= 180/120
                if (isUrgentBp) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = RiskHigh.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, RiskHigh),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = RiskHigh
                            )
                            Text(
                                text = "Даралт хэт өндөр (${assessment.systolicBp}/${assessment.diastolicBp}). Яаралтай эмчид хандана уу.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PrimaryText
                            )
                        }
                    }
                }

                // Hero: Animated Glass Heart + Risk Score
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HoloAnatomyContainer(
                            statusColor = statusColor,
                            statusLabel = prediction.riskCategory.badgeMn,
                            pulseMetricText = "${assessment.systolicBp}/${assessment.diastolicBp} мм.муб",
                            modifier = Modifier.weight(0.95f)
                        )
                        RiskScoreCard(
                            predictedClass = prediction.predictedClass,
                            probability = prediction.probability,
                            riskCategory = prediction.riskCategory,
                            statusColor = statusColor,
                            modifier = Modifier.weight(1.05f)
                        )
                    }
                } else {
                    HoloAnatomyContainer(
                        statusColor = statusColor,
                        statusLabel = prediction.riskCategory.badgeMn,
                        pulseMetricText = "${assessment.systolicBp}/${assessment.diastolicBp} мм.муб",
                        modifier = Modifier.fillMaxWidth()
                    )
                    RiskScoreCard(
                        predictedClass = prediction.predictedClass,
                        probability = prediction.probability,
                        riskCategory = prediction.riskCategory,
                        statusColor = statusColor,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Key Health Indicators (Clean 2x2 Frosted Glass Cards matching the reference)
                val bpTint = when {
                    assessment.systolicBp >= 140 || assessment.diastolicBp >= 90 -> RiskHigh
                    assessment.systolicBp >= 130 || assessment.diastolicBp >= 85 -> RiskModerate
                    else -> RiskLow
                }
                val bmiTint = when {
                    assessment.bmi >= 30.0 -> RiskHigh
                    assessment.bmi >= 25.0 || assessment.bmi < 18.5 -> RiskModerate
                    else -> RiskLow
                }
                val cholTint = levelTint(assessment.cholesterolLevel.toInt())
                val glucTint = levelTint(assessment.glucoseLevel.toInt())

                val indicators = listOf(
                    DashboardIndicatorUi(
                        title = "Цусны даралт",
                        value = "${assessment.systolicBp}/${assessment.diastolicBp}",
                        unit = "мм.муб",
                        icon = Icons.Rounded.MonitorHeart,
                        iconTint = BrightElectricBlue,
                        iconBg = SoftLavenderBlue,
                        statusDot = bpTint
                    ),
                    DashboardIndicatorUi(
                        title = "БЖИ (BMI)",
                        value = String.format(Locale.US, "%.1f", assessment.bmi),
                        unit = "${assessment.heightCm} см",
                        icon = Icons.Rounded.Speed,
                        iconTint = SoftVioletAccent,
                        iconBg = SoftVioletAccent.copy(alpha = 0.14f),
                        statusDot = bmiTint
                    ),
                    DashboardIndicatorUi(
                        title = "Холестерин",
                        value = cholText(assessment.cholesterolLevel.toInt()),
                        unit = "Түвшин ${assessment.cholesterolLevel}",
                        icon = Icons.Rounded.Science,
                        iconTint = BrightElectricBlue,
                        iconBg = SoftLavenderBlue,
                        statusDot = cholTint
                    ),
                    DashboardIndicatorUi(
                        title = "Сахар",
                        value = cholText(assessment.glucoseLevel.toInt()),
                        unit = "Түвшин ${assessment.glucoseLevel}",
                        icon = Icons.Rounded.WaterDrop,
                        iconTint = SoftVioletAccent,
                        iconBg = SoftVioletAccent.copy(alpha = 0.14f),
                        statusDot = glucTint
                    )
                )

                val cols = if (isWide) 4 else 2
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("key_health_indicators_section"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Гол үзүүлэлтүүд",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = PrimaryText
                    )
                    indicators.chunked(cols).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { item ->
                                CleanGlassIndicatorCard(
                                    item = item,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // SHAP Values Card (Clean, minimal; tap row for explanation)
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Нөлөөлсөн хүчин зүйлс (SHAP)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryText
                        )
                        Text(
                            text = "XAI",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BrightElectricBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val maxAbs = prediction.shapContributions.maxOfOrNull { abs(it.shapValue) }?.coerceAtLeast(0.25) ?: 1.0
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        prediction.shapContributions.forEach { shap ->
                            ShapBarRow(item = shap, maxAbs = maxAbs)
                        }
                    }
                }

                // Primary AI CTA
                Button(
                    onClick = { onExplainWithAi(assessment) },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrightElectricBlue,
                        contentColor = TextOnBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("explain_with_ai_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = TextOnBlue
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI-аар тайлбарлуулах",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenRecommendations,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = BrightElectricBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Зөвлөмж", color = PrimaryText)
                    }
                    OutlinedButton(
                        onClick = onStartNewAssessment,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = SoftVioletAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Дахин үнэлэх", color = PrimaryText)
                    }
                }

                MedicalDisclaimerBanner()

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun RiskScoreCard(
    predictedClass: Int,
    probability: Double,
    riskCategory: RiskCategory,
    statusColor: Color,
    modifier: Modifier = Modifier
) {
    val pct = (probability * 100).roundToInt()
    val animatedFill by animateFloatAsState(
        targetValue = probability.toFloat().coerceIn(0.05f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "riskScoreBar"
    )

    GlassCard(
        modifier = modifier.testTag("risk_score_card"),
        cornerRadius = 26.dp,
        glowAccent = true
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Эрсдэлийн оноо",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryText
            )
            RiskBadge(riskCategory = riskCategory)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "$pct",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 40.sp
                    ),
                    color = PrimaryText
                )
                Text(
                    text = "%",
                    style = MaterialTheme.typography.titleLarge,
                    color = SecondaryText,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }

            Text(
                text = if (predictedClass == 1) "cardio = 1" else "cardio = 0",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = statusColor,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        RiskSpectrumBars(
            probability = animatedFill,
            accentColor = statusColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(SurfaceTrack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFill)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(ElectricCobalt, BrightElectricBlue, statusColor)
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "ML магадлал (10 жилийн эмнэлзүйн оноо биш)",
            style = MaterialTheme.typography.labelSmall,
            color = SecondaryText
        )
    }
}

@Composable
private fun RiskSpectrumBars(
    probability: Float,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barCount = 16
        val gap = 6.dp.toPx()
        val barWidth = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(3.dp.toPx())
        val activeIndex = ((probability * barCount).roundToInt() - 1).coerceIn(0, barCount - 1)
        val heights = listOf(
            0.35f, 0.44f, 0.52f, 0.62f, 0.72f, 0.80f,
            0.88f, 0.94f, 0.96f, 0.90f, 0.82f, 0.74f,
            0.66f, 0.58f, 0.50f, 0.42f
        )

        for (i in 0 until barCount) {
            val hRatio = heights[i % heights.size]
            val barH = size.height * hRatio
            val left = i * (barWidth + gap)
            val top = size.height - barH
            val barColor = when {
                i == activeIndex -> accentColor
                i < activeIndex -> BrightElectricBlue.copy(alpha = 0.70f)
                else -> SurfaceTrack
            }
            drawRoundRect(
                color = barColor,
                topLeft = Offset(left, top),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

private data class DashboardIndicatorUi(
    val title: String,
    val value: String,
    val unit: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color,
    val statusDot: Color
)

@Composable
private fun CleanGlassIndicatorCard(
    item: DashboardIndicatorUi,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        cornerRadius = 24.dp,
        glowAccent = true,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = item.iconBg,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = item.iconTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(item.statusDot)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.labelSmall,
            color = SecondaryText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = item.value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = PrimaryText,
                maxLines = 1
            )
            Text(
                text = item.unit,
                style = MaterialTheme.typography.labelSmall,
                color = SecondaryText,
                modifier = Modifier.padding(bottom = 2.dp),
                maxLines = 1
            )
        }
    }
}

private fun levelTint(level: Int): Color = when (level) {
    1 -> RiskLow
    2 -> RiskModerate
    else -> RiskHigh
}

@Composable
private fun ShapBarRow(
    item: ShapContribution,
    maxAbs: Double
) {
    var expanded by remember { mutableStateOf(false) }
    val isPositive = item.shapValue >= 0.0
    val barColor = if (isPositive) RiskHigh else RiskLow
    val fraction = (abs(item.shapValue) / maxAbs).toFloat().coerceIn(0.08f, 1f)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceSubtle.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, GlassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.labelMn,
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryText
                    )
                    Text(
                        text = item.valueDisplayMn,
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryText,
                        maxLines = 1
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = String.format(Locale.US, "%+.2f", item.shapValue),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = barColor
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = "Дэлгэрэнгүй",
                        tint = SecondaryText,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(topStart = 999.dp, bottomStart = 999.dp))
                        .background(SurfaceTrack),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    if (!isPositive) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(RiskLow)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(12.dp)
                        .background(BrightElectricBlue.copy(alpha = 0.55f))
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(topEnd = 999.dp, bottomEnd = 999.dp))
                        .background(SurfaceTrack),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (isPositive) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(RiskHigh)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Text(
                    text = item.explanationMn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

private fun cholText(level: Int): String = when (level) {
    1 -> "Хэвийн"
    2 -> "Дээгүүр"
    else -> "Өндөр"
}
