package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssessmentInput
import com.example.ui.components.GlassCard
import com.example.ui.theme.BrightElectricBlue
import com.example.ui.theme.CardFrostedSolid
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassWhiteStrong
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.RiskHigh
import com.example.ui.theme.RiskLow
import com.example.ui.theme.RiskModerate
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceTrack
import com.example.ui.theme.TextOnBlue
import java.util.Locale
import kotlin.math.pow

@Composable
fun AssessmentScreen(
    isSubmitting: Boolean,
    errorMessage: String?,
    onSubmitAssessment: (AssessmentInput) -> Unit,
    onNavigateBack: () -> Unit
) {
    var currentStep by remember { mutableIntStateOf(1) }

    // Step 1
    var ageText by remember { mutableStateOf("45") }
    var genderCode by remember { mutableIntStateOf(2) } // 1 = Female, 2 = Male

    // Step 2
    var heightText by remember { mutableStateOf("172") }
    var weightText by remember { mutableStateOf("76") }

    // Step 3
    var systolicText by remember { mutableStateOf("132") }
    var diastolicText by remember { mutableStateOf("84") }
    var cholesterolLevel by remember { mutableIntStateOf(1) } // 1, 2, 3
    var glucoseLevel by remember { mutableIntStateOf(1) } // 1, 2, 3

    // Step 4
    var smoking by remember { mutableIntStateOf(0) }
    var alcohol by remember { mutableIntStateOf(0) }
    var active by remember { mutableIntStateOf(1) }

    var validationError by remember { mutableStateOf<String?>(null) }
    var invalidFieldKey by remember { mutableStateOf<String?>(null) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = !isSubmitting) {
        if (currentStep > 1) {
            validationError = null
            invalidFieldKey = null
            currentStep -= 1
        } else {
            onNavigateBack()
        }
    }

    fun validateCurrentStep(): Boolean {
        validationError = null
        invalidFieldKey = null
        return when (currentStep) {
            1 -> {
                val age = ageText.toIntOrNull()
                if (age == null || age !in 18..110) {
                    invalidFieldKey = "age"
                    validationError = "Насыг 18-аас 110 хооронд бүхэл тоогоор оруулна уу."
                    false
                } else true
            }
            2 -> {
                val h = heightText.toIntOrNull()
                val w = weightText.toDoubleOrNull()
                when {
                    h == null || h !in 100..230 -> {
                        invalidFieldKey = "height"
                        validationError = "Өндрийг 100–230 см хооронд зөв оруулна уу."
                        false
                    }
                    w == null || w < 30.0 || w > 250.0 -> {
                        invalidFieldKey = "weight"
                        validationError = "Биеийн жинг 30–250 кг хооронд оруулна уу."
                        false
                    }
                    else -> true
                }
            }
            3 -> {
                val sbp = systolicText.toIntOrNull()
                val dbp = diastolicText.toIntOrNull()
                when {
                    sbp == null || sbp !in 70..260 -> {
                        invalidFieldKey = "systolic"
                        validationError = "Дээд (систолын) даралтыг 70–260 мм.муб хооронд оруулна уу."
                        false
                    }
                    dbp == null || dbp !in 40..160 -> {
                        invalidFieldKey = "diastolic"
                        validationError = "Доод (диастолын) даралтыг 40–160 мм.муб хооронд оруулна уу."
                        false
                    }
                    dbp >= sbp -> {
                        invalidFieldKey = "diastolic"
                        validationError = "Дээд даралт нь доод даралтаасаа их байх ёстой."
                        false
                    }
                    else -> true
                }
            }
            else -> true
        }
    }

    fun buildInput(): AssessmentInput = AssessmentInput(
        ageYears = (ageText.toIntOrNull() ?: 45).coerceIn(18, 110),
        genderCode = genderCode,
        heightCm = (heightText.toIntOrNull() ?: 172).coerceIn(100, 230),
        weightKg = (weightText.toDoubleOrNull() ?: 76.0).coerceIn(30.0, 250.0),
        systolicBp = (systolicText.toIntOrNull() ?: 132).coerceIn(70, 260),
        diastolicBp = (diastolicText.toIntOrNull() ?: 84).coerceIn(40, 160),
        cholesterolLevel = cholesterolLevel,
        glucoseLevel = glucoseLevel,
        smoking = smoking,
        alcohol = alcohol,
        active = active
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Эрүүл мэндийн үнэлгээ",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryText
                )

                // Animated 4-step progress indicator
                val animatedProgress by animateFloatAsState(
                    targetValue = currentStep / 4f,
                    animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                    label = "assessmentProgress"
                )
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    val stepTitles = listOf(
                        "Хувийн мэдээлэл",
                        "Биеийн хэмжилт",
                        "Эрүүл мэндийн үзүүлэлт",
                        "Амьдралын хэв маяг"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stepTitles[currentStep - 1],
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryText
                        )
                        Text(
                            text = "$currentStep / 4",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = BrightElectricBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(SurfaceTrack)
                            .testTag("assessment_progress_bar")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress.coerceIn(0.05f, 1f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(ElectricCobalt, BrightElectricBlue, CyanGlow)
                                    )
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val shortNames = listOf("Нас", "Бие", "Даралт", "Дадал")
                        (1..4).forEach { step ->
                            val isDone = step < currentStep
                            val isCurrent = step == currentStep
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isCurrent -> BrightElectricBlue
                                    isDone -> RiskLow.copy(alpha = 0.14f)
                                    else -> SurfaceSubtle
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isCurrent -> BrightElectricBlue
                                        isDone -> RiskLow.copy(alpha = 0.45f)
                                        else -> GlassBorder
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = isDone && !isSubmitting) {
                                        validationError = null
                                        invalidFieldKey = null
                                        currentStep = step
                                    }
                            ) {
                                Text(
                                    text = shortNames[step - 1],
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = when {
                                        isCurrent -> TextOnBlue
                                        isDone -> RiskLow
                                        else -> SecondaryText
                                    },
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Active Step Content with Smooth Directional Transition
                GlassCard(modifier = Modifier.fillMaxWidth(), glowAccent = true) {
                    AnimatedContent(
                        targetState = currentStep,
                        transitionSpec = {
                            val forward = targetState > initialState
                            (slideInHorizontally(
                                animationSpec = tween(320, easing = FastOutSlowInEasing),
                                initialOffsetX = { width -> if (forward) width / 3 else -width / 3 }
                            ) + fadeIn(animationSpec = tween(260))) togetherWith
                                (slideOutHorizontally(
                                    animationSpec = tween(260, easing = FastOutSlowInEasing),
                                    targetOffsetX = { width -> if (forward) -width / 4 else width / 4 }
                                ) + fadeOut(animationSpec = tween(200))) using
                                SizeTransform(clip = false)
                        },
                        label = "assessmentStepTransition"
                    ) { step ->
                        when (step) {
                            1 -> Step1PersonalInfo(
                                ageText = ageText,
                                ageError = if (invalidFieldKey == "age") validationError else null,
                                onAgeChange = {
                                    ageText = it
                                    validationError = null
                                    invalidFieldKey = null
                                },
                                genderCode = genderCode,
                                onGenderChange = { genderCode = it }
                            )
                            2 -> Step2BodyMeasurements(
                                heightText = heightText,
                                heightError = if (invalidFieldKey == "height") validationError else null,
                                onHeightChange = {
                                    heightText = it
                                    validationError = null
                                    invalidFieldKey = null
                                },
                                weightText = weightText,
                                weightError = if (invalidFieldKey == "weight") validationError else null,
                                onWeightChange = {
                                    weightText = it
                                    validationError = null
                                    invalidFieldKey = null
                                }
                            )
                            3 -> Step3HealthIndicators(
                                systolicText = systolicText,
                                systolicError = if (invalidFieldKey == "systolic") validationError else null,
                                onSystolicChange = {
                                    systolicText = it
                                    validationError = null
                                    invalidFieldKey = null
                                },
                                diastolicText = diastolicText,
                                diastolicError = if (invalidFieldKey == "diastolic") validationError else null,
                                onDiastolicChange = {
                                    diastolicText = it
                                    validationError = null
                                    invalidFieldKey = null
                                },
                                cholesterolLevel = cholesterolLevel,
                                onCholesterolChange = { cholesterolLevel = it },
                                glucoseLevel = glucoseLevel,
                                onGlucoseChange = { glucoseLevel = it }
                            )
                            else -> Step4Lifestyle(
                                smoking = smoking,
                                onSmokingChange = { smoking = it },
                                alcohol = alcohol,
                                onAlcoholChange = { alcohol = it },
                                active = active,
                                onActiveChange = { active = it }
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = validationError != null || errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RiskHigh.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, RiskHigh.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("assessment_validation_error")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = RiskHigh,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = validationError ?: errorMessage ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PrimaryText
                            )
                        }
                    }
                }

                // Navigation Buttons (large touch targets >= 54dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            validationError = null
                            invalidFieldKey = null
                            if (currentStep > 1) currentStep -= 1 else onNavigateBack()
                        },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("assessment_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = PrimaryText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Буцах", color = PrimaryText)
                    }

                    Button(
                        onClick = {
                            if (validateCurrentStep()) {
                                if (currentStep < 4) {
                                    currentStep += 1
                                } else {
                                    showConfirmDialog = true
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrightElectricBlue,
                            contentColor = TextOnBlue
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(54.dp)
                            .testTag("assessment_next_button")
                    ) {
                        Text(
                            text = if (currentStep < 4) "Үргэлжлүүлэх" else "Шинжилгээ илгээх",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (currentStep < 4) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Loading Scan Overlay
        if (isSubmitting) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xC8EAF2FC)),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    modifier = Modifier
                        .padding(24.dp)
                        .widthIn(max = 360.dp),
                    glowAccent = true
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = BrightElectricBlue,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "ML & SHAP шинжилгээ хийгдэж байна...",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Таны үзүүлэлтүүдийг тооцоолж, хадгалж байна.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SecondaryText
                        )
                    }
                }
            }
        }
    }

    if (showConfirmDialog) {
        val preview = buildInput()
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = CardFrostedSolid,
            titleContentColor = PrimaryText,
            textContentColor = SecondaryText,
            title = { Text("Үнэлгээг илгээх үү?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Нас: ${preview.ageYears} · Хүйс: ${if (preview.genderCode == 1) "Эмэгтэй" else "Эрэгтэй"}")
                    Text("Өндөр: ${preview.heightCm} см · Жин: ${preview.weightKg} кг (БЖИ ${String.format(Locale.US, "%.1f", preview.bmi)})")
                    Text("Даралт: ${preview.systolicBp}/${preview.diastolicBp} мм.муб")
                    Text("Холестерин: ${categoryLabel(preview.cholesterolLevel)} · Сахар: ${categoryLabel(preview.glucoseLevel)}")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Энэхүү тооцоолол нь эмчийн оношийг орлохгүй.",
                        color = RiskModerate,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        onSubmitAssessment(preview)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrightElectricBlue),
                    modifier = Modifier.testTag("confirm_submit_assessment")
                ) {
                    Text("Тийм, илгээх")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Шалгах", color = SecondaryText)
                }
            }
        )
    }
}

@Composable
private fun Step1PersonalInfo(
    ageText: String,
    ageError: String?,
    onAgeChange: (String) -> Unit,
    genderCode: Int,
    onGenderChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TooltipHeader(
            title = "Нас",
            tooltipText = "Kaggle Cardio загварт нас (18–110) зүрх судасны суурь үзүүлэлт болно."
        )

        NumericStepperField(
            valueText = ageText,
            onValueChange = onAgeChange,
            unit = "нас",
            helperText = "18–110 нас",
            errorText = ageError,
            step = 1,
            min = 18,
            max = 110,
            testTag = "age_input"
        )

        TooltipHeader(
            title = "Хүйс",
            tooltipText = "Өгөгдлийн кодчилол: 1 = Эмэгтэй, 2 = Эрэгтэй."
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SelectionOptionCard(
                label = "Эмэгтэй",
                selected = genderCode == 1,
                onClick = { onGenderChange(1) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("gender_female_option")
            )
            SelectionOptionCard(
                label = "Эрэгтэй",
                selected = genderCode == 2,
                onClick = { onGenderChange(2) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("gender_male_option")
            )
        }
    }
}

@Composable
private fun Step2BodyMeasurements(
    heightText: String,
    heightError: String?,
    onHeightChange: (String) -> Unit,
    weightText: String,
    weightError: String?,
    onWeightChange: (String) -> Unit
) {
    val h = heightText.toIntOrNull()
    val w = weightText.toDoubleOrNull()
    val liveBmi = if (h != null && h in 100..230 && w != null && w >= 30.0) {
        w / (h / 100.0).pow(2.0)
    } else null

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TooltipHeader(
            title = "Өндөр",
            tooltipText = "Сантиметрээр (100–230 см) оруулна уу."
        )
        NumericStepperField(
            valueText = heightText,
            onValueChange = onHeightChange,
            unit = "см",
            helperText = "100–230 см",
            errorText = heightError,
            step = 1,
            min = 100,
            max = 230,
            testTag = "height_input"
        )

        TooltipHeader(
            title = "Биеийн жин",
            tooltipText = "Килограммаар (30–250 кг) оруулна уу. БЖИ автоматаар бодогдоно."
        )
        NumericStepperField(
            valueText = weightText,
            onValueChange = onWeightChange,
            unit = "кг",
            helperText = "30–250 кг",
            errorText = weightError,
            step = 1,
            min = 30,
            max = 250,
            testTag = "weight_input"
        )

        if (liveBmi != null) {
            val bmiLabel = when {
                liveBmi < 18.5 -> "Жингийн дутагдал"
                liveBmi < 25.0 -> "Хэвийн"
                liveBmi < 30.0 -> "Илүүдэл жин"
                else -> "Таргалалт"
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = BrightElectricBlue.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, BrightElectricBlue.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("БЖИ (BMI)", color = SecondaryText)
                    Text(
                        text = "${String.format(Locale.US, "%.1f", liveBmi)} · $bmiLabel",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ElectricCobalt
                    )
                }
            }
        }
    }
}

@Composable
private fun Step3HealthIndicators(
    systolicText: String,
    systolicError: String?,
    onSystolicChange: (String) -> Unit,
    diastolicText: String,
    diastolicError: String?,
    onDiastolicChange: (String) -> Unit,
    cholesterolLevel: Int,
    onCholesterolChange: (Int) -> Unit,
    glucoseLevel: Int,
    onGlucoseChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TooltipHeader(
            title = "Дээд даралт (Систол)",
            tooltipText = "Зүрх агших үеийн даралт (ap_hi). Хэвийн нь 120 мм.муб орчим, >=140 бол өндөр."
        )
        NumericStepperField(
            valueText = systolicText,
            onValueChange = onSystolicChange,
            unit = "мм.муб",
            helperText = "Хэвийн: <120 мм.муб",
            errorText = systolicError,
            step = 2,
            min = 70,
            max = 260,
            testTag = "systolic_input"
        )

        TooltipHeader(
            title = "Доод даралт (Диастол)",
            tooltipText = "Зүрх сулрах үеийн даралт (ap_lo). Хэвийн нь 80 мм.муб орчим."
        )
        NumericStepperField(
            valueText = diastolicText,
            onValueChange = onDiastolicChange,
            unit = "мм.муб",
            helperText = "Хэвийн: <80 мм.муб",
            errorText = diastolicError,
            step = 2,
            min = 40,
            max = 160,
            testTag = "diastolic_input"
        )

        TooltipHeader(
            title = "Холестерин",
            tooltipText = "1 = Хэвийн, 2 = Хэвийнээс дээгүүр, 3 = Хэт өндөр."
        )
        ThreeCategorySelector(
            selected = cholesterolLevel,
            onSelect = onCholesterolChange,
            tagPrefix = "chol"
        )

        TooltipHeader(
            title = "Сахар (Глюкоз)",
            tooltipText = "1 = Хэвийн, 2 = Хэвийнээс дээгүүр, 3 = Хэт өндөр."
        )
        ThreeCategorySelector(
            selected = glucoseLevel,
            onSelect = onGlucoseChange,
            tagPrefix = "gluc"
        )
    }
}

