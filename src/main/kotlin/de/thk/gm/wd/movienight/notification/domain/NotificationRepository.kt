package de.thk.gm.wd.movienight.notification.domain

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface NotificationRepository : CrudRepository<Notification, UUID> {
    // Ungelesene Benachrichtigungen eines Nutzers (fuer die Anzeige beim Seitenaufruf)
    fun findByUsernameAndIsReadFalseOrderByCreatedAt(username: String): List<Notification>
}
