package com.rhyn.quizzy.server.routes

import com.rhyn.quizzy.db.repo.ActivityRepository
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import java.util.concurrent.ConcurrentHashMap

// Thread-safe map: ActivityID -> Set of Sessions
val activitySessions = ConcurrentHashMap<Long, MutableSet<DefaultWebSocketSession>>()

// UPDATE: Pass repository to check status on connect
fun Route.activitySocketRoutes(repository: ActivityRepository) {
    // Mobile clients connect here: ws://ip:port/ws/activity/{id}
    webSocket("/ws/activity/{id}") {
        val id = call.parameters["id"]?.toLongOrNull()

        if (id == null) {
            close(CloseReason(CloseReason.Codes.VIOLATED_POLICY, "Invalid ID"))
            return@webSocket
        }

        // 1. Add session
        val sessions = activitySessions.computeIfAbsent(id) {
            ConcurrentHashMap.newKeySet()
        }
        sessions.add(this)

        try {
            // 2. NEW: Immediately check and send current status
            val activity = repository.getActivityById(id)
            if (activity != null) {
                if (activity.status == "ongoing") {
                    send(Frame.Text("STATUS_UPDATE:ongoing"))
                } else if (activity.status == "completed") {
                    send(Frame.Text("STATUS_UPDATE:completed"))
                }
            }

            // 3. Keep connection alive
            for (frame in incoming) {
                // Listen for messages (optional)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            // 4. Cleanup
            sessions.remove(this)
            if (sessions.isEmpty()) {
                activitySessions.remove(id, sessions)
            }
        }
    }
}

// ... (broadcastActivityStatus remains the same) ...
suspend fun broadcastActivityStatus(activityId: Long, status: String) {
    val sessions = activitySessions[activityId] ?: return
    val message = "STATUS_UPDATE:$status"

    sessions.forEach { session ->
        try {
            session.send(Frame.Text(message))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}