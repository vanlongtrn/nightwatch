package de.thk.gm.wd.movienight.auth.application

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
)

data class LoginRequest(
    val username: String,
    val password: String,
)

data class TokenResponse(
    val token: String,
    val username: String,
    val role: String,
)
