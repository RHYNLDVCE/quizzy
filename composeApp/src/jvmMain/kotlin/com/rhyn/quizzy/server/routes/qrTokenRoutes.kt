package com.rhyn.quizzy.server.routes

import com.rhyn.quizzy.db.model.QrToken
import com.rhyn.quizzy.db.repo.QrTokenRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlinx.coroutines.flow.first

fun Route.qrTokenRoutes(repository: QrTokenRepository) {

    route("/qr-tokens") {

        // Create a new QR token
        post {
            val qrToken = call.receive<QrToken>()
            val id = repository.insertQrToken(qrToken)
            call.respond(HttpStatusCode.Created, mapOf("id" to id))
        }

        // Delete a QR token by its token string
        delete("{token}") {
            val token = call.parameters["token"]
            if (token.isNullOrBlank()) {
                call.respond(HttpStatusCode.BadRequest, "Token is required")
                return@delete
            }
            repository.deleteQrToken(token)
            call.respond(HttpStatusCode.OK, "QR token deleted")
        }

        // Get a QR token by token string
        get("{token}") {
            val token = call.parameters["token"]
            if (token.isNullOrBlank()) {
                call.respond(HttpStatusCode.BadRequest, "Token is required")
                return@get
            }
            val qrToken = repository.getQrToken(token)
            if (qrToken == null) {
                call.respond(HttpStatusCode.NotFound, "QR token not found")
            } else {
                call.respond(HttpStatusCode.OK, qrToken)
            }
        }

        // Get a QR token as a flow (first emission)
        get("{token}/flow") {
            val token = call.parameters["token"]
            if (token.isNullOrBlank()) {
                call.respond(HttpStatusCode.BadRequest, "Token is required")
                return@get
            }
            val qrToken = repository.getQrTokenFlow(token).first()
            if (qrToken == null) {
                call.respond(HttpStatusCode.NotFound, "QR token not found")
            } else {
                call.respond(HttpStatusCode.OK, qrToken)
            }
        }
    }
}
