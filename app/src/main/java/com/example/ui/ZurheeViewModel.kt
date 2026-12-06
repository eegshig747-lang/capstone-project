package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ZurheeAiService
import com.example.data.ml.CardioMlEngine
import com.example.data.model.AssessmentInput
import com.example.data.model.CardioAssessmentDoc
import com.example.data.model.ChatMessageDoc
import com.example.data.model.PredictionResult
import com.example.data.model.UserProfileDoc
import com.example.data.rag.KnowledgeDoc
import com.example.data.repository.ZurheeFirestoreRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiChatState {
    data object Idle : AiChatState
    data object Loading : AiChatState
    data class Streaming(val partialText: String, val docs: List<KnowledgeDoc>) : AiChatState
    data class Error(val message: String) : AiChatState
}

enum class ZurheeDestination(val labelMn: String) {
    HOME("Нүүр"),
    ASSESSMENT("Үнэлгээ"),
    RESULTS("Үр дүн"),
    AI_CHAT("AI зөвлөх"),
    RECOMMENDATIONS("Зөвлөмж"),
    PROFILE("Профайл")
}

class ZurheeViewModel(
    private val repository: ZurheeFirestoreRepository,
    private val aiService: ZurheeAiService,
    private val currentUserId: String,
    private val userDisplayName: String,
    private val userEmail: String?
) : ViewModel() {

    private companion object {
        const val TAG = "ZurheeVM"
        const val STOP_TIMEOUT_MS = 5_000L
    }

    val userProfileState: StateFlow<UiState<UserProfileDoc?>> =
        repository.observeUserProfile(currentUserId)
            .map<UserProfileDoc?, UiState<UserProfileDoc?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing profile", root)
                emit(UiState.Error(root.message ?: "Профайл ачаалахад алдаа гарлаа."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val assessmentsState: StateFlow<UiState<List<CardioAssessmentDoc>>> =
        repository.observeAssessments(currentUserId)
            .map<List<CardioAssessmentDoc>, UiState<List<CardioAssessmentDoc>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing assessments", root)
                emit(UiState.Error(root.message ?: "Үнэлгээний түүх ачаалахад алдаа гарлаа."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val chatMessagesState: StateFlow<UiState<List<ChatMessageDoc>>> =
        repository.observeChatMessages(currentUserId)
            .map<List<ChatMessageDoc>, UiState<List<ChatMessageDoc>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing chat messages", root)
                emit(UiState.Error(root.message ?: "Чат түүх ачаалахад алдаа гарлаа."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    private val _currentDestination = MutableStateFlow(ZurheeDestination.HOME)
    val currentDestination: StateFlow<ZurheeDestination> = _currentDestination.asStateFlow()

    private val _backStack = MutableStateFlow<List<ZurheeDestination>>(emptyList())

    private val _selectedAssessmentId = MutableStateFlow<String?>(null)
    val selectedAssessmentId: StateFlow<String?> = _selectedAssessmentId.asStateFlow()

    private val _isSubmittingAssessment = MutableStateFlow(false)
    val isSubmittingAssessment: StateFlow<Boolean> = _isSubmittingAssessment.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _actionNotice = MutableStateFlow<String?>(null)
    val actionNotice: StateFlow<String?> = _actionNotice.asStateFlow()

    private val _aiChatState = MutableStateFlow<AiChatState>(AiChatState.Idle)
    val aiChatState: StateFlow<AiChatState> = _aiChatState.asStateFlow()

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfile(
                userId = currentUserId,
                displayName = userDisplayName,
                email = userEmail
            )
            if (result.isFailure) {
                Log.w(TAG, "Failed to ensure profile", result.exceptionOrNull())
            }
        }
    }

    fun navigateTo(destination: ZurheeDestination, addToBackStack: Boolean = true) {
        val current = _currentDestination.value
        if (current == destination) return
        if (addToBackStack) {
            _backStack.value = (_backStack.value + current).takeLast(12)
        }
        _currentDestination.value = destination
    }

    fun navigateBack(): Boolean {
        val stack = _backStack.value
        return if (stack.isNotEmpty()) {
            _currentDestination.value = stack.last()
            _backStack.value = stack.dropLast(1)
            true
        } else if (_currentDestination.value != ZurheeDestination.HOME) {
            _currentDestination.value = ZurheeDestination.HOME
            true
        } else {
            false
        }
    }

    fun selectAssessmentForDashboard(assessmentId: String) {
        _selectedAssessmentId.value = assessmentId
        navigateTo(ZurheeDestination.RESULTS)
    }

    fun clearNotices() {
        _actionError.value = null
        _actionNotice.value = null
    }

    fun submitAssessment(input: AssessmentInput) {
        if (_isSubmittingAssessment.value) return
        viewModelScope.launch {
            _isSubmittingAssessment.value = true
            _actionError.value = null
            try {
                // Brief diagnostic scan pacing so the scanning indicator feels intentional
                delay(750L)
                val prediction: PredictionResult = CardioMlEngine.predict(input)
                val saveResult = repository.saveAssessment(currentUserId, input, prediction)
                saveResult.fold(
                    onSuccess = { newDocId ->
                        _selectedAssessmentId.value = newDocId
                        _currentDestination.value = ZurheeDestination.RESULTS
                        _backStack.value = listOf(ZurheeDestination.HOME)
                        _actionNotice.value = "Үнэлгээ амжилттай хадгалагдлаа."
                    },
                    onFailure = { err ->
                        _actionError.value = err.localizedMessage ?: "Үнэлгээ хадгалахад алдаа гарлаа."
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Assessment submission failed", e)
                _actionError.value = e.localizedMessage ?: "Үнэлгээ тооцоолоход алдаа гарлаа."
            } finally {
                _isSubmittingAssessment.value = false
            }
        }
    }

    fun deleteAssessment(assessmentId: String) {
        viewModelScope.launch {
            val res = repository.deleteAssessment(currentUserId, assessmentId)
            res.fold(
                onSuccess = {
                    if (_selectedAssessmentId.value == assessmentId) {
                        _selectedAssessmentId.value = null
                    }
                    _actionNotice.value = "Үнэлгээний бичлэг устгагдлаа."
                },
                onFailure = { err ->
                    _actionError.value = err.localizedMessage ?: "Бичлэг устгахад алдаа гарлаа."
                }
            )
        }
    }

    fun updateShareAssessmentConsent(share: Boolean) {
        viewModelScope.launch {
            val res = repository.updatePrivacySettings(currentUserId, shareAssessmentWithAi = share)
            res.fold(
                onSuccess = {
                    _actionNotice.value = if (share) {
                        "AI туслахтай үнэлгээний мэдээлэл хуваалцах зөвшөөрөл идэвхэжлээ."
                    } else {
                        "AI туслахтай үнэлгээний мэдээлэл хуваалцахыг зогсоолоо."
                    }
                },
                onFailure = { err ->
                    _actionError.value = err.localizedMessage ?: "Тохиргоо шинэчлэхэд алдаа гарлаа."
                }
            )
        }
    }

    fun askAiFromResults(assessment: CardioAssessmentDoc) {
        _selectedAssessmentId.value = assessment.id
        navigateTo(ZurheeDestination.AI_CHAT)
        val prompt = "Миний сүүлийн зүрх судасны үнэлгээний үр дүн болон хамгийн их нөлөөлсөн хүчин зүйлсийг энгийн Монгол хэлээр тайлбарлаж өгнө үү?"
        sendChatMessage(prompt, overrideAssessment = assessment)
    }

    fun sendChatMessage(
        question: String,
        overrideAssessment: CardioAssessmentDoc? = null
    ) {
        val trimmed = question.trim()
        if (trimmed.isBlank()) return
        if (_aiChatState.value is AiChatState.Loading || _aiChatState.value is AiChatState.Streaming) return

        viewModelScope.launch {
            _aiChatState.value = AiChatState.Loading
            try {
                val profile = (userProfileState.value as? UiState.Success)?.data
                val consent = profile?.shareAssessmentWithAi ?: true
                val assessments = (assessmentsState.value as? UiState.Success)?.data.orEmpty()
                val activeAssessment = overrideAssessment
                    ?: assessments.firstOrNull { it.id == _selectedAssessmentId.value }
                    ?: assessments.firstOrNull()
                val history = (chatMessagesState.value as? UiState.Success)?.data.orEmpty()

                val userSave = repository.saveChatMessage(
                    userId = currentUserId,
                    role = "user",
                    content = trimmed,
                    usedAssessmentContext = consent && activeAssessment != null,
                    sourceIds = emptyList()
                )
                if (userSave.isFailure) {
                    _aiChatState.value = AiChatState.Error(
                        userSave.exceptionOrNull()?.localizedMessage ?: "Мессеж хадгалахад алдаа гарлаа."
                    )
                    return@launch
                }

                val outcome = aiService.streamReply(
                    userQuestion = trimmed,
                    historyMessages = history,
                    latestAssessment = activeAssessment,
                    consentShareAssessment = consent,
                    onStreamingText = { partial ->
                        _aiChatState.value = AiChatState.Streaming(partial, emptyList())
                    }
                )

                val assistantSave = repository.saveChatMessage(
                    userId = currentUserId,
                    role = "assistant",
                    content = outcome.text,
                    usedAssessmentContext = outcome.usedAssessmentContext,
                    sourceIds = outcome.retrievedDocs.map { it.id }
                )
                if (assistantSave.isFailure) {
                    _aiChatState.value = AiChatState.Error(
                        assistantSave.exceptionOrNull()?.localizedMessage ?: "AI хариуг хадгалахад алдаа гарлаа."
                    )
                } else {
                    _aiChatState.value = AiChatState.Idle
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat generation failed", e)
                _aiChatState.value = AiChatState.Error(
                    e.localizedMessage ?: "Зүрхээ мэд AI хариулт үүсгэхэд алдаа гарлаа."
                )
            }
        }
    }

    fun dismissAiError() {
        _aiChatState.value = AiChatState.Idle
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            val res = repository.clearChatHistory(currentUserId)
            res.fold(
                onSuccess = { _actionNotice.value = "Ярианы түүх цэвэрлэгдлээ." },
                onFailure = { err -> _actionError.value = err.localizedMessage ?: "Цэвэрлэхэд алдаа гарлаа." }
            )
        }
    }

    fun deleteAllUserData(onComplete: () -> Unit) {
        viewModelScope.launch {
            val res = repository.deleteAllUserData(currentUserId)
            res.fold(
                onSuccess = {
                    _selectedAssessmentId.value = null
                    _actionNotice.value = "Таны бүх өгөгдөл устгагдлаа."
                    onComplete()
                },
                onFailure = { err ->
                    _actionError.value = err.localizedMessage ?: "Өгөгдөл устгахад алдаа гарлаа."
                }
            )
        }
    }
}
