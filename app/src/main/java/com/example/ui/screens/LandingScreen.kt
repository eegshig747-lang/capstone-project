package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CardioAssessmentDoc
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeartShowcase
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.components.riskColor
import com.example.ui.theme.BrightElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassWhiteStrong
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftLavenderBlue
import com.example.ui.theme.SoftVioletAccent
import com.example.ui.theme.TextOnBlue
import kotlin.math.roundToInt

@Composable
fun LandingScreen(
    latestAssessment: CardioAssessmentDoc?,
    onStartAssessment: () -> Unit,
    onOpenLatestResult: (String) -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenRecommendations: () -> Unit,
    onOpenProfile: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(modifier = Modifier.widthIn(max = 880.dp)) {
            val isWide = maxWidth >= 720.dp

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Minimal Header matching reference: 2-line title + [Avatar | +] capsule pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Зүрхээ мэд",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryText
                        )
                        Text(
                            text = "Зүрх судасны AI хяналт",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SecondaryText
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = GlassWhiteStrong,
                        border = BorderStroke(1.dp, Color.White),
                        modifier = Modifier.shadow(6.dp, RoundedCornerShape(999.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SoftLavenderBlue)
                                    .clickable(onClick = onOpenProfile),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "Профайл",
                                    tint = BrightElectricBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = onStartAssessment,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("header_assess_cta")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Шинэ үнэлгээ",
                                    tint = PrimaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Hero: Animated Glass Heart + 2 clean glass metric tiles
                val heartOverlayLabel = if (latestAssessment != null) "Цусны даралт" else "Зүрхний хяналт"
                val heartOverlayValue = if (latestAssessment != null) {
                    "${latestAssessment.systolicBp}/${latestAssessment.diastolicBp}"
                } else {
                    "Бэлэн"
                }
                val heartOverlayUnit = if (latestAssessment != null) "мм.муб" else ""
                val statusTint = latestAssessment?.let { riskColor(it.resolvedRiskCategory()) } ?: BrightElectricBlue

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassHeartShowcase(
                            overlayLabel = heartOverlayLabel,
                            overlayValue = heartOverlayValue,
                            overlayUnit = heartOverlayUnit,
                            statusColor = statusTint,
                            modifier = Modifier.weight(1f)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HomeMetricPair(
                                latestAssessment = latestAssessment,
                                onStartAssessment = onStartAssessment,
                                onOpenLatestResult = onOpenLatestResult,
                                onOpenAiAssistant = onOpenAiAssistant
                            )
                            HomePrimaryActions(
                                latestAssessment = latestAssessment,
                                onStartAssessment = onStartAssessment,
                                onOpenLatestResult = onOpenLatestResult
                            )
                        }
                    }
                } else {
                    GlassHeartShowcase(
                        overlayLabel = heartOverlayLabel,
                        overlayValue = heartOverlayValue,
                        overlayUnit = heartOverlayUnit,
                        statusColor = statusTint,
                        modifier = Modifier.fillMaxWidth()
                    )

                    HomeMetricPair(
                        latestAssessment = latestAssessment,
                        onStartAssessment = onStartAssessment,
                        onOpenLatestResult = onOpenLatestResult,
                        onOpenAiAssistant = onOpenAiAssistant
                    )

                    HomePrimaryActions(
                        latestAssessment = latestAssessment,
                        onStartAssessment = onStartAssessment,
                        onOpenLatestResult = onOpenLatestResult
                    )
                }

                // Compact 2-pill quick tools row (no text overload)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickToolTile(
                        icon = Icons.Rounded.AutoAwesome,
                        iconTint = SoftVioletAccent,
                        title = "AI Зөвлөх",
                        onClick = onOpenAiAssistant,
                        modifier = Modifier.weight(1f)
                    )
                    QuickToolTile(
                        icon = Icons.Rounded.MenuBook,
                        iconTint = BrightElectricBlue,
                        title = "ДЭМБ Зөвлөмж",
                        onClick = onOpenRecommendations,
                        modifier = Modifier.weight(1f)
                    )
                }

                MedicalDisclaimerBanner()

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun HomeMetricPair(
    latestAssessment: CardioAssessmentDoc?,
    onStartAssessment: () -> Unit,
    onOpenLatestResult: (String) -> Unit,
    onOpenAiAssistant: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (latestAssessment != null) {
            val pct = (latestAssessment.probability * 100).roundToInt()
            val status = latestAssessment.resolvedRiskCategory()
            GlassMetricCard(
                icon = Icons.Rounded.MonitorHeart,
                iconTint = BrightElectricBlue,
                iconBg = SoftLavenderBlue,
                label = "Эрсдэлийн оноо",
                value = "$pct",
                unit = "%",
                onClick = { onOpenLatestResult(latestAssessment.id) },
                modifier = Modifier.weight(1f)
            )
            GlassMetricCard(
                icon = Icons.Rounded.AutoAwesome,
                iconTint = SoftVioletAccent,
                iconBg = SoftVioletAccent.copy(alpha = 0.14f),
                label = "Төлөв",
                value = status.badgeMn,
                unit = "",
                onClick = { onOpenLatestResult(latestAssessment.id) },
                modifier = Modifier.weight(1f)
            )
        } else {
            GlassMetricCard(
                icon = Icons.Rounded.MonitorHeart,
                iconTint = BrightElectricBlue,
                iconBg = SoftLavenderBlue,
                label = "Шалгуур",
                value = "4",
                unit = "алхам",
                onClick = onStartAssessment,
                modifier = Modifier.weight(1f)
            )
            GlassMetricCard(
                icon = Icons.Rounded.AutoAwesome,
                iconTint = SoftVioletAccent,
                iconBg = SoftVioletAccent.copy(alpha = 0.14f),
                label = "AI Туслах",
                value = "22",
                unit = "эх сурвалж",
                onClick = onOpenAiAssistant,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HomePrimaryActions(
    latestAssessment: CardioAssessmentDoc?,
    onStartAssessment: () -> Unit,
    onOpenLatestResult: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = onStartAssessment,
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BrightElectricBlue,
                contentColor = TextOnBlue
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("start_assessment_button")
        ) {
            Text(
                text = "Үнэлгээ эхлүүлэх",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }

        if (latestAssessment != null) {
            OutlinedButton(
                onClick = { onOpenLatestResult(latestAssessment.id) },
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("view_latest_result_button")
            ) {
                Text(
                    text = "Хяналтын самбар харах",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrightElectricBlue
                )
            }
        }
    }
}

@Composable
private fun GlassMetricCard(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    value: String,
    unit: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        cornerRadius = 24.dp,
        glowAccent = true,
        contentPadding = PaddingValues(16.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = iconBg,
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SecondaryText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp
                ),
                color = PrimaryText,
                maxLines = 1
            )
            if (unit.isNotEmpty()) {
                Text(
                    text = unit,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickToolTile(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = iconTint.copy(alpha = 0.14f),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = PrimaryText,
                maxLines = 1
            )
        }
    }
}
