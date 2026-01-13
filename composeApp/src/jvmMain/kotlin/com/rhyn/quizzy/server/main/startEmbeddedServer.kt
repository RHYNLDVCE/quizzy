package com.rhyn.quizzy.server.main

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.rhyn.quizzy.database.QuizzyDB
import com.rhyn.quizzy.db.helper.DatabaseHelper
import com.rhyn.quizzy.db.model.Admin
import com.rhyn.quizzy.db.repo.*
import com.rhyn.quizzy.server.dto.JwtConfig
import com.rhyn.quizzy.server.plugins.configureAuthentication
import com.rhyn.quizzy.server.plugins.configureContentNegotiation
import com.rhyn.quizzy.server.plugins.configureCors
import com.rhyn.quizzy.server.plugins.configureStatusPages
import com.rhyn.quizzy.server.routes.activityRoutes
import com.rhyn.quizzy.server.routes.activitySocketRoutes
import com.rhyn.quizzy.server.routes.activityStudentRoutes
import com.rhyn.quizzy.server.routes.adminLoginRoute
import com.rhyn.quizzy.server.routes.adminRoutes
import com.rhyn.quizzy.server.routes.authRoutes
import com.rhyn.quizzy.server.routes.qrTokenRoutes
import com.rhyn.quizzy.server.routes.questionsRoutes
import com.rhyn.quizzy.server.routes.studentActivityResultRoutes
import com.rhyn.quizzy.server.routes.studentAnswerRoutes
import com.rhyn.quizzy.server.routes.studentRoutes
import io.ktor.server.application.*
import io.ktor.server.auth.authenticate
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import java.io.File
import java.security.MessageDigest
import io.ktor.server.websocket.*
import kotlin.time.Duration.Companion.seconds

fun startEmbeddedServer(port: Int, jwtConfig: JwtConfig) {
    embeddedServer(Netty, port = port) {
        configureKtor(jwtConfig)
    }.start(wait = false)

    println("📡 Embedded server running at http://localhost:$port")
}

fun Application.configureWebSockets() {
    install(WebSockets) {
        pingPeriod = 15.seconds
        timeout = 15.seconds
        maxFrameSize = Long.MAX_VALUE
        masking = false
    }
}

fun Application.configureKtor(jwtConfig: JwtConfig) {

    // Plugins
    configureContentNegotiation()
    configureCors()
    configureStatusPages()
    configureAuthentication(jwtConfig)
    configureWebSockets()

    // Database setup
    val dbFile = File("quizzy.db")
    // FIX: Check if file is missing BEFORE creating the driver or executing commands
    val mustCreateSchema = !dbFile.exists()

    val driver = JdbcSqliteDriver("jdbc:sqlite:${dbFile.path}")

    if (mustCreateSchema) {
        QuizzyDB.Schema.create(driver)
    }

    // Now it's safe to run pragmas
    driver.execute(null, "PRAGMA foreign_keys = ON;", 0)

    val db = QuizzyDB(driver)
    val dbHelper = DatabaseHelper(db, Dispatchers.IO)

    // Repositories
    val adminRepo = AdminRepository(dbHelper)
    val studentRepo = StudentRepository(db = db, ioDispatcher = Dispatchers.IO)
    val activityRepo = ActivityRepository(db = db, ioDispatcher = Dispatchers.IO)
    val activityStudentRepo = ActivityStudentRepository(db = db, ioDispatcher = Dispatchers.IO)
    val questionRepo = QuestionsRepository(db = db, ioDispatcher = Dispatchers.IO)
    val resultsRepo = StudentActivityResultRepository(db = db, ioDispatcher = Dispatchers.IO)
    val studentAnswerRepo = StudentAnswerRepository(db = db, ioDispatcher = Dispatchers.IO)
    val qrRepo = QrTokenRepository(db = db, ioDispatcher = Dispatchers.IO)

    // Ensure default admin
    runBlocking(Dispatchers.IO) {
        // This check was crashing because the table didn't exist
        if (adminRepo.getByUsername("admin") == null) {
            val hashedPassword = hashPassword("admin123")
            adminRepo.insertAdmin(
                admin = Admin(
                    id = 0L,
                    username = "admin",
                    passwordHash = hashedPassword,
                    fullName = "Default Admin"
                )
            )
            println("✓ Default admin created (username=admin, password=admin123)")
        } else {
            println("✓ Default admin exists, skipping auto-create")
        }
    }

    // JWT token generator (For Admin Login)
    val generateJwt: (Long, String) -> String = { adminId, username ->
        jwtConfig.generateToken(adminId, username)
    }

    // Routing
    routing {
        get("/") { call.respondText("Quizzy Embedded Server Running") }

        // Public login route
        adminLoginRoute(adminRepo, generateJwt)
        activitySocketRoutes(
            repository = activityRepo
        )

        // Questions Routes
        questionsRoutes(questionRepo)
        studentAnswerRoutes(studentAnswerRepo)
        studentActivityResultRoutes(resultsRepo, studentAnswerRepo, activityStudentRepo)

        // JWT-protected routes
        authenticate("auth-jwt") {
            authRoutes(jwtConfig)

            adminRoutes(adminRepo)
            studentRoutes(studentRepo)
            activityRoutes(activityRepo)
            activityStudentRoutes(activityStudentRepo)

            qrTokenRoutes(qrRepo)
        }
    }
}

/**
 * Hash a password using SHA-256
 */
private fun hashPassword(plain: String): String {
    val md = MessageDigest.getInstance("SHA-256")
    val digest = md.digest(plain.toByteArray())
    return digest.joinToString("") { "%02x".format(it) }
}