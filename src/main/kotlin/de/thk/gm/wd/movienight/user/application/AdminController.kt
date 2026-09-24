package de.thk.gm.wd.movienight.user.application

import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin")
class AdminController(private val userService: UserService) {

    @GetMapping("/users")
    fun users(): List<UserView> =
        userService.getAll().map { UserView(it.username, it.role.name, it.email) }

    @DeleteMapping("/users/{username}")
    fun deleteUser(@PathVariable username: String) {
        userService.deleteByUsername(username)
    }

    data class UserView(val username: String, val role: String, val email: String)
}
