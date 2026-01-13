package com.rhyn.quizzy.server.routes

import com.rhyn.quizzy.db.model.Admin
import com.rhyn.quizzy.db.repo.AdminRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.*
import kotlinx.coroutines.flow.toList
import kotlinx.serialization.Serializable
import java.security.MessageDigest

// DTO to match the JSON sent by the Client (has 'password', not 'passwordHash')
@Serializable
data class AdminDto(
    val username: String,
    val fullName: String,
    val password: String? = null
)

fun Route.adminRoutes(repository: AdminRepository) {

    fun hashPassword(plain: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(plain.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    route("/admins") {

        // CREATE
        post {
            val dto = call.receive<AdminDto>()

            if (dto.password.isNullOrBlank()) {
                call.respond(HttpStatusCode.BadRequest, "Password is required")
                return@post
            }

            // Map DTO -> DB Model
            val newAdmin = Admin(
                id = 0,
                username = dto.username,
                fullName = dto.fullName,
                passwordHash = hashPassword(dto.password)
            )

            try {
                val id = repository.insertAdmin(newAdmin)
                call.respond(HttpStatusCode.Created, mapOf("id" to id))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.Conflict, "Username might already exist")
            }
        }

        // UPDATE
        put("{id}") {
            val id = call.parameters["id"]?.toLongOrNull()
            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                return@put
            }

            val dto = call.receive<AdminDto>()

            // Only hash if a new password was provided
            val newHash = if (!dto.password.isNullOrBlank()) hashPassword(dto.password) else null

            repository.updateAdmin(
                id = id,
                username = dto.username,
                fullName = dto.fullName,
                passwordHash = newHash
            )
            call.respond(HttpStatusCode.OK, "Admin updated")
        }

        // LIST
        get {
            val admins = repository.getAllAdmins().toList().flatten()
            call.respond(HttpStatusCode.OK, admins)
        }

        // DELETE
        delete("{id}") {
            val id = call.parameters["id"]?.toLongOrNull()
            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                return@delete
            }
            if (repository.deleteAdminById(id)) {
                call.respond(HttpStatusCode.OK, "Admin deleted")
            } else {
                call.respond(HttpStatusCode.NotFound, "Admin not found")
            }
        }
    }
}