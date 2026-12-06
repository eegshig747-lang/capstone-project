package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CardioAssessmentDoc
import com.example.data.model.UserProfileDoc
import com.example.ui.components.GlassCard
import com.example.ui.components.RiskBadge
import com.example.ui.theme.BrightElectricBlue
import com.example.ui.theme.CardFrostedSolid
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.RiskHigh
import com.example.ui.theme.RiskLow
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftLavenderBlue
import com.example.ui.theme.SoftVioletAccent
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextOnBlue
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    userDisplayName: String,
    userEmail: String?,
    profile: UserProfileDoc?,
    assessments: List<CardioAssessmentDoc>,
    onSelectAssessment: (String) -> Unit,
    onDeleteAssessment: (String) -> Unit,
    onToggleShareWithAi: (Boolean) -> Unit,
    onDeleteAllData: () -> Unit,
    onSignOut: () -> Unit,
    onNavigateBack: () -> Unit
) {
    BackHandler { onNavigateBack() }

    val context = LocalContext.current
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }

    val shareConsent = profile?.shareAssessmentWithAi ?: true
    val latest = assessments.firstOrNull()
    val previous = assessments.getOrNull(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 880.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Профайл",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = PrimaryText
            )

            // User Profile Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowAccent = true
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SoftLavenderBlue,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Хэрэглэгчийн зураг",
                            tint = SoftVioletAccent,
                            modifier = Modifier.padding(13.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = PrimaryText
                        )
                        if (!userEmail.isNullOrBlank()) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryText
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Үүлэн хадгалалт идэвхтэй",
                            style = MaterialTheme.typography.labelSmall,
                            color = RiskLow
                        )
                    }
                }
            }

            // Health Indicator Comparison (latest vs previous)
            if (latest != null && previous != null) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CompareArrows, contentDescription = null, tint = BrightElectricBlue)
                        Text(
                            text = "Сүүлийн 2 үнэлгээ",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryText
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val sbpDiff = latest.systolicBp - previous.systolicBp
                    val dbpDiff = latest.diastolicBp - previous.diastolicBp
                    val bmiDiff = latest.bmi - previous.bmi
                    val probDiff = ((latest.probability - previous.probability) * 100).roundToInt()

                    ComparisonRow("Дээд даралт", "${latest.systolicBp} мм.муб", formatIntDelta(sbpDiff, "мм.муб"))
                    ComparisonRow("Доод даралт", "${latest.diastolicBp} мм.муб", formatIntDelta(dbpDiff, "мм.муб"))
                    ComparisonRow(
                        "БЖИ",
                        String.format(Locale.US, "%.1f", latest.bmi),
                        String.format(Locale.US, "%+.1f", bmiDiff)
                    )
                    ComparisonRow(
                        "Эрсдэл",
                        "${(latest.probability * 100).roundToInt()}%",
                        formatIntDelta(probDiff, "%")
                    )
                }
            }

            // Assessment Report Download / Share Card
            if (latest != null) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Тайлан",
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryText
                            )
                            Text(
                                text = "Хураангуй тайлан харах ба хуваалцах",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryText
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { showReportDialog = true },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrightElectricBlue,
                                contentColor = TextOnBlue
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_report_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Тайлан")
                        }
                    }
                }
            }

            // Assessment History List
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "ТҮҮХ (${assessments.size})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = BrightElectricBlue
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (assessments.isEmpty()) {
                    Text(
                        text = "Хадгалсан үнэлгээ алга.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        assessments.forEach { item ->
                            AssessmentHistoryRow(
                                item = item,
                                onOpen = { onSelectAssessment(item.id) },
                                onDelete = { onDeleteAssessment(item.id) }
                            )
                        }
                    }
                }
            }

            // Privacy Settings & Data Controls
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.PrivacyTip, contentDescription = null, tint = BrightElectricBlue)
                    Text(
                        text = "Нууцлал",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryText
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI-д үнэлгээ хуваалцах",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryText
                        )
                        Text(
                            text = "Зөвшөөрснөөр AI таны сүүлийн үр дүнд тулгуурлан хариулна.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SecondaryText
                        )
                    }
                    Switch(
                        checked = shareConsent,
                        onCheckedChange = onToggleShareWithAi,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TextOnBlue,
                            checkedTrackColor = BrightElectricBlue
                        ),
                        modifier = Modifier.testTag("privacy_ai_consent_switch")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = { showDeleteAllDialog = true },
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, RiskHigh.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("delete_all_data_button")
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = RiskHigh)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Бүх хадгалсан өгөгдлийг устгах", color = RiskHigh)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = PrimaryText)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Гарах (Sign out)", color = PrimaryText)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            containerColor = CardFrostedSolid,
            titleContentColor = PrimaryText,
            textContentColor = SecondaryText,
            title = { Text("Бүх өгөгдлийг устгах уу?") },
            text = {
                Text("Таны бүх үнэлгээний түүх, AI ярианы түүх болон профайлын тохиргоо үүлэн сангаас бүрэн устах бөгөөд сэргээх боломжгүй.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAllDialog = false
                        onDeleteAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RiskHigh, contentColor = TextOnBlue)
                ) {
                    Text("Устгах")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text("Болих", color = SecondaryText)
                }
            }
        )
    }

    if (showReportDialog && latest != null) {
        val reportText = remember(latest, userDisplayName) {
            buildShareableReportText(userDisplayName, latest)
        }
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            containerColor = CardFrostedSolid,
            titleContentColor = PrimaryText,
            textContentColor = SecondaryText,
            title = { Text("ZURHEE MED · Эрүүл мэндийн тайлан") },
            text = {
                Text(
                    text = reportText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PrimaryText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showReportDialog = false
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "ZURHEE MED Үнэлгээний тайлан")
                            putExtra(Intent.EXTRA_TEXT, reportText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Тайлан хуваалцах"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrightElectricBlue, contentColor = TextOnBlue)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Хуваалцах / Хадгалах")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Хаах", color = SecondaryText)
                }
            }
        )
    }
}

@Composable
private fun ComparisonRow(
    label: String,
    currentVal: String,
    delta: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = SecondaryText)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(currentVal, style = MaterialTheme.typography.titleMedium, color = PrimaryText)
            Text(delta, style = MaterialTheme.typography.labelMedium, color = ElectricCobalt)
        }
    }
}

@Composable
private fun AssessmentHistoryRow(
    item: CardioAssessmentDoc,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val timestamp = item.updatedAt ?: item.createdAt ?: Timestamp.now()
    val dateStr = remember(timestamp) {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(timestamp.toDate())
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceSubtle.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, GlassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(dateStr, style = MaterialTheme.typography.labelSmall, color = BrightElectricBlue)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Даралт ${item.systolicBp}/${item.diastolicBp} · БЖИ ${String.format(Locale.US, "%.1f", item.bmi)} · ${(item.probability * 100).roundToInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryText
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                RiskBadge(riskCategory = item.resolvedRiskCategory())
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Үнэлгээ устгах",
                        tint = SecondaryText
                    )
                }
            }
        }
    }
}

private fun formatIntDelta(diff: Long, unit: String): String =
    if (diff >= 0) "+$diff $unit" else "$diff $unit"

private fun formatIntDelta(diff: Int, unit: String): String =
    if (diff >= 0) "+$diff $unit" else "$diff $unit"

private fun buildShareableReportText(userName: String, doc: CardioAssessmentDoc): String {
    val ts = doc.updatedAt ?: doc.createdAt ?: Timestamp.now()
    val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(ts.toDate())
    return """
        ZURHEE MED (Зүрхээ мэд) — Үнэлгээний тайлан
        Огноо: $dateStr
        Хэрэглэгч: $userName
        
        Үндсэн үзүүлэлтүүд:
        - Нас: ${doc.ageYears}, Хүйс код: ${doc.genderCode}
        - Өндөр: ${doc.heightCm} см, Жин: ${doc.weightKg} кг, БЖИ: ${String.format(Locale.US, "%.1f", doc.bmi)}
        - Даралт: ${doc.systolicBp}/${doc.diastolicBp} мм.муб
        - Холестерин ангилал: ${doc.cholesterolLevel} | Сахар ангилал: ${doc.glucoseLevel}
        - Тамхи: ${if (doc.smoking == 1L) "Тийм" else "Үгүй"} | Архи: ${if (doc.alcohol == 1L) "Тийм" else "Үгүй"} | Идэвхтэй хөдөлгөөн: ${if (doc.active == 1L) "Тийм" else "Үгүй"}
        
        ML Загварын үр дүн (${doc.modelName}):
        - Ангилал (cardio): ${doc.predictedClass} (${doc.resolvedRiskCategory().labelMn})
        - Загварын магадлал: ${(doc.probability * 100).roundToInt()}%
        
        Анхааруулга: Энэхүү үр дүн нь ML загварын таамаглал бөгөөд эмчийн онош, эмнэлзүйн үнэлгээг орлохгүй.
    """.trimIndent()
}
