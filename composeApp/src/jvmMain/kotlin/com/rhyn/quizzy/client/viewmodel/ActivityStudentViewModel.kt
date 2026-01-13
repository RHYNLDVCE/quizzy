package com.rhyn.quizzy.client.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rhyn.quizzy.client.model.Activity
import com.rhyn.quizzy.client.model.Student
import com.rhyn.quizzy.db.model.StudentActivityResult
import com.rhyn.quizzy.db.model.StudentAnswer
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ActivityStudentViewModel(
    private val httpClient: HttpClient,
    private val baseUrl: String,
    private val getToken: () -> String
) : ViewModel() {

    private val _studentsByActivity = MutableStateFlow<List<Student>>(emptyList())
    val studentsByActivity: StateFlow<List<Student>> get() = _studentsByActivity

    private val _activitiesByStudent = MutableStateFlow<List<Activity>>(emptyList())
    val activitiesByStudent: StateFlow<List<Activity>> get() = _activitiesByStudent

    // NEW: Map of StudentID -> Result
    private val _studentResults = MutableStateFlow<Map<Long, StudentActivityResult>>(emptyMap())
    val studentResults: StateFlow<Map<Long, StudentActivityResult>> get() = _studentResults

    // NEW: List of Answers for detail view
    private val _currentStudentAnswers = MutableStateFlow<List<StudentAnswer>>(emptyList())
    val currentStudentAnswers: StateFlow<List<StudentAnswer>> get() = _currentStudentAnswers

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> get() = _message

    private fun authHeader(builder: HttpRequestBuilder) {
        val token = getToken()
        if (token.isNotEmpty()) {
            builder.header(HttpHeaders.Authorization, "Bearer $token")
        }
    }

    // ... (keep add/remove methods) ...

    fun addStudentToActivity(activityId: Long, studentId: Long, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val response: HttpResponse = httpClient.post("$baseUrl/activity-students") {
                    authHeader(this)
                    contentType(ContentType.Application.Json)
                    setBody(mapOf("activityId" to activityId, "studentId" to studentId))
                }
                onResult(response.status == HttpStatusCode.Created)
                _message.value = if (response.status == HttpStatusCode.Created) "Student added" else "Failed to add student"
            } catch (e: Exception) {
                e.printStackTrace()
                _message.value = "Error adding student"
                onResult(false)
            }
        }
    }

    fun removeStudentFromActivity(activityId: Long, studentId: Long, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val response: HttpResponse = httpClient.delete("$baseUrl/activity-students") {
                    authHeader(this)
                    contentType(ContentType.Application.Json)
                    setBody(mapOf("activityId" to activityId, "studentId" to studentId))
                }
                onResult(response.status == HttpStatusCode.OK)
                _message.value = if (response.status == HttpStatusCode.OK) "Student removed" else "Failed to remove student"
            } catch (e: Exception) {
                e.printStackTrace()
                _message.value = "Error removing student"
                onResult(false)
            }
        }
    }

    fun getStudentsByActivity(activityId: Long) {
        viewModelScope.launch {
            try {
                val students: List<Student> = httpClient.get("$baseUrl/activity-students/activity/$activityId") {
                    authHeader(this)
                }.body()
                _studentsByActivity.value = students
            } catch (e: Exception) {
                e.printStackTrace()
                _studentsByActivity.value = emptyList()
                _message.value = "Failed to load students"
            }
        }
    }

    // NEW: Load scores and map them to students
    fun loadResultsForActivity(activityId: Long) {
        viewModelScope.launch {
            try {
                // 1. Get Mapping: StudentId -> ActivityStudentId
                val map: Map<String, Long> = httpClient.get("$baseUrl/activity-students/map/$activityId") {
                    authHeader(this)
                }.body()
                // Convert JSON keys (String) to Long if necessary, Ktor handles map keys as String often in JSON
                val studentIdToEnrollmentId = map.mapKeys { it.key.toLong() }

                // 2. Get Results: List<StudentActivityResult>
                val resultsList: List<StudentActivityResult> = httpClient.get("$baseUrl/student-activity-results/activity/$activityId") {
                    authHeader(this)
                }.body()

                // 3. Combine: Create Map<StudentId, StudentActivityResult>
                // We map enrollmentId -> Result first
                val enrollmentToResult = resultsList.associateBy { it.activityStudentId }

                // Now map StudentId -> Result
                val finalMap = studentIdToEnrollmentId.mapValues { (_, enrollmentId) ->
                    enrollmentToResult[enrollmentId]
                }.filterValues { it != null } as Map<Long, StudentActivityResult>

                _studentResults.value = finalMap

            } catch (e: Exception) {
                e.printStackTrace()
                println("Failed to load results: ${e.message}")
            }
        }
    }

    // NEW: Load detailed answers for a specific result
    fun loadStudentAnswers(resultId: Long) {
        viewModelScope.launch {
            try {
                val answers: List<StudentAnswer> = httpClient.get("$baseUrl/student-answers/result/$resultId") {
                    authHeader(this)
                }.body()
                _currentStudentAnswers.value = answers
            } catch (e: Exception) {
                e.printStackTrace()
                _currentStudentAnswers.value = emptyList()
            }
        }
    }

    fun clearAnswers() {
        _currentStudentAnswers.value = emptyList()
    }

    // ... (getActivitiesByStudent) ...
    fun getActivitiesByStudent(studentId: Long) {
        viewModelScope.launch {
            try {
                val activities: List<Activity> = httpClient.get("$baseUrl/activity-students/student/$studentId") {
                    authHeader(this)
                }.body()
                _activitiesByStudent.value = activities
            } catch (e: Exception) {
                e.printStackTrace()
                _activitiesByStudent.value = emptyList()
                _message.value = "Failed to load activities"
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}