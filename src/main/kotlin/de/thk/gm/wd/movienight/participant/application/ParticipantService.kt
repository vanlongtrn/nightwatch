package de.thk.gm.wd.movienight.participant.application

import de.thk.gm.wd.movienight.movienight.domain.MovienightRepository
import de.thk.gm.wd.movienight.participant.domain.Participant
import de.thk.gm.wd.movienight.participant.domain.ParticipantRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class ParticipantService(
    val participantRepository: ParticipantRepository,
    val movienightRepository: MovienightRepository,
) {
    fun getAll(): List<Participant> {
        return participantRepository.findAll().toList()
    }

    fun getById(id: UUID): Participant? {
        return participantRepository.findById(id).orElse(null)
    }

    fun save(participant: Participant): Participant {
        return participantRepository.save(participant)
    }

    fun update(id: UUID, updated: Participant): Participant? {
        val existing = participantRepository.findById(id).orElse(null) ?: return null
        existing.firstName = updated.firstName
        existing.lastName = updated.lastName
        existing.birthday = updated.birthday
        return participantRepository.save(existing)
    }

    fun delete(id: UUID) {
        participantRepository.deleteById(id)
    }

    // Nested operations: Participants per Movienight
    fun getAllByMovienight(movienightId: UUID): List<Participant> {
        return participantRepository.findAllByMovienightId(movienightId)
    }

    fun getByMovienightAndId(movienightId: UUID, id: UUID): Participant? {
        val participant = participantRepository.findById(id).orElse(null) ?: return null
        return if (participant.movienight?.id == movienightId) participant else null
    }

    fun saveForMovienight(movienightId: UUID, participant: Participant): Participant? {
        val movienight = movienightRepository.findById(movienightId).orElse(null) ?: return null
        participant.movienight = movienight
        return participantRepository.save(participant)
    }

    // Existierenden Participant einer Movienight zuweisen
    fun addToMovienight(movienightId: UUID, participantId: UUID): Participant? {
        val movienight = movienightRepository.findById(movienightId).orElse(null) ?: return null
        val participant = participantRepository.findById(participantId).orElse(null) ?: return null
        participant.movienight = movienight
        return participantRepository.save(participant)
    }

    // Participant aus einer Movienight entfernen (Zuweisung aufheben)
    fun removeFromMovienight(movienightId: UUID, participantId: UUID): Boolean {
        val participant = participantRepository.findById(participantId).orElse(null) ?: return false
        if (participant.movienight?.id != movienightId) return false
        participant.movienight = null
        participantRepository.save(participant)
        return true
    }
}
