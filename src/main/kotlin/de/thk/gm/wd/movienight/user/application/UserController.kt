package de.thk.gm.wd.movienight.user.application

import de.thk.gm.wd.movienight.user.domain.User
import org.springframework.http.MediaType
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
@RequestMapping(produces = [MediaType.TEXT_HTML_VALUE])
class UserController(private val userService: UserService) {

    @GetMapping("/register")
    fun showRegister(): String {
        return "users/register"
    }

    @GetMapping("/admin/dashboard")
    fun showAdminDashboard(model: Model): String {
        model.addAttribute("users", userService.getAll())
        return "admin/dashboard"
    }

    @PostMapping("/register")
    fun register(
        username: String,
        email: String,
        password: String,
        passwordConfirm: String,
        redirectAttributes: RedirectAttributes,
    ): String {
        if (username.isBlank() || password.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Benutzername und Passwort dürfen nicht leer sein")
            return "redirect:/register"
        }
        if (password != passwordConfirm) {
            redirectAttributes.addFlashAttribute("error", "Passwörter stimmen nicht überein")
            return "redirect:/register"
        }
        if (userService.getByUsername(username) != null) {
            redirectAttributes.addFlashAttribute("error", "Benutzername ist bereits vergeben")
            return "redirect:/register"
        }

        val user = User()
        user.username = username
        user.email = email
        user.password = password
        userService.save(user) // verschlüsselt das Passwort

        redirectAttributes.addFlashAttribute("success", "Registrierung erfolgreich, bitte einloggen")
        return "redirect:/login"
    }
}