@Composable
private fun Step4Lifestyle(
    smoking: Int,
    onSmokingChange: (Int) -> Unit,
    alcohol: Int,
    onAlcoholChange: (Int) -> Unit,
    active: Int,
    onActiveChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TooltipHeader(
            title = "Тамхи татдаг уу?",
            tooltipText = "Одоо тамхи татдаг бол 'Тийм', үгүй бол 'Үгүй'."
        )
        BinaryChoiceRow(
            selectedValue = smoking,
            yesLabel = "Тийм",
            noLabel = "Үгүй",
            onSelect = onSmokingChange,
            tagPrefix = "smoke"
        )

        TooltipHeader(
            title = "Согтууруулах ундаа хэрэглэдэг үү?",
            tooltipText = "Тогтмол хэрэглэдэг бол 'Тийм', үгүй бол 'Үгүй'."
        )
        BinaryChoiceRow(
            selectedValue = alcohol,
            yesLabel = "Тийм",
            noLabel = "Үгүй",
            onSelect = onAlcoholChange,
            tagPrefix = "alco"
        )

        TooltipHeader(
            title = "Идэвхтэй хөдөлгөөн хийдэг үү?",
            tooltipText = "Өдөр бүр эсвэл долоо хоногт тогтмол алхах, дасгал хийдэг бол 'Тийм'."
        )
        BinaryChoiceRow(
            selectedValue = active,
            yesLabel = "Тийм",
            noLabel = "Үгүй",
            onSelect = onActiveChange,
            tagPrefix = "active"
        )
    }
}

