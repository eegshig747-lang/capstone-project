package com.example.data.ml

import com.example.data.model.AssessmentInput
import com.example.data.model.CardioAssessmentDoc
import com.example.data.model.PredictionResult
import com.example.data.model.RiskCategory
import com.example.data.model.ShapContribution
import kotlin.math.exp

/**
 * Demonstration ML + SHAP explanation engine calibrated on the feature distribution
 * of Svetlana Ulianova's Kaggle Cardiovascular Disease dataset (~70,000 records).
 *
 * Clearly labeled as Demo Mode when an external FastAPI /predict backend is not connected.
 * Designed so real FastAPI JSON responses can replace local inference without UI changes.
 */
object CardioMlEngine {

    const val DEMO_MODEL_NAME = "Демо ML (XGBoost жишиг · Kaggle 70k бүтэц)"

    private const val BASE_INTERCEPT = -0.18

    fun predict(input: AssessmentInput): PredictionResult {
        val shapContributions = computeShapContributions(input)
        val totalLogit = BASE_INTERCEPT + shapContributions.sumOf { it.shapValue }
        val probability = (1.0 / (1.0 + exp(-totalLogit))).coerceIn(0.03, 0.97)
        val predictedClass = if (probability >= 0.50) 1 else 0
        val riskCategory = when {
            probability < 0.35 -> RiskCategory.LOW
            probability < 0.65 -> RiskCategory.MODERATE
            else -> RiskCategory.HIGH
        }

        return PredictionResult(
            predictedClass = predictedClass,
            probability = probability,
            riskCategory = riskCategory,
            modelName = DEMO_MODEL_NAME,
            isDemoMode = true,
            shapContributions = shapContributions.sortedByDescending { kotlin.math.abs(it.shapValue) }
        )
    }

    fun reconstructFromDoc(doc: CardioAssessmentDoc): PredictionResult {
        val input = doc.toAssessmentInput()
        val shap = computeShapContributions(input).sortedByDescending { kotlin.math.abs(it.shapValue) }
        return PredictionResult(
            predictedClass = doc.predictedClass.toInt(),
            probability = doc.probability,
            riskCategory = doc.resolvedRiskCategory(),
            modelName = doc.modelName.ifBlank { DEMO_MODEL_NAME },
            isDemoMode = true,
            shapContributions = shap
        )
    }

    fun computeShapContributions(input: AssessmentInput): List<ShapContribution> {
        val list = mutableListOf<ShapContribution>()

        // 1. Systolic BP (ap_hi) — dominant feature in Kaggle Cardio dataset (mean ~127 mmHg)
        val sbpDelta = ((input.systolicBp - 125.0) / 18.0) * 0.62
        val sbpExpl = when {
            input.systolicBp >= 140 -> "Систолын даралт ${input.systolicBp} мм.муб байгаа нь өндөр түвшинд тооцогдож загварын гаралтыг нэмэгдүүлэв."
            input.systolicBp >= 130 -> "Систолын даралт ${input.systolicBp} мм.муб байгаа нь хэвийн дээд хязгаараас бага зэрэг өссөн байна."
            else -> "Систолын даралт ${input.systolicBp} мм.муб хэвийн хязгаарт байгаа тул таамаглалын оноог бууруулж байна."
        }
        list.add(
            ShapContribution(
                featureKey = "ap_hi",
                labelMn = "Дээд даралт (Систол)",
                valueDisplayMn = "${input.systolicBp} мм.муб",
                shapValue = sbpDelta,
                explanationMn = sbpExpl
            )
        )

        // 2. Age (years, dataset mean ~53)
        val ageDelta = ((input.ageYears - 48.0) / 10.0) * 0.42
        val ageExpl = if (input.ageYears >= 50) {
            "${input.ageYears} нас нь зүрх судасны ачаалал нэмэгддэг насны бүлэгт хамаарч байна."
        } else {
            "${input.ageYears} нас нь харьцангуй залуу бүлэг тул загварын эрсдэлийн оноог багасгав."
        }
        list.add(
            ShapContribution(
                featureKey = "age",
                labelMn = "Нас",
                valueDisplayMn = "${input.ageYears} нас",
                shapValue = ageDelta,
                explanationMn = ageExpl
            )
        )

        // 3. Cholesterol category (1: normal, 2: above normal, 3: well above normal)
        val cholDelta = when (input.cholesterolLevel) {
            1 -> -0.26
            2 -> 0.42
            else -> 0.88
        }
        val cholLabel = when (input.cholesterolLevel) {
            1 -> "Хэвийн (1)"
            2 -> "Дээгүүр (2)"
            else -> "Хэт өндөр (3)"
        }
        val cholExpl = when (input.cholesterolLevel) {
            1 -> "Холестерин хэвийн түвшинд байгаа нь судсан дахь ачааллыг багасгах эерэг нөлөө үзүүлэв."
            2 -> "Холестерин хэвийнээс дээгүүр (2-р түвшин) байгаа нь загварын гаралтыг өсгөв."
            else -> "Холестерин хэт өндөр (3-р түвшин) байгаа нь хамгийн хүчтэй нэмэгдүүлэгч хүчин зүйл болж байна."
        }
        list.add(
            ShapContribution(
                featureKey = "cholesterol",
                labelMn = "Холестерин",
                valueDisplayMn = cholLabel,
                shapValue = cholDelta,
                explanationMn = cholExpl
            )
        )

        // 4. Diastolic BP (ap_lo, mean ~81)
        val dbpDelta = ((input.diastolicBp - 80.0) / 12.0) * 0.28
        val dbpExpl = if (input.diastolicBp >= 90) {
            "Доод даралт ${input.diastolicBp} мм.муб байгаа нь судасны суурь эсэргүүцэл нэмэгдсэнийг илтгэж байна."
        } else {
            "Доод даралт ${input.diastolicBp} мм.муб тогтвортой хязгаарт байна."
        }
        list.add(
            ShapContribution(
                featureKey = "ap_lo",
                labelMn = "Доод даралт (Диастол)",
                valueDisplayMn = "${input.diastolicBp} мм.муб",
                shapValue = dbpDelta,
                explanationMn = dbpExpl
            )
        )

        // 5. BMI derived from height & weight (dataset mean ~27)
        val bmi = input.bmi
        val bmiDelta = ((bmi - 25.5) / 5.0) * 0.26
        val bmiFormatted = String.format(java.util.Locale.US, "%.1f", bmi)
        val bmiExpl = when {
            bmi >= 30.0 -> "БЖИ $bmiFormatted байгаа нь таргалалтын ангилалд орж зүрхний ачааллыг нэмэгдүүлж байна."
            bmi >= 25.0 -> "БЖИ $bmiFormatted байгаа нь илүүдэл жингийн түвшинд ойртсон байна."
            else -> "БЖИ $bmiFormatted хэвийн жингийн хязгаарт байгаа тул эерэгээр нөлөөлөв."
        }
        list.add(
            ShapContribution(
                featureKey = "bmi",
                labelMn = "Биеийн жингийн индекс",
                valueDisplayMn = "$bmiFormatted кг/м²",
                shapValue = bmiDelta,
                explanationMn = bmiExpl
            )
        )

        // 6. Glucose category (1: normal, 2: above normal, 3: well above normal)
        val glucDelta = when (input.glucoseLevel) {
            1 -> -0.10
            2 -> 0.24
            else -> 0.48
        }
        val glucLabel = when (input.glucoseLevel) {
            1 -> "Хэвийн (1)"
            2 -> "Дээгүүр (2)"
            else -> "Хэт өндөр (3)"
        }
        val glucExpl = when (input.glucoseLevel) {
            1 -> "Цусан дахь сахар хэвийн байгаа нь судасны хананы эрүүл мэндэд эерэг нөлөөтэй."
            2 -> "Сахрын түвшин хэвийнээс дээгүүр байгаа нь бодисын солилцооны эрсдэлийг нэмэв."
            else -> "Сахрын түвшин хэт өндөр байгаа нь зүрх судасны эмгэг үүсэх магадлалыг өсгөв."
        }
        list.add(
            ShapContribution(
                featureKey = "gluc",
                labelMn = "Сахар (Глюкоз)",
                valueDisplayMn = glucLabel,
                shapValue = glucDelta,
                explanationMn = glucExpl
            )
        )

        // 7. Physical activity (active: 1 = active, 0 = inactive)
        val activeDelta = if (input.active == 1) -0.20 else 0.22
        list.add(
            ShapContribution(
                featureKey = "active",
                labelMn = "Идэвхтэй хөдөлгөөн",
                valueDisplayMn = if (input.active == 1) "Идэвхтэй" else "Хөдөлгөөн багатай",
                shapValue = activeDelta,
                explanationMn = if (input.active == 1) {
                    "Тогтмол дасгал хөдөлгөөн хийдэг нь загварын эрсдэлийн таамаглалыг бууруулж байна."
                } else {
                    "Хөдөлгөөний хомсдол нь зүрхний булчингийн тэсвэржилтийг сулруулж эрсдэлийг нэмэгдүүлдэг."
                }
            )
        )

        // 8. Smoking status (smoke: 1 = yes, 0 = no)
        val smokeDelta = if (input.smoking == 1) 0.26 else -0.06
        list.add(
            ShapContribution(
                featureKey = "smoke",
                labelMn = "Тамхи татах зуршил",
                valueDisplayMn = if (input.smoking == 1) "Татдаг" else "Татдаггүй",
                shapValue = smokeDelta,
                explanationMn = if (input.smoking == 1) {
                    "Тамхи татах нь судасны дотор ханыг гэмтээж, загварын гаралтыг өсгөх хүчин зүйл болов."
                } else {
                    "Тамхи татдаггүй нь судасны эрүүл мэндийг хамгаалах эерэг үзүүлэлт юм."
                }
            )
        )

        // 9. Alcohol consumption (alco: 1 = yes, 0 = no)
        val alcoDelta = if (input.alcohol == 1) 0.14 else -0.04
        list.add(
            ShapContribution(
                featureKey = "alco",
                labelMn = "Согтууруулах ундаа",
                valueDisplayMn = if (input.alcohol == 1) "Хэрэглэдэг" else "Хэрэглэдэггүй",
                shapValue = alcoDelta,
                explanationMn = if (input.alcohol == 1) {
                    "Согтууруулах ундааны хэрэглээ нь даралт болон зүрхний хэмнэлд сөрөг нөлөө үзүүлж болзошгүй."
                } else {
                    "Согтууруулах ундаа хэрэглэдэггүй нь зүрх судасны ачааллыг бага байлгахад тусална."
                }
            )
        )

        return list
    }
}
