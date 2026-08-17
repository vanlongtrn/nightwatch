package de.thk.gm.wd.movienight.user.application

import de.thk.gm.wd.movienight.user.domain.Role
import de.thk.gm.wd.movienight.user.domain.User
import org.springframework.boot.CommandLineRunner
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Component

// Legt beim Start den Admin an, falls er noch nicht existiert.
// Normale Nutzer registrieren sich selbst über /register.
@Component
class AdminInitializer(private val userService: UserService) : CommandLineRunner {
    override fun run(vararg args: String) {
        if (userService.getByUsername("admin@vanlong.de") == null) {
            val admin = User()
            admin.username = "admin@vanlong.de"
            admin.email = "admin@vanlong.de"
            admin.password = "12345"
            admin.role = Role.ADMIN
            try {
                userService.save(admin)
            } catch (e: DataIntegrityViolationException) {
                // Andere Instanz hat den Admin im selben Moment bereits angelegt -> ignorieren
            }
        }
    }
}
