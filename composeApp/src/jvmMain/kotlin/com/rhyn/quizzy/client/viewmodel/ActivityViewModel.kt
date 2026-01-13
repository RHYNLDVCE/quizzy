package com.rhyn.quizzy.client.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rhyn.quizzy.client.model.Activity
import com.rhyn.quizzy.client.model.ActivityResult
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class ActivityViewModel(
    private val client: HttpClient,
    private val baseUrl: String,
    private val getToken: () -> String
) : ViewModel() {

    private fun authHeaders() = headersOf("Authorization", "Bearer ${getToken()}")

    private val _remainingTimes = MutableStateFlow<Map<Long, Int>>(emptyMap())
    val remainingTimes: StateFlow<Map<Long, Int>> get() = _remainingTimes

    // REMOVED: private val _pausedActivities
    // We now use activity.status == "paused" from the backend.

    private val _activities = MutableStateFlow<ActivityResult<List<Activity>>>(ActivityResult.Loading)
    val activities: StateFlow<ActivityResult<List<Activity>>> get() = _activities

    private val _activityDetail = MutableStateFlow<ActivityResult<Activity>>(ActivityResult.Loading)
    val activityDetail: StateFlow<ActivityResult<Activity>> get() = _activityDetail

    // Store running jobs to cancel them on pause
    private val timerJobs = mutableMapOf<Long, Job>()

    /** Fetch all activities */
    fun fetchAllActivities() {
        if (_activities.value is ActivityResult.Loading || _activities.value is ActivityResult.Error) {
            _activities.value = ActivityResult.Loading
        }
        viewModelScope.launch {
            try {
                val list: List<Activity> = client.get("$baseUrl/activities") {
                    headers.appendAll(authHeaders())
                }.body()
                _activities.value = ActivityResult.Success(list)
            } catch (e: Exception) {
                _activities.value = ActivityResult.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }

    /** Fetch activity by ID */
    fun fetchActivityById(id: Long) {
        viewModelScope.launch {
            try {
                val activity: Activity = client.get("$baseUrl/activities/$id") {
                    headers.appendAll(authHeaders())
                }.body()
                _activityDetail.value = ActivityResult.Success(activity)
            } catch (e: ClientRequestException) {
                if (e.response.status == HttpStatusCode.NotFound) {
                    _activityDetail.value = ActivityResult.Error("Activity not found")
                } else {
                    _activityDetail.value = ActivityResult.Error(e.localizedMessage ?: "Unknown error")
                }
            } catch (e: Exception) {
                _activityDetail.value = ActivityResult.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }

    /** Create a new activity */
    fun createActivity(activity: Activity, onResult: (Long) -> Unit = {}) {
        viewModelScope.launch {
            try {
                val response: HttpResponse = client.post("$baseUrl/activities") {
                    contentType(ContentType.Application.Json)
                    headers.appendAll(authHeaders())
                    setBody(activity)
                }
                val id = response.body<Map<String, Long>>()["id"] ?: 0
                onResult(id)
                fetchAllActivities()
            } catch (e: Exception) {
                // handle error if needed
            }
        }
    }

    /** Update an activity (only if pending) */
    fun updateActivity(activity: Activity) {
        if (activity.status != "pending") return
        viewModelScope.launch {
            try {
                client.put("$baseUrl/activities/${activity.id}") {
                    contentType(ContentType.Application.Json)
                    headers.appendAll(authHeaders())
                    setBody(activity.copy(status = "pending"))
                }
                fetchAllActivities()
                fetchActivityById(activity.id)
            } catch (e: Exception) {
                // handle error
            }
        }
    }

    /** Delete an activity */
    fun deleteActivity(id: Long) {
        viewModelScope.launch {
            try {
                client.delete("$baseUrl/activities/$id") {
                    headers.appendAll(authHeaders())
                }
                fetchAllActivities()
            } catch (e: Exception) {
                // handle error
            }
        }
    }

    /** Start an activity */
    fun startActivity(id: Long, durationMinutes: Int) {
        viewModelScope.launch {
            try {
                // 1. Mark ongoing on server
                client.put("$baseUrl/activities/$id/start") { headers.appendAll(authHeaders()) }

                // 2. Refresh UI
                fetchAllActivities()
                fetchActivityById(id)

                // 3. Set initial time
                val totalSeconds = durationMinutes * 60
                _remainingTimes.update { it + (id to totalSeconds) }

                // 4. Run the loop
                runTimer(id)

            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    /** Pause the timer (Calls API) */
    fun pauseActivity(id: Long) {
        viewModelScope.launch {
            try {
                // 1. Stop local timer logic
                timerJobs[id]?.cancel()
                timerJobs.remove(id)

                // 2. Call Server to update DB status to "paused"
                client.put("$baseUrl/activities/$id/pause") {
                    headers.appendAll(authHeaders())
                }

                // 3. Refresh UI so status updates to "paused"
                fetchAllActivities()
                fetchActivityById(id)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /** Resume the timer (Calls API) */
    fun resumeActivity(id: Long) {
        viewModelScope.launch {
            try {
                // 1. Call Server to update DB status to "ongoing"
                client.put("$baseUrl/activities/$id/resume") {
                    headers.appendAll(authHeaders())
                }

                // 2. Refresh UI so status updates to "ongoing"
                fetchAllActivities()
                fetchActivityById(id)

                // 3. Restart the local timer loop (it picks up from _remainingTimes)
                runTimer(id)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /** Internal helper to run the countdown loop */
    private fun runTimer(id: Long) {
        // Cancel any existing job just in case
        timerJobs[id]?.cancel()

        val job = viewModelScope.launch {
            // Get current time from state (persisted in memory)
            var remaining = _remainingTimes.value[id] ?: 0

            // If time is somehow lost (e.g., app restart), ideally we'd fetch elapsed time from server.
            // For now, if 0, we assume it's done or not started correctly.

            while (remaining > 0) {
                delay(1000)
                remaining--
                _remainingTimes.update { it + (id to remaining) }
            }

            // Timer finished!
            if (remaining == 0) {
                completeActivity(id)
            }
        }
        timerJobs[id] = job
    }

    /** Complete activity (Manual or Auto) */
    fun completeActivity(id: Long) {
        viewModelScope.launch {
            try {
                // Stop local job
                timerJobs[id]?.cancel()
                timerJobs.remove(id)
                _remainingTimes.update { it - id }

                // Notify server
                client.put("$baseUrl/activities/$id/complete") { headers.appendAll(authHeaders()) }

                // Refresh UI
                fetchAllActivities()
                fetchActivityById(id)

            } catch (_: Exception) {}
        }
    }

    fun generateStudentToken(activityId: Long, studentId: Long, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                // Call the new route we just created in authRoutes.kt
                val response: Map<String, String> = client.post("$baseUrl/auth/student-token") {
                    headers.appendAll(authHeaders()) // Admin is asking, so send Admin Token
                    contentType(ContentType.Application.Json)
                    setBody(mapOf("activityId" to activityId, "studentId" to studentId))
                }.body()

                // Return the token string
                onResult(response["token"])
            } catch (e: Exception) {
                e.printStackTrace()
                println("Failed to generate student token: ${e.message}")
                onResult(null)
            }
        }
    }
}