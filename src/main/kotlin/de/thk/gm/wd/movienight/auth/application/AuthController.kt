package de.thk.gm.wd.movienight.auth.application

import de.thk.gm.wd.movienight.config.JwtService
import de.thk.gm.wd.movienight.user.application.UserService
import de.thk.gm.wd.movienight.user.domain.User
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val userService: UserService,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
) {
    @PostMapping("/register")
    fun register(@RequestBody request: RegisterRequest): TokenResponse {
        if (request.username.isBlank() || request.password.isBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Benutzername und Passwort erforderlich")
        }
        if (userService.getByUsername(request.username) != null) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Benutzername ist bereits vergeben")
        }

        val user = User().apply {
            username = request.username
            email = request.email
            password = request.password
        }
        val saved = userService.save(user)
        val token = jwtService.issueToken(saved.username, saved.role.name)
        return TokenResponse(token, saved.username, saved.role.name)
    }

    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): TokenResponse {
        val user = userService.getByUsername(request.username)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Ungueltige Zugangsdaten")
        if (!passwordEncoder.matches(request.password, user.password)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Ungueltige Zugangsdaten")
        }
        val token = jwtService.issueToken(user.username, user.role.name)
        return TokenResponse(token, user.username, user.role.name)
    }
}
