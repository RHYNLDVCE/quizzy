package com.rhyn.quizzy.server.routes

import com.rhyn.quizzy.db.model.StudentActivityResult
import com.rhyn.quizzy.db.repo.ActivityStudentRepository
import com.rhyn.quizzy.db.repo.StudentActivityResultRepository
import com.rhyn.quizzy.db.repo.StudentAnswerRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import kotlinx.coroutines.flow.toList
import kotlinx.serialization.Serializable
import java.time.Instant

// NEW: Data class to fix Serialization Error
@Serializable
data class QuizFinishResponse(
    val message: String,
    val score: Long
)

fun Route.studentActivityResultRoutes(
    repository: StudentActivityResultRepository,
    answerRepository: StudentAnswerRepository,
    activityStudentRepo: ActivityStudentRepository // <--- ADDED REPO
) {

    route("/student-activity-results") {

        // ====================================================
        // 1. SHARED ROUTES (Accessible by Admin OR Student)
        // ====================================================
        authenticate("auth-jwt", "student-auth") {

            // START QUIZ: Create a new result record
            post {
                // 1. Get IDs from the Token
                val principal = call.principal<JWTPrincipal>()
                val studentId = principal?.payload?.getClaim("studentId")?.asLong()
                val activityId = principal?.payload?.getClaim("activityId")?.asLong()

                val rawResult = call.receive<StudentActivityResult>()

                // 2. Resolve the correct Enrollment ID
                val correctEnrollmentId: Long? = if (studentId != null && activityId != null) {
                    activityStudentRepo.getEnrollmentId(activityId, studentId)
                } else {
                    // Fallback (e.g. for testing) - blindly trust client
                    rawResult.activityStudentId
                }

                if (correctEnrollmentId == null) {
                    call.respond(HttpStatusCode.Forbidden, "Student not assigned to this activity")
                    return@post
                }

                // 3. Create result with the CORRECT ID
                val finalResult = rawResult.copy(activityStudentId = correctEnrollmentId)
                val id = repository.addStudentActivityResult(finalResult)

                call.respond(HttpStatusCode.Created, mapOf("id" to id))
            }

            // FINISH QUIZ: Calculate Score & Close Session
            post("{id}/finish") {
                val id = call.parameters["id"]?.toLongOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                    return@post
                }

                // 1. Calculate Score
                val correctCount = answerRepository.countCorrectAnswersByResult(id)

                // 2. Fetch & Update Result
                val existingResult = repository.getStudentActivityResultById(id)

                if (existingResult != null) {
                    val updatedResult = existingResult.copy(
                        score = correctCount.toInt(),
                        completedAt = Instant.now().toString()
                    )
                    repository.updateStudentActivityResult(updatedResult)

                    // 3. FIX: Use Data Class instead of Map to prevent crash
                    call.respond(HttpStatusCode.OK, QuizFinishResponse(
                        message = "Quiz finished",
                        score = correctCount
                    ))
                } else {
                    call.respond(HttpStatusCode.NotFound, "Result not found")
                }
            }

            // GET Result
            get("{id}") {
                val id = call.parameters["id"]?.toLongOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                    return@get
                }
                val result = repository.getStudentActivityResultById(id)
                if (result == null) {
                    call.respond(HttpStatusCode.NotFound, "Student activity result not found")
                } else {
                    call.respond(HttpStatusCode.OK, result)
                }
            }
        }

        // ====================================================
        // 2. ADMIN ONLY ROUTES (Restricted)
        // ====================================================
        authenticate("auth-jwt") {
            // Get results for a specific activity
            get("activity/{activityId}") {
                val activityId = call.parameters["activityId"]?.toLongOrNull()
                if (activityId == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid activityId")
                    return@get
                }
                val results = repository.getResultsByActivityId(activityId).toList().flatten()
                call.respond(HttpStatusCode.OK, results)
            }

            // Update result
            put("{id}") {
                val id = call.parameters["id"]?.toLongOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                    return@put
                }
                val result = call.receive<StudentActivityResult>().copy(id = id)
                repository.updateStudentActivityResult(result)
                call.respond(HttpStatusCode.OK, "Student activity result updated")
            }

            // Delete result
            delete("{id}") {
                val id = call.parameters["id"]?.toLongOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                    return@delete
                }
                repository.deleteStudentActivityResult(id)
                call.respond(HttpStatusCode.OK, "Student activity result deleted")
            }

            // Get all
            get {
                val results = repository.getAllStudentActivityResults().toList().flatten()
                call.respond(HttpStatusCode.OK, results)
            }

            // Get by enrollment
            get("enrollment/{activityStudentId}") {
                val activityStudentId = call.parameters["activityStudentId"]?.toLongOrNull()
                if (activityStudentId == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid activityStudentId")
                    return@get
                }
                val results = repository.getStudentActivityResultsByEnrollment(activityStudentId).toList().flatten()
                call.respond(HttpStatusCode.OK, results)
            }

            // Count
            get("count") {
                val count = repository.countStudentActivityResults()
                call.respond(HttpStatusCode.OK, mapOf("count" to count))
            }
        }
    }
}