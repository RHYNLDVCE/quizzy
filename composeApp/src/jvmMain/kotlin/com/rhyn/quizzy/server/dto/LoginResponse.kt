package com.rhyn.quizzy.server.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val id: Long,
    val username: String,
    val fullName: String,
    val token: String
)
