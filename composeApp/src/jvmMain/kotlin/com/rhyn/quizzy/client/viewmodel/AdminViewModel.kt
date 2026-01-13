package com.rhyn.quizzy.client.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rhyn.quizzy.client.model.Admin
import com.rhyn.quizzy.client.model.LoginRequest
import com.rhyn.quizzy.client.model.LoginResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AdminViewModel(private val client: HttpClient, private val baseUrl: String) : ViewModel() {

    private val _admins = MutableStateFlow<List<Admin>>(emptyList())
    val admins: StateFlow<List<Admin>> = _admins

    private val _loginResult = MutableStateFlow<String?>(null) // JWT token
    val loginResult: StateFlow<String?> = _loginResult

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // --- HELPER: Attach JWT Token ---
    private fun HttpRequestBuilder.addAuth() {
        _loginResult.value?.let { token ->
            header(HttpHeaders.Authorization, "Bearer $token")
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            try {
                // Public Route (No Auth needed)
                val response = client.post("$baseUrl/admins/login") {
                    contentType(ContentType.Application.Json)
                    setBody(LoginRequest(username, password))
                }

                when (response.status) {
                    HttpStatusCode.OK -> {
                        val loginResponse: LoginResponse = response.body()
                        _loginResult.value = loginResponse.token
                        _error.value = null
                    }
                    HttpStatusCode.Unauthorized -> {
                        _error.value = "Invalid username or password"
                        _loginResult.value = null
                    }
                    else -> {
                        _error.value = "Unexpected error: ${response.status}"
                        _loginResult.value = null
                    }
                }
            } catch (e: Exception) {
                _error.value = e.message
                _loginResult.value = null
            }
        }
    }

    fun fetchAdmins() {
        viewModelScope.launch {
            try {
                // Protected Route
                val response: List<Admin> = client.get("$baseUrl/admins") {
                    addAuth()
                }.body()
                _admins.value = response
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun createAdmin(admin: Admin, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val response: HttpResponse = client.post("$baseUrl/admins") {
                    addAuth() // <--- JWT Added
                    contentType(ContentType.Application.Json)
                    setBody(admin)
                }
                if (response.status == HttpStatusCode.Created) {
                    fetchAdmins()
                    onSuccess()
                } else {
                    _error.value = "Failed to create: ${response.status}"
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun updateAdmin(admin: Admin, onSuccess: () -> Unit = {}) {
        if (admin.id == null) return
        viewModelScope.launch {
            try {
                val response: HttpResponse = client.put("$baseUrl/admins/${admin.id}") {
                    addAuth() // <--- JWT Added
                    contentType(ContentType.Application.Json)
                    setBody(admin)
                }
                if (response.status == HttpStatusCode.OK) {
                    fetchAdmins()
                    onSuccess()
                } else {
                    _error.value = "Failed to update: ${response.status}"
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun deleteAdmin(id: Long) {
        viewModelScope.launch {
            try {
                val response: HttpResponse = client.delete("$baseUrl/admins/$id") {
                    addAuth() // <--- JWT Added
                }
                if (response.status == HttpStatusCode.OK) {
                    fetchAdmins()
                } else {
                    _error.value = "Failed to delete: ${response.status}"
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}