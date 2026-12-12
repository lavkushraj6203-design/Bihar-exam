package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.BiharExamRepository
import com.example.data.model.CustomQuestion
import com.example.data.model.LeaderboardEntry
import com.example.data.model.QuestionBank
import com.example.data.model.QuizQuestion
import com.example.data.model.TestAttempt
import com.example.data.model.TestSeriesDefinition
import com.example.data.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class QuizSessionState(
    val test: TestSeriesDefinition,
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val markedForReview: Set<Int> = emptySet(),
    val remainingSeconds: Int,
    val totalDurationSeconds: Int,
    val isSubmitted: Boolean = false,
    val isSavingResult: Boolean = false,
    val saveError: String? = null
) {
    val correctCount: Int
        get() = questions.indices.count { idx -> selectedAnswers[idx] == questions[idx].correctIndex }

    val wrongCount: Int
        get() = questions.indices.count { idx ->
            val ans = selectedAnswers[idx]
            ans != null && ans != questions[idx].correctIndex
        }

    val skippedCount: Int
        get() = questions.size - selectedAnswers.size

    val scorePercent: Int
        get() = if (questions.isEmpty()) 0 else ((correctCount * 100f) / questions.size).toInt().coerceIn(0, 100)
}

class MainViewModel(
    private val repository: BiharExamRepository,
    private val currentUserId: String,
    private val initialDisplayName: String
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            emit(unwrapFirestoreError(error, "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val attemptsState: StateFlow<UiState<List<TestAttempt>>> = repository.observeTestAttempts(currentUserId)
        .map<List<TestAttempt>, UiState<List<TestAttempt>>> { UiState.Success(it) }
        .catch { error ->
            emit(unwrapFirestoreError(error, "Failed to load test history"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val customQuestionsState: StateFlow<UiState<List<CustomQuestion>>> = repository.observeCustomQuestions(currentUserId)
        .map<List<CustomQuestion>, UiState<List<CustomQuestion>>> { UiState.Success(it) }
        .catch { error ->
            emit(unwrapFirestoreError(error, "Failed to load custom questions"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = repository.observeLeaderboard()
        .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
        .catch { error ->
            emit(unwrapFirestoreError(error, "Failed to load All India Ranking"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _quizSession = MutableStateFlow<QuizSessionState?>(null)
    val quizSession: StateFlow<QuizSessionState?> = _quizSession.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureProfileInitialized(initialDisplayName)
        }
    }

    private fun unwrapFirestoreError(error: Throwable, fallbackMessage: String): UiState.Error {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, fallbackMessage, rootError)
        return UiState.Error(rootError.localizedMessage ?: fallbackMessage)
    }

    fun startTest(test: TestSeriesDefinition) {
        val customList = (customQuestionsState.value as? UiState.Success)?.data ?: emptyList()
        val questions = QuestionBank.questionsForTest(test, customList)
        if (questions.isEmpty()) {
            _snackbarMessage.value = "Add at least one custom question to start this practice bank."
            return
        }
        val totalSeconds = (test.durationMinutes * 60).coerceAtLeast(questions.size * 30)
        _quizSession.value = QuizSessionState(
            test = test,
            questions = questions,
            currentIndex = 0,
            remainingSeconds = totalSeconds,
            totalDurationSeconds = totalSeconds
        )
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _quizSession.value ?: break
                if (current.isSubmitted) break
                val nextSeconds = current.remainingSeconds - 1
                if (nextSeconds <= 0) {
                    _quizSession.update { it?.copy(remainingSeconds = 0) }
                    submitQuiz()
                    break
                } else {
                    _quizSession.update { it?.copy(remainingSeconds = nextSeconds) }
                }
            }
        }
    }

    fun selectOption(optionIndex: Int) {
        _quizSession.update { session ->
            if (session == null || session.isSubmitted) return@update session
            val updated = session.selectedAnswers.toMutableMap()
            updated[session.currentIndex] = optionIndex
            session.copy(selectedAnswers = updated)
        }
    }

    fun toggleMarkForReview() {
        _quizSession.update { session ->
            if (session == null || session.isSubmitted) return@update session
            val updated = session.markedForReview.toMutableSet()
            if (session.currentIndex in updated) {
                updated.remove(session.currentIndex)
            } else {
                updated.add(session.currentIndex)
            }
            session.copy(markedForReview = updated)
        }
    }

    fun goToQuestion(index: Int) {
        _quizSession.update { session ->
            if (session == null) return@update null
            session.copy(currentIndex = index.coerceIn(0, session.questions.lastIndex))
        }
    }

    fun submitQuiz() {
        val current = _quizSession.value ?: return
        if (current.isSubmitted) return
        timerJob?.cancel()
        _quizSession.value = current.copy(isSubmitted = true, isSavingResult = true, saveError = null)

        val elapsed = (current.totalDurationSeconds - current.remainingSeconds).coerceAtLeast(1)
        viewModelScope.launch {
            val result = repository.recordTestAttempt(
                userId = currentUserId,
                testId = current.test.id,
                testTitle = current.test.title,
                examCategory = current.test.examCategory,
                subject = current.test.subjectFilter ?: "Mixed",
                totalQuestions = current.questions.size,
                correctCount = current.correctCount,
                wrongCount = current.wrongCount,
                skippedCount = current.skippedCount,
                scorePercent = current.scorePercent,
                durationSeconds = elapsed
            )
            _quizSession.update { latest ->
                latest?.copy(
                    isSavingResult = false,
                    saveError = result.exceptionOrNull()?.localizedMessage
                )
            }
            if (result.isSuccess) {
                _snackbarMessage.value = "Score synced to your profile & All India Ranking!"
            }
        }
    }

    fun exitQuiz() {
        timerJob?.cancel()
        _quizSession.value = null
    }

    fun updateProfile(displayName: String, targetExam: String, roleLabel: String) {
        viewModelScope.launch {
            val result = repository.updateProfilePreferences(currentUserId, displayName, targetExam, roleLabel)
            _snackbarMessage.value = if (result.isSuccess) {
                "Profile updated"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Failed to update profile"
            }
        }
    }

    fun addCustomQuestion(
        examCategory: String,
        subject: String,
        questionText: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String?
    ) {
        viewModelScope.launch {
            val result = repository.addCustomQuestion(
                userId = currentUserId,
                examCategory = examCategory,
                subject = subject,
                questionText = questionText,
                options = options,
                correctIndex = correctIndex,
                explanation = explanation
            )
            _snackbarMessage.value = if (result.isSuccess) {
                "Question added to your Custom Bank"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Could not save question"
            }
        }
    }

    fun deleteCustomQuestion(questionId: String) {
        viewModelScope.launch {
            val result = repository.deleteCustomQuestion(currentUserId, questionId)
            _snackbarMessage.value = if (result.isSuccess) {
                "Question removed"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Could not remove question"
            }
        }
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
