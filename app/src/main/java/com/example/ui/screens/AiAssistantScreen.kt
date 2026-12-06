package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CardioAssessmentDoc
import com.example.data.model.ChatMessageDoc
import com.example.data.rag.CardioKnowledgeBase
import com.example.ui.AiChatState
import com.example.ui.components.GlassCard
import com.example.ui.theme.BrightElectricBlue
import com.example.ui.theme.CardFrostedSolid
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.RiskHigh
import com.example.ui.theme.RiskLow
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftLavenderBlue
import com.example.ui.theme.SoftVioletAccent
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceTrack
import com.example.ui.theme.TextOnBlue

@Composable
fun AiAssistantScreen(
    messages: List<ChatMessageDoc>,
    aiChatState: AiChatState,
    latestAssessment: CardioAssessmentDoc?,
    consentShareAssessment: Boolean,
    onSendMessage: (String) -> Unit,
    onDismissError: () -> Unit,
    onClearHistory: () -> Unit,
    onOpenRecommendations: () -> Unit,
    onNavigateBack: () -> Unit
) {
    BackHandler { onNavigateBack() }

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val suggestedQuestions = remember {
        listOf(
            "Миний үр дүн юу гэсэн үг вэ?",
            "Даралт гэж юу вэ?",
            "Холестерин яагаад чухал вэ?",
            "Би юуг анхаарах хэрэгтэй вэ?"
        )
    }

    LaunchedEffect(messages.size, aiChatState) {
        val total = messages.size + if (aiChatState is AiChatState.Loading || aiChatState is AiChatState.Streaming) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxSize()
        ) {
            // Assistant Header
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                glowAccent = true,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SoftLavenderBlue,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = SoftVioletAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Зүрхээ мэд AI",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryText
                            )
                            Text(
                                text = if (consentShareAssessment && latestAssessment != null) {
                                    "Үнэлгээний контексттэй"
                                } else {
                                    "ДЭМБ мэдлэгийн сан"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (consentShareAssessment && latestAssessment != null) RiskLow else BrightElectricBlue
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenRecommendations,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = "Зөвлөмж харах",
                                tint = BrightElectricBlue
                            )
                        }
                        if (messages.isNotEmpty()) {
                            IconButton(
                                onClick = onClearHistory,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteSweep,
                                    contentDescription = "Түүх цэвэрлэх",
                                    tint = SecondaryText
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Suggested Question Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestedQuestions.forEach { q ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = CardFrostedSolid,
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(
                                enabled = aiChatState !is AiChatState.Loading && aiChatState !is AiChatState.Streaming
                            ) {
                                onSendMessage(q)
                            }
                    ) {
                        Text(
                            text = q,
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricCobalt,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 10.dp)
            ) {
                if (messages.isEmpty() && aiChatState is AiChatState.Idle) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Зүрхээ мэд AI",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryText
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Үнэлгээний үр дүн, даралт болон зүрхний эрүүл мэндийн талаар асуугаарай. Эмчийн оношийг орлохгүй.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryText
                            )
                        }
                    }
                }

                items(messages, key = { it.id.ifBlank { it.hashCode().toString() } }) { msg ->
                    ChatMessageBubble(message = msg)
                }

                if (aiChatState is AiChatState.Loading) {
                    item {
                        TypingIndicatorBubble()
                    }
                } else if (aiChatState is AiChatState.Streaming) {
                    item {
                        StreamingBubble(text = aiChatState.partialText)
                    }
                }
            }

            if (aiChatState is AiChatState.Error) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RiskHigh.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, RiskHigh.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = aiChatState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = RiskHigh,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismissError) {
                            Text("Хаах", color = PrimaryText)
                        }
                    }
                }
            }

            // Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text("Асуултаа бичнэ үү...", color = SecondaryText)
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(999.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PrimaryText,
                        unfocusedTextColor = PrimaryText,
                        focusedBorderColor = BrightElectricBlue,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = CardFrostedSolid,
                        unfocusedContainerColor = CardFrostedSolid,
                        cursorColor = BrightElectricBlue
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input")
                )

                val canSend = inputText.isNotBlank() &&
                    aiChatState !is AiChatState.Loading &&
                    aiChatState !is AiChatState.Streaming

                Surface(
                    shape = CircleShape,
                    color = if (canSend) BrightElectricBlue else SurfaceTrack,
                    border = BorderStroke(1.dp, if (canSend) BrightElectricBlue else GlassBorder),
                    modifier = Modifier.size(54.dp)
                ) {
                    IconButton(
                        onClick = {
                            val q = inputText
                            inputText = ""
                            onSendMessage(q)
                        },
                        enabled = canSend,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("ai_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Илгээх",
                            tint = if (canSend) TextOnBlue else SecondaryText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(message: ChatMessageDoc) {
    val isUser = message.role == "user"
    val uriHandler = LocalUriHandler.current
    var sourcesExpanded by remember { mutableStateOf(false) }

    val citedDocs = remember(message.sourceIds) {
        message.sourceIds.mapNotNull { CardioKnowledgeBase.findById(it) }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 20.dp
            ),
            color = if (isUser) BrightElectricBlue else CardFrostedSolid,
            border = BorderStroke(1.dp, if (isUser) BrightElectricBlue else GlassBorder),
            modifier = Modifier.widthIn(max = 560.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isUser) TextOnBlue else PrimaryText
                )

                if (!isUser && citedDocs.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { sourcesExpanded = !sourcesExpanded }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = BrightElectricBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Эх сурвалж (${citedDocs.size})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BrightElectricBlue
                        )
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = "Эх сурвалж дэлгэх",
                            tint = BrightElectricBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    AnimatedVisibility(visible = sourcesExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            citedDocs.forEach { doc ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceSubtle,
                                    border = BorderStroke(1.dp, GlassBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            runCatching { uriHandler.openUri(doc.sourceUrl) }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = doc.organizationMn,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ElectricCobalt
                                            )
                                            Text(
                                                text = doc.titleMn,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = PrimaryText
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Rounded.OpenInNew,
                                            contentDescription = "Эх сурвалж нээх",
                                            tint = BrightElectricBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StreamingBubble(text: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 6.dp),
            color = CardFrostedSolid,
            border = BorderStroke(1.dp, BrightElectricBlue.copy(alpha = 0.45f)),
            modifier = Modifier.widthIn(max = 560.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = PrimaryText
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Хариулт бичиж байна...",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrightElectricBlue
                )
            }
        }
    }
}

@Composable
private fun TypingIndicatorBubble() {
    val transition = rememberInfiniteTransition(label = "typing")
    val alpha by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dots"
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CardFrostedSolid,
            border = BorderStroke(1.dp, GlassBorder)
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .alpha(alpha),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(BrightElectricBlue)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Зүрхээ мэд AI боловсруулж байна...",
                    style = MaterialTheme.typography.labelSmall,
                    color = SecondaryText
                )
            }
        }
    }
}
