package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class User(
    val id: String,
    val username: String,
    val email: String? = null
)

@Serializable
data class RegisterResponse(
    val message: String,
    val data: User? = null
)

@Serializable
data class LoginResponse(
    val message: String,
    val token: String,
    val user: User
)