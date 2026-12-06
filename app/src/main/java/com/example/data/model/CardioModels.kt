package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.pow

enum class RiskCategory(val labelMn: String, val badgeMn: String) {
    LOW("Бага эрсдэлийн ангилал", "БАГА"),
    MODERATE("Дунд эрсдэлийн ангилал", "ДУНД"),
    HIGH("Өндөр эрсдэлийн ангилал", "ӨНДӨР")
}

data class AssessmentInput(
    val ageYears: Int = 45,
    val genderCode: Int = 2, // Kaggle Cardio dataset: 1 = Female, 2 = Male
    val heightCm: Int = 172,
    val weightKg: Double = 76.0,
    val systolicBp: Int = 132,
    val diastolicBp: Int = 84,
    val cholesterolLevel: Int = 1, // 1 = Normal, 2 = Above normal, 3 = Well above normal
    val glucoseLevel: Int = 1, // 1 = Normal, 2 = Above normal, 3 = Well above normal
    val smoking: Int = 0, // 0 = No, 1 = Yes
    val alcohol: Int = 0, // 0 = No, 1 = Yes
    val active: Int = 1 // 0 = Inactive, 1 = Active
) {
    val bmi: Double
        get() {
            val heightM = (heightCm / 100.0).coerceAtLeast(1.0)
            return weightKg / heightM.pow(2.0)
        }
}

data class ShapContribution(
    val featureKey: String,
    val labelMn: String,
    val valueDisplayMn: String,
    val shapValue: Double,
    val explanationMn: String
)

data class PredictionResult(
    val predictedClass: Int, // 0 or 1 (cardio)
    val probability: Double, // 0.0..1.0
    val riskCategory: RiskCategory,
    val modelName: String,
    val isDemoMode: Boolean,
    val shapContributions: List<ShapContribution>
)

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val shareAssessmentWithAi: Boolean = true,
    val preferredLanguage: String = "mn",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CardioAssessmentDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val ageYears: Long = 45L,
    val genderCode: Long = 2L,
    val heightCm: Long = 172L,
    val weightKg: Double = 76.0,
    val systolicBp: Long = 132L,
    val diastolicBp: Long = 84L,
    val cholesterolLevel: Long = 1L,
    val glucoseLevel: Long = 1L,
    val smoking: Long = 0L,
    val alcohol: Long = 0L,
    val active: Long = 1L,
    val bmi: Double = 25.6,
    val predictedClass: Long = 0L,
    val probability: Double = 0.0,
    val riskCategory: String = "LOW",
    val modelName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toAssessmentInput(): AssessmentInput = AssessmentInput(
        ageYears = ageYears.toInt(),
        genderCode = genderCode.toInt(),
        heightCm = heightCm.toInt(),
        weightKg = weightKg,
        systolicBp = systolicBp.toInt(),
        diastolicBp = diastolicBp.toInt(),
        cholesterolLevel = cholesterolLevel.toInt(),
        glucoseLevel = glucoseLevel.toInt(),
        smoking = smoking.toInt(),
        alcohol = alcohol.toInt(),
        active = active.toInt()
    )

    fun resolvedRiskCategory(): RiskCategory =
        RiskCategory.entries.firstOrNull { it.name == riskCategory } ?: RiskCategory.LOW
}

@Keep
@IgnoreExtraProperties
data class ChatMessageDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user",
    val content: String = "",
    val usedAssessmentContext: Boolean = false,
    val sourceIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)
