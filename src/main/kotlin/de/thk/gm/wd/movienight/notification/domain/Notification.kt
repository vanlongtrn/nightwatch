package de.thk.gm.wd.movienight.notification.domain

import jakarta.persistence.Entity
import jakarta.persistence.Id
import java.time.LocalDateTime
import java.util.UUID

// Eine konkrete, dauerhaft gespeicherte Benachrichtigung fuer einen Nutzer.
@Entity
class Notification {
    @Id
    val id: UUID = UUID.randomUUID()

    var username: String = ""
    var message: String = ""
    var isRead: Boolean = false
    var createdAt: LocalDateTime = LocalDateTime.now()
}
