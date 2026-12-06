package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AssessmentInput
import com.example.data.model.CardioAssessmentDoc
import com.example.data.model.ChatMessageDoc
import com.example.data.model.PredictionResult
import com.example.data.model.UserProfileDoc
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ZurheeFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Firestore руу хандахын тулд Google-ээр нэвтэрнэ үү.")
    }

    suspend fun ensureUserProfile(
        userId: String,
        displayName: String,
        email: String?
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Хэрэглэгчийн UID таарахгүй байна." }
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "Зүрхээ мэд хэрэглэгч" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to (email?.trim()?.take(120) ?: ""),
                    "shareAssessmentWithAi" to true,
                    "preferredLanguage" to "mn",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank() || uid != userId) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfileDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updatePrivacySettings(
        userId: String,
        shareAssessmentWithAi: Boolean,
        preferredLanguage: String = "mn"
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Хэрэглэгчийн UID таарахгүй байна." }
            val safeLang = if (preferredLanguage in listOf("mn", "en")) preferredLanguage else "mn"
            db.collection("users").document(uid).update(
                mapOf(
                    "shareAssessmentWithAi" to shareAssessmentWithAi,
                    "preferredLanguage" to safeLang,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeAssessments(userId: String): Flow<List<CardioAssessmentDoc>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank() || uid != userId) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/assessments"
        emitAll(
            db.collection("users").document(uid).collection("assessments")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CardioAssessmentDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveAssessment(
        userId: String,
        input: AssessmentInput,
        prediction: PredictionResult
    ): Result<String> {
        var docPath = "users/$userId/assessments"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Хэрэглэгчийн UID таарахгүй байна." }
            val docRef = db.collection("users").document(uid).collection("assessments").document()
            docPath = docRef.path

            val safeAge = input.ageYears.coerceIn(18, 110)
            val safeGender = if (input.genderCode == 1) 1 else 2
            val safeHeight = input.heightCm.coerceIn(100, 230)
            val safeWeight = input.weightKg.coerceIn(30.0, 250.0)
            val safeSbp = input.systolicBp.coerceIn(70, 260)
            val safeDbp = input.diastolicBp.coerceIn(40, 160)
            val safeChol = input.cholesterolLevel.coerceIn(1, 3)
            val safeGluc = input.glucoseLevel.coerceIn(1, 3)
            val safeSmoke = if (input.smoking == 1) 1 else 0
            val safeAlco = if (input.alcohol == 1) 1 else 0
            val safeActive = if (input.active == 1) 1 else 0
            val safeBmi = input.bmi.coerceIn(10.0, 80.0)
            val safeClass = if (prediction.predictedClass == 1) 1 else 0
            val safeProb = prediction.probability.coerceIn(0.0, 1.0)
            val safeModel = prediction.modelName.trim().ifBlank { "Демо ML загвар" }.take(120)

            val payload = mapOf(
                "userId" to uid,
                "ageYears" to safeAge,
                "genderCode" to safeGender,
                "heightCm" to safeHeight,
                "weightKg" to safeWeight,
                "systolicBp" to safeSbp,
                "diastolicBp" to safeDbp,
                "cholesterolLevel" to safeChol,
                "glucoseLevel" to safeGluc,
                "smoking" to safeSmoke,
                "alcohol" to safeAlco,
                "active" to safeActive,
                "bmi" to safeBmi,
                "predictedClass" to safeClass,
                "probability" to safeProb,
                "riskCategory" to prediction.riskCategory.name,
                "modelName" to safeModel,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAssessment(userId: String, assessmentId: String): Result<Unit> {
        val docPath = "users/$userId/assessments/$assessmentId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Хэрэглэгчийн UID таарахгүй байна." }
            require(assessmentId.isNotBlank())
            db.collection("users").document(uid).collection("assessments")
                .document(assessmentId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeChatMessages(userId: String): Flow<List<ChatMessageDoc>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank() || uid != userId) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/chat_messages"
        emitAll(
            db.collection("users").document(uid).collection("chat_messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatMessageDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveChatMessage(
        userId: String,
        role: String,
        content: String,
        usedAssessmentContext: Boolean,
        sourceIds: List<String>
    ): Result<Unit> {
        var docPath = "users/$userId/chat_messages"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Хэрэглэгчийн UID таарахгүй байна." }
            val docRef = db.collection("users").document(uid).collection("chat_messages").document()
            docPath = docRef.path
            val safeRole = if (role == "user") "user" else "assistant"
            val safeContent = content.trim().ifBlank { " " }.take(6000)
            val safeSources = sourceIds.map { it.take(80) }.take(8)
            val payload = mapOf(
                "userId" to uid,
                "role" to safeRole,
                "content" to safeContent,
                "usedAssessmentContext" to usedAssessmentContext,
                "sourceIds" to safeSources,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearChatHistory(userId: String): Result<Unit> {
        val path = "users/$userId/chat_messages"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Хэрэглэгчийн UID таарахгүй байна." }
            val snap = db.collection("users").document(uid).collection("chat_messages").get().await()
            for (doc in snap.documents) {
                doc.reference.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Хэрэглэгчийн UID таарахгүй байна." }
            val userRef = db.collection("users").document(uid)
            val assessments = userRef.collection("assessments").get().await()
            for (doc in assessments.documents) {
                doc.reference.delete().await()
            }
            val messages = userRef.collection("chat_messages").get().await()
            for (doc in messages.documents) {
                doc.reference.delete().await()
            }
            userRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
