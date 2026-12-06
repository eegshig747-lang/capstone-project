package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.OpenInNew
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.example.data.model.CardioAssessmentDoc
import com.example.data.rag.CardioKnowledgeBase
import com.example.data.rag.KnowledgeDoc
import com.example.data.rag.RecommendationCategory
import com.example.ui.components.GlassCard
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.theme.BrightElectricBlue
import com.example.ui.theme.CardFrostedSolid
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.RiskLow
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.TextOnBlue

@Composable
fun RecommendationsScreen(
    latestAssessment: CardioAssessmentDoc?,
    onNavigateBack: () -> Unit
) {
    BackHandler { onNavigateBack() }

    var selectedCategory by remember { mutableStateOf<RecommendationCategory?>(null) }

    val orderedDocs = remember(latestAssessment, selectedCategory) {
        val base = CardioKnowledgeBase.personalizedOrder(latestAssessment)
        if (selectedCategory == null) base else base.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 900.dp)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = CardFrostedSolid,
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Буцах",
                            tint = PrimaryText
                        )
                    }
                }
                Column {
                    Text(
                        text = "Зөвлөмж",
                        style = MaterialTheme.typography.titleLarge,
                        color = PrimaryText
                    )
                    Text(
                        text = if (latestAssessment != null) {
                            "Таны үзүүлэлтэд тохируулсан · ДЭМБ / ЭМЯ"
                        } else {
                            "ДЭМБ / ЭМЯ-ны зөвлөмж"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightElectricBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Category Filter Chips (All + 7 categories)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryFilterChip(
                    label = "Бүгд (${CardioKnowledgeBase.documents.size})",
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null }
                )
                RecommendationCategory.entries.forEach { cat ->
                    CategoryFilterChip(
                        label = cat.labelMn,
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                item {
                    MedicalDisclaimerBanner()
                }
                items(orderedDocs, key = { it.id }) { doc ->
                    RecommendationCard(doc = doc)
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) BrightElectricBlue else CardFrostedSolid,
        border = BorderStroke(1.dp, if (selected) BrightElectricBlue else GlassBorder),
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) TextOnBlue else SecondaryText,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun RecommendationCard(doc: KnowledgeDoc) {
    var expanded by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowAccent = expanded
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = RiskLow.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, RiskLow.copy(alpha = 0.40f))
            ) {
                Text(
                    text = doc.organizationMn,
                    style = MaterialTheme.typography.labelSmall,
                    color = RiskLow,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = doc.category.labelMn,
                style = MaterialTheme.typography.labelSmall,
                color = BrightElectricBlue
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = doc.titleMn,
            style = MaterialTheme.typography.titleMedium,
            color = PrimaryText
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = doc.summaryMn,
            style = MaterialTheme.typography.bodyMedium,
            color = SecondaryText
        )

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Яагаад чухал вэ?",
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCobalt
                    )
                    Text(
                        text = doc.whyItMattersMn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PrimaryText
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Хэрэгжүүлэх практик алхмууд:",
                        style = MaterialTheme.typography.labelLarge,
                        color = RiskLow
                    )
                    doc.practicalStepsMn.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SecondaryText
                        )
                    }
                }

                OutlinedButton(
                    onClick = { runCatching { uriHandler.openUri(doc.sourceUrl) } },
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, BrightElectricBlue.copy(alpha = 0.45f)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Эх сурвалж нээх (${doc.organizationMn})", color = ElectricCobalt)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = ElectricCobalt,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { expanded = !expanded }
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (expanded) "Хураангуй болгох" else "Дэлгэрэнгүй унших",
                style = MaterialTheme.typography.labelLarge,
                color = BrightElectricBlue
            )
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = BrightElectricBlue
            )
        }
    }
}
