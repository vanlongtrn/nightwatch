package de.thk.gm.wd.movienight.push

import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class PushService(private val messagingTemplate: SimpMessagingTemplate) {

    // Schickt eine persoenliche Benachrichtigung an genau einen User (STOMP user-queue).
    // Der Client abonniert /user/queue/notifications.
    fun notify(username: String, text: String) {
        messagingTemplate.convertAndSendToUser(
            username,
            "/queue/notifications",
            Notification(text, Instant.now().toEpochMilli()),
        )
    }
}

data class Notification(val text: String, val timestamp: Long)
