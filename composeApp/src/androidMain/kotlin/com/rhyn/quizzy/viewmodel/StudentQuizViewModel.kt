// file: src/androidMain/kotlin/com/rhyn/quizzy/viewmodel/StudentQuizViewModel.kt
package com.rhyn.quizzy.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rhyn.quizzy.db.model.Question
import com.rhyn.quizzy.db.model.StudentAnswer
import com.rhyn.quizzy.db.model.StudentActivityResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class QrData(
    val token: String,
    val activity_id: Long,
    val student_id: Long
)

@Serializable
data class QuizFinishResponse(
    val message: String,
    val score: Long
)

sealed class QuizState {
    object Idle : QuizState()
    object Connecting : QuizState()
    object WaitingForHost : QuizState()
    object Paused : QuizState()
    data class InProgress(val questions: List<Question>, val currentIndex: Int = 0) : QuizState()
    data class Completed(val score: Int, val totalQuestions: Int) : QuizState()
    data class Error(val message: String) : QuizState()
}

class StudentQuizViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<QuizState>(QuizState.Idle)
    val uiState: StateFlow<QuizState> = _uiState

    // --- CHANGED: Use a full Connection String (IP:Port) ---
    val connectionString = MutableStateFlow("192.168.1.163:8080")

    // Helper to extract Host (IP)
    private val host: String
        get() = connectionString.value.substringBefore(":")

    // Helper to extract Port (defaults to 8080 if missing or invalid)
    private val port: Int
        get() = connectionString.value.substringAfter(":", "8080").toIntOrNull() ?: 8080

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(WebSockets)
    }

    private var authToken: String? = null
    private var currentResultId: Long = 0
    private var currentStudentId: Long = 0
    private var currentActivityId: Long = 0

    fun resetState() {
        _uiState.value = QuizState.Idle
        authToken = null
        currentResultId = 0
        currentStudentId = 0
        currentActivityId = 0
    }

    fun joinQuiz(qrJson: String) {
        if (_uiState.value is QuizState.Connecting || _uiState.value is QuizState.WaitingForHost) return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiState.value = QuizState.Connecting
                Log.d("Quizzy", "Parsing QR: $qrJson")

                val data = Json.decodeFromString<QrData>(qrJson)
                authToken = data.token
                currentStudentId = data.student_id
                currentActivityId = data.activity_id

                connectToSocket(data.activity_id)

            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = QuizState.Error("Invalid QR Code: ${e.message}")
            }
        }
    }

    private suspend fun connectToSocket(activityId: Long) {
        try {
            val pathStr = "/ws/activity/$activityId"
            // --- UPDATED: Use dynamic host and port ---
            client.webSocket(method = HttpMethod.Get, host = host, port = port, path = pathStr) {
                Log.d("Quizzy", "Connected to socket for activity $activityId")

                if (_uiState.value !is QuizState.InProgress && _uiState.value !is QuizState.Paused) {
                    _uiState.value = QuizState.WaitingForHost
                }

                try {
                    for (frame in incoming) {
                        if (frame is Frame.Text) {
                            val text = frame.readText()
                            Log.d("Quizzy", "Socket message: $text")

                            when {
                                text.contains("ongoing") -> {
                                    val currentState = _uiState.value
                                    if (currentState is QuizState.Paused) {
                                        fetchQuestions(activityId)
                                    } else if (currentState is QuizState.WaitingForHost) {
                                        initializeQuizSession()
                                        fetchQuestions(activityId)
                                    } else {
                                        if (currentResultId == 0L) {
                                            initializeQuizSession()
                                        }
                                        fetchQuestions(activityId)
                                    }
                                }
                                text.contains("paused") -> {
                                    _uiState.value = QuizState.Paused
                                }
                                text.contains("completed") -> {
                                    _uiState.value = QuizState.Completed(0, 0)
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("Quizzy", "Socket Error: ${e.message}")
                }
            }
        } catch (e: Exception) {
            _uiState.value = QuizState.Error("Connection failed: ${e.message}")
        }
    }

    private suspend fun initializeQuizSession() {
        try {
            val attempt = StudentActivityResult(
                id = 0,
                activityStudentId = 0,
                score = null,
                startedAt = System.currentTimeMillis().toString(),
                completedAt = null
            )
            // --- UPDATED: Use dynamic host and port ---
            val response = client.post("http://$host:$port/student-activity-results") {
                contentType(ContentType.Application.Json)
                header("Authorization", "Bearer $authToken")
                setBody(attempt)
            }

            val responseMap = response.body<Map<String, Long>>()
            currentResultId = responseMap["id"] ?: 0L
            Log.d("Quizzy", "Session Started. Result ID: $currentResultId")

        } catch (e: Exception) {
            Log.e("Quizzy", "Failed to init session: ${e.message}")
            currentResultId = 0
        }
    }

    private fun fetchQuestions(activityId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // --- UPDATED: Use dynamic host and port ---
                val questions: List<Question> = client.get("http://$host:$port/questions/activity/$activityId") {
                    header("Authorization", "Bearer $authToken")
                }.body()

                if (questions.isNotEmpty()) {
                    _uiState.value = QuizState.InProgress(questions)
                } else {
                    _uiState.value = QuizState.Error("No questions found.")
                }
            } catch (e: Exception) {
                _uiState.value = QuizState.Error("Failed to load questions: ${e.message}")
            }
        }
    }

    fun submitAnswer(question: Question, answer: String) {
        val currentState = _uiState.value
        if (currentState is QuizState.InProgress) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val payload = StudentAnswer(
                        id = 0,
                        studentActivityResultId = currentResultId,
                        questionId = question.id,
                        selectedOption = answer
                    )
                    // --- UPDATED: Use dynamic host and port ---
                    client.post("http://$host:$port/student-answers") {
                        contentType(ContentType.Application.Json)
                        header("Authorization", "Bearer $authToken")
                        setBody(payload)
                    }

                    val nextIndex = currentState.currentIndex + 1
                    if (nextIndex < currentState.questions.size) {
                        _uiState.value = currentState.copy(currentIndex = nextIndex)
                    } else {
                        finishQuiz()
                    }

                } catch (e: Exception) {
                    Log.e("Quizzy", "Submission failed: ${e.message}")
                }
            }
        }
    }

    private suspend fun finishQuiz() {
        try {
            Log.d("Quizzy", "Finishing quiz result #$currentResultId")

            val totalQuestions = (_uiState.value as? QuizState.InProgress)?.questions?.size ?: 0
            // --- UPDATED: Use dynamic host and port ---
            val response = client.post("http://$host:$port/student-activity-results/$currentResultId/finish") {
                contentType(ContentType.Application.Json)
                header("Authorization", "Bearer $authToken")
            }

            val responseBody = response.body<QuizFinishResponse>()
            val finalScore = responseBody.score.toInt()

            _uiState.value = QuizState.Completed(
                score = finalScore,
                totalQuestions = totalQuestions
            )

        } catch (e: Exception) {
            Log.e("Quizzy", "Finish failed: ${e.message}")
            _uiState.value = QuizState.Completed(0, 0)
        }
    }
}