package com.rhyn.quizzy

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement // 1. Add Import
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState // 2. Add Import
import com.rhyn.quizzy.client.ui.nav.AppNav
import com.rhyn.quizzy.client.viewmodel.AdminViewModel
import com.rhyn.quizzy.server.dto.JwtConfig
import com.rhyn.quizzy.server.main.startEmbeddedServer
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*

fun main() = application {

    val appScope = CoroutineScope(Dispatchers.IO)

    // Start the server
    appScope.launch {
        val jwtConfig = JwtConfig(
            secret = "super-secret-key",
            issuer = "quizzy-server",
            audience = "quizzy-client"
        )
        startEmbeddedServer(port = 8080, jwtConfig = jwtConfig)
    }

    // --- Create Ktor client with JSON support ---
    val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(
                Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                }
            )
        }
    }

    val baseUrl = "http://localhost:8080"

    // Create ViewModel
    val adminViewModel = AdminViewModel(client, baseUrl)

    // 3. Create the window state set to Maximized
    val windowState = rememberWindowState(placement = WindowPlacement.Maximized)

    // Compose window
    Window(
        onCloseRequest = ::exitApplication,
        title = "Quizzy Admin",
        state = windowState // 4. Apply the state here
    ) {
        // Pass client and baseUrl to AppNav
        AppNav(adminViewModel, client, baseUrl)
    }
}