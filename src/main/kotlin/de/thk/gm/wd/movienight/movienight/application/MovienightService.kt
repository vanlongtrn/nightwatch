package de.thk.gm.wd.movienight.movienight.application

import de.thk.gm.wd.movienight.movienight.domain.Movienight
import de.thk.gm.wd.movienight.movienight.domain.MovienightRepository
import de.thk.gm.wd.movienight.participant.domain.ParticipantRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class MovienightService(
    val movienightRepository: MovienightRepository,
    val participantRepository: ParticipantRepository,
) {
    fun getAll(): List<Movienight> {
        return movienightRepository.findAll().toList()
    }

    fun getById(id: UUID): Movienight? {
        return movienightRepository.findById(id).orElse(null)
    }

    fun save(movienight: Movienight): Movienight {
        return movienightRepository.save(movienight)
    }

    fun update(id: UUID, updated: Movienight): Movienight? {
        val existing = movienightRepository.findById(id).orElse(null) ?: return null
        existing.name = updated.name
        existing.date = updated.date
        existing.location = updated.location
        existing.information = updated.information
        return movienightRepository.save(existing)
    }

    fun delete(id: UUID) {
        val participants = participantRepository.findAllByMovienightId(id)
        participants.forEach { it.movienight = null }
        participantRepository.saveAll(participants)
        movienightRepository.deleteById(id)
    }
}
