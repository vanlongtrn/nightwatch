package de.thk.gm.wd.movienight.participant.domain

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface ParticipantRepository : CrudRepository<Participant, UUID> {
    fun findAllByMovienightId(movienightId: UUID): List<Participant>
}
