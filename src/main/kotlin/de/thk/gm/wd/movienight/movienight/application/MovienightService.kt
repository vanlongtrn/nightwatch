package de.thk.gm.wd.movienight.movienight.application

import de.thk.gm.wd.movienight.chat.domain.ChatMessageRepository
import de.thk.gm.wd.movienight.joinrequest.domain.JoinRequestRepository
import de.thk.gm.wd.movienight.movienight.domain.Movienight
import de.thk.gm.wd.movienight.movienight.domain.MovienightRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class MovienightService(
    val movienightRepository: MovienightRepository,
    val joinRequestRepository: JoinRequestRepository,
    val chatMessageRepository: ChatMessageRepository,
) {
    fun getAll(): List<Movienight> = movienightRepository.findAll().toList()

    fun getById(id: UUID): Movienight? = movienightRepository.findById(id).orElse(null)

    fun save(movienight: Movienight): Movienight = movienightRepository.save(movienight)

    fun update(id: UUID, updated: Movienight): Movienight? {
        val existing = movienightRepository.findById(id).orElse(null) ?: return null
        existing.name = updated.name
        existing.date = updated.date
        existing.location = updated.location
        existing.information = updated.information
        existing.isPrivate = updated.isPrivate
        existing.peerTubeVideoId = updated.peerTubeVideoId
        return movienightRepository.save(existing)
    }

    // Vor dem Loeschen die abhaengigen Datensaetze entfernen (FK-Constraints).
    @Transactional
    fun delete(id: UUID) {
        joinRequestRepository.deleteAll(joinRequestRepository.findByMovienightId(id))
        chatMessageRepository.deleteAll(chatMessageRepository.findByMovienightIdOrderByCreatedAt(id))
        movienightRepository.deleteById(id)
    }
}
