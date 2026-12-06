package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.Body
import retrofit2.http.POST

@JsonClass(generateAdapter = true)
data class PredictRequestDto(
    val age_years: Int,
    val gender: Int,
    val height: Int,
    val weight: Double,
    val ap_hi: Int,
    val ap_lo: Int,
    val cholesterol: Int,
    val gluc: Int,
    val smoke: Int,
    val alco: Int,
    val active: Int
)

@JsonClass(generateAdapter = true)
data class ShapContributionDto(
    val feature: String,
    val shap_value: Double
)

@JsonClass(generateAdapter = true)
data class PredictResponseDto(
    val predicted_class: Int,
    val probability: Double?,
    val model_name: String,
    val shap_values: List<ShapContributionDto>
)

@JsonClass(generateAdapter = true)
data class AdviceRequestDto(
    val question: String,
    val assessment_context: PredictRequestDto?,
    val predicted_class: Int?
)

@JsonClass(generateAdapter = true)
data class SourceRefDto(
    val id: String,
    val title: String,
    val url: String
)

@JsonClass(generateAdapter = true)
data class AdviceResponseDto(
    val answer_mn: String,
    val sources: List<SourceRefDto>
)

/**
 * Clean Retrofit service interface matching the FastAPI backend contract (/predict, /advice).
 * Ready for live deployment swap without changing ViewModels or UI.
 */
interface CardioFastApiService {
    @POST("predict")
    suspend fun predict(@Body request: PredictRequestDto): PredictResponseDto

    @POST("advice")
    suspend fun advice(@Body request: AdviceRequestDto): AdviceResponseDto
}