@Composable
private fun TooltipHeader(
    title: String,
    tooltipText: String
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryText,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.HelpOutline,
                    contentDescription = "Тайлбар харах",
                    tint = BrightElectricBlue
                )
            }
        }
        AnimatedVisibility(visible = expanded) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceSubtle,
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            ) {
                Text(
                    text = tooltipText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun NumericStepperField(
    valueText: String,
    onValueChange: (String) -> Unit,
    unit: String,
    helperText: String,
    errorText: String?,
    step: Int,
    min: Int,
    max: Int,
    testTag: String
) {
    val hasError = errorText != null
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = CardFrostedSolid,
                border = BorderStroke(1.dp, if (hasError) RiskHigh.copy(alpha = 0.6f) else GlassBorder),
                modifier = Modifier.size(52.dp)
            ) {
                IconButton(
                    onClick = {
                        val cur = valueText.toDoubleOrNull()?.toInt() ?: min
                        onValueChange((cur - step).coerceIn(min, max).toString())
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Багасгах", tint = PrimaryText)
                }
            }

            OutlinedTextField(
                value = valueText,
                onValueChange = { raw ->
                    if (raw.length <= 5 && raw.all { it.isDigit() || it == '.' }) {
                        onValueChange(raw)
                    }
                },
                singleLine = true,
                isError = hasError,
                textStyle = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                suffix = {
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (hasError) RiskHigh else BrightElectricBlue
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PrimaryText,
                    unfocusedTextColor = PrimaryText,
                    errorTextColor = PrimaryText,
                    focusedContainerColor = CardFrostedSolid,
                    unfocusedContainerColor = GlassWhiteStrong,
                    errorContainerColor = RiskHigh.copy(alpha = 0.08f),
                    focusedBorderColor = BrightElectricBlue,
                    unfocusedBorderColor = GlassBorder,
                    errorBorderColor = RiskHigh,
                    cursorColor = BrightElectricBlue
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .testTag(testTag)
            )

            Surface(
                shape = CircleShape,
                color = BrightElectricBlue.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, BrightElectricBlue.copy(alpha = 0.35f)),
                modifier = Modifier.size(52.dp)
            ) {
                IconButton(
                    onClick = {
                        val cur = valueText.toDoubleOrNull()?.toInt() ?: min
                        onValueChange((cur + step).coerceIn(min, max).toString())
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Нэмэгдүүлэх", tint = ElectricCobalt)
                }
            }
        }
        Text(
            text = errorText ?: helperText,
            style = MaterialTheme.typography.labelSmall,
            color = if (hasError) RiskHigh else SecondaryText,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun ThreeCategorySelector(
    selected: Int,
    onSelect: (Int) -> Unit,
    tagPrefix: String
) {
    val options = listOf(
        1 to "Хэвийн",
        2 to "Дээгүүр",
        3 to "Хэт өндөр"
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (code, label) ->
            SelectionOptionCard(
                label = label,
                selected = selected == code,
                onClick = { onSelect(code) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("${tagPrefix}_$code")
            )
        }
    }
}

@Composable
private fun BinaryChoiceRow(
    selectedValue: Int,
    yesLabel: String,
    noLabel: String,
    onSelect: (Int) -> Unit,
    tagPrefix: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SelectionOptionCard(
            label = noLabel,
            selected = selectedValue == 0,
            onClick = { onSelect(0) },
            modifier = Modifier
                .weight(1f)
                .testTag("${tagPrefix}_0")
        )
        SelectionOptionCard(
            label = yesLabel,
            selected = selectedValue == 1,
            onClick = { onSelect(1) },
            modifier = Modifier
                .weight(1f)
                .testTag("${tagPrefix}_1")
        )
    }
}

@Composable
private fun SelectionOptionCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) BrightElectricBlue else CardFrostedSolid,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) BrightElectricBlue else GlassBorder)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (selected) TextOnBlue else PrimaryText
            )
        }
    }
}

private fun categoryLabel(code: Int): String = when (code) {
    1 -> "Хэвийн (1)"
    2 -> "Дээгүүр (2)"
    else -> "Хэт өндөр (3)"
}
