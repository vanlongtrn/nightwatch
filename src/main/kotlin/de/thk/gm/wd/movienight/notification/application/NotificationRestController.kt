package de.thk.gm.wd.movienight.notification.application

import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.security.Principal

@RestController
@RequestMapping("/api/notifications", produces = [MediaType.APPLICATION_JSON_VALUE])
class NotificationRestController(private val notificationService: NotificationService) {

    // Liefert die ungelesenen Benachrichtigungen des eingeloggten Nutzers und
    // markiert sie als gelesen. Wird beim Seitenaufruf per JavaScript abgefragt.
    @GetMapping("/unread")
    fun unread(principal: Principal?): List<String> {
        val username = principal?.name ?: return emptyList()
        return notificationService.consumeUnread(username)
    }
}
