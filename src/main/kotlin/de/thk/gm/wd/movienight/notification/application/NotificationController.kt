package de.thk.gm.wd.movienight.notification.application

import org.springframework.http.MediaType
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import java.security.Principal
import java.util.UUID

@Controller
@RequestMapping(produces = [MediaType.TEXT_HTML_VALUE])
class NotificationController(private val notificationService: NotificationService) {

    // Nutzer abonniert einen Film -> wird benachrichtigt, sobald er gezeigt wird
    @PostMapping("/movies/{id}/subscribe")
    fun subscribe(
        @PathVariable("id") movieId: UUID,
        principal: Principal,
        redirectAttributes: RedirectAttributes,
    ): String {
        notificationService.subscribe(principal.name, movieId)
        redirectAttributes.addFlashAttribute("info", "Du wirst benachrichtigt, sobald dieser Film gezeigt wird.")
        return "redirect:/movies"
    }
}
