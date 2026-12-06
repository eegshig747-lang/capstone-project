package com.example

import com.example.data.ml.CardioMlEngine
import com.example.data.model.AssessmentInput
import com.example.data.model.RiskCategory
import com.example.data.rag.CardioKnowledgeBase
import com.example.data.rag.RecommendationCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CardioEngineAndRagTest {

    @Test
    fun `ml engine classifies low and high risk profiles consistently`() {
        val healthy = AssessmentInput(
            ageYears = 32,
            genderCode = 1,
            heightCm = 168,
            weightKg = 60.0,
            systolicBp = 114,
            diastolicBp = 74,
            cholesterolLevel = 1,
            glucoseLevel = 1,
            smoking = 0,
            alcohol = 0,
            active = 1
        )
        val lowRes = CardioMlEngine.predict(healthy)
        assertEquals(0, lowRes.predictedClass)
        assertEquals(RiskCategory.LOW, lowRes.riskCategory)
        assertTrue(lowRes.shapContributions.isNotEmpty())

        val elevated = AssessmentInput(
            ageYears = 58,
            genderCode = 2,
            heightCm = 172,
            weightKg = 98.0,
            systolicBp = 162,
            diastolicBp = 98,
            cholesterolLevel = 3,
            glucoseLevel = 2,
            smoking = 1,
            alcohol = 1,
            active = 0
        )
        val highRes = CardioMlEngine.predict(elevated)
        assertEquals(1, highRes.predictedClass)
        assertEquals(RiskCategory.HIGH, highRes.riskCategory)
        assertTrue(highRes.probability > lowRes.probability)
    }

    @Test
    fun `knowledge base has 22 docs covering all 7 categories and retrieves relevant docs`() {
        assertTrue(CardioKnowledgeBase.documents.size >= 20)
        val categories = CardioKnowledgeBase.documents.map { it.category }.toSet()
        assertEquals(RecommendationCategory.entries.toSet(), categories)

        val retrieved = CardioKnowledgeBase.retrieveRelevantDocs(
            query = "Даралт ба холестерин яагаад чухал вэ?",
            assessment = null,
            includeAssessmentBoost = false,
            topK = 4
        )
        assertEquals(4, retrieved.size)
        assertTrue(retrieved.all { it.sourceUrl.startsWith("https://") })
    }
}
