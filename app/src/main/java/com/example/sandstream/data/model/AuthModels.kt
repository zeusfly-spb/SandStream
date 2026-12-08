package com.example.sandstream.data.model

data class RegistrationRequest(
    val email: String,
    val password: String,
    val first_name: String,
    val last_name: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthUser(
    val id: Int,
    val email: String,
    val first_name: String,
    val last_name: String,
    val phone: String = "",
    val is_staff: Boolean = false,
    val is_superuser: Boolean = false
)

data class AuthResponse(
    val token: String,
    val user: AuthUser
)

data class CurrentUserResponse(
    val user: AuthUser
)
