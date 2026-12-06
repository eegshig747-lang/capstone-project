package com.example.data.ai

import android.util.Log
import com.example.data.ml.CardioMlEngine
import com.example.data.model.CardioAssessmentDoc
import com.example.data.model.ChatMessageDoc
import com.example.data.rag.CardioKnowledgeBase
import com.example.data.rag.KnowledgeDoc
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "ZurheeAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiReplyOutcome(
    val text: String,
    val retrievedDocs: List<KnowledgeDoc>,
    val usedAssessmentContext: Boolean
)

class ZurheeAiService {

    private val systemPrompt = content {
        text(
            """
            Та бол "Зүрхээ мэд AI" нэртэй Монгол хэлээр ажилладаг зүрх судасны эрүүл мэндийн боловсрол, урьдчилан сэргийлэлтийн туслах юм.
            Зорилтот хэрэглэгчид: Монгол Улсын 30-60 насны насанд хүрэгчид.

            ЗААВАЛ БАРИМТЛАХ ДҮРЭМ:
            1. Үргэлж энгийн, ойлгомжтой, эелдэг Монгол хэлээр хариул. Хүнд эмнэлгийн нэр томьёоноос зайлсхийж, шаардлагатай үед энгийнээр тайлбарла.
            2. Хэзээ ч онош тавьж БОЛОХГҮЙ ("та өвчтэй байна" гэж бүү хэл). ML загварын таамаглал нь зөвхөн судалгаа/боловсролын статистик загвар бөгөөд эмчийн оношийг орлохгүй гэдгийг тодорхой хэл.
            3. Эмийн нэр, тун, эмчилгээний жор бичиж БОЛОХГҮЙ.
            4. Өгөгдсөн RAG мэдлэгийн сангийн баримтуудад тулгуурлан хариулж, ашигласан баримтынхаа нэр, байгууллагыг дурд. Мэдлэгийн санд байхгүй эх сурвалж бүү зохио.
            5. Хэрэв хэрэглэгчийн даралт ≥140/90 эсвэл цээж өвдөх, амьсгал давчдах зэрэг шинж тэмдэг дурдвал мэргэжлийн эмчид хандах (яаралтай үед 103 дуудах)-ыг зөвлө.
            6. Хариултаа цэгцтэй, богино догол мөр болон жагсаалтаар уншихад эвтэйхэн бич.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun streamReply(
        userQuestion: String,
        historyMessages: List<ChatMessageDoc>,
        latestAssessment: CardioAssessmentDoc?,
        consentShareAssessment: Boolean,
        onStreamingText: (String) -> Unit
    ): AiReplyOutcome {
        val retrievedDocs = CardioKnowledgeBase.retrieveRelevantDocs(
            query = userQuestion,
            assessment = latestAssessment,
            includeAssessmentBoost = consentShareAssessment,
            topK = 4
        )

        val useAssessmentContext = consentShareAssessment && latestAssessment != null
        val promptWithRag = buildPromptWithRag(
            userQuestion = userQuestion,
            retrievedDocs = retrievedDocs,
            assessment = if (useAssessmentContext) latestAssessment else null
        )

        val chatHistory: List<Content> = historyMessages.takeLast(8).map { msg ->
            val role = if (msg.role == "user") "user" else "model"
            content(role) { text(msg.content) }
        }

        val replyText = runWithFallback { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(promptWithRag).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onStreamingText(buffer.toString())
                }
            }
            buffer.toString()
        }

        if (replyText.isBlank()) {
            throw IllegalStateException("AI загвараас хоосон хариу ирлээ. Дахин оролдоно уу.")
        }

        return AiReplyOutcome(
            text = replyText,
            retrievedDocs = retrievedDocs,
            usedAssessmentContext = useAssessmentContext
        )
    }

    private fun buildPromptWithRag(
        userQuestion: String,
        retrievedDocs: List<KnowledgeDoc>,
        assessment: CardioAssessmentDoc?
    ): String {
        val sb = StringBuilder()

        if (assessment != null) {
            val shapTop = CardioMlEngine.reconstructFromDoc(assessment).shapContributions.take(4)
            val cholText = when (assessment.cholesterolLevel.toInt()) {
                1 -> "Хэвийн (1)"
                2 -> "Хэвийнээс дээгүүр (2)"
                else -> "Хэт өндөр (3)"
            }
            val glucText = when (assessment.glucoseLevel.toInt()) {
                1 -> "Хэвийн (1)"
                2 -> "Хэвийнээс дээгүүр (2)"
                else -> "Хэт өндөр (3)"
            }
            sb.appendLine("[ХЭРЭГЛЭГЧИЙН ЗӨВШӨӨРСӨН ML ҮНЭЛГЭЭНИЙ КОНТЕКСТ]")
            sb.appendLine("- Нас: ${assessment.ageYears}, Хүйс код: ${assessment.genderCode} (1=Эм, 2=Эр)")
            sb.appendLine("- Өндөр: ${assessment.heightCm} см, Жин: ${assessment.weightKg} кг, БЖИ: ${String.format(java.util.Locale.US, "%.1f", assessment.bmi)}")
            sb.appendLine("- Даралт: ${assessment.systolicBp}/${assessment.diastolicBp} мм.муб")
            sb.appendLine("- Холестерин: $cholText, Сахар: $glucText")
            sb.appendLine("- Зуршил: Тамхи=${if (assessment.smoking == 1L) "Тийм" else "Үгүй"}, Архи=${if (assessment.alcohol == 1L) "Тийм" else "Үгүй"}, Идэвхтэй хөдөлгөөн=${if (assessment.active == 1L) "Тийм" else "Үгүй"}")
            sb.appendLine("- ML ангилал (cardio): ${assessment.predictedClass} (${assessment.riskCategory}), Загварын магадлал: ${String.format(java.util.Locale.US, "%.0f%%", assessment.probability * 100)}")
            sb.appendLine("- Гол нөлөөлөгч SHAP хүчин зүйлс:")
            shapTop.forEach { s ->
                val dir = if (s.shapValue >= 0) "нэмэгдүүлэгч" else "бууруулагч"
                sb.appendLine("  * ${s.labelMn} (${s.valueDisplayMn}): ${String.format(java.util.Locale.US, "%+.2f", s.shapValue)} ($dir)")
            }
            sb.appendLine()
        }

        sb.appendLine("[RAG МЭДЛЭГИЙН САНГААС ТАТСАН ЭХ СУРВАЛЖУУД]")
        retrievedDocs.forEach { doc ->
            sb.appendLine("- [${doc.id}] ${doc.titleMn} (${doc.organizationMn}): ${doc.summaryMn}")
            sb.appendLine("  Яагаад чухал вэ: ${doc.whyItMattersMn}")
            sb.appendLine("  Алхмууд: ${doc.practicalStepsMn.joinToString("; ")}")
        }
        sb.appendLine()
        sb.appendLine("[ХЭРЭГЛЭГЧИЙН АСУУЛТ]")
        sb.appendLine(userQuestion)
        return sb.toString()
    }
}
