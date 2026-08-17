package de.thk.gm.wd.movienight.chat.domain

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface ChatMessageRepository : CrudRepository<ChatMessage, UUID> {
    // Alle Nachrichten eines Filmabends, chronologisch sortiert (fuer den Verlauf)
    fun findByMovienightIdOrderByCreatedAt(movienightId: UUID): List<ChatMessage>
}
