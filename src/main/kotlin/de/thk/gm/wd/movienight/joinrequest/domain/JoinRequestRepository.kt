package de.thk.gm.wd.movienight.joinrequest.domain

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JoinRequestRepository : JpaRepository<JoinRequest, UUID> {

    fun findByMovienightIdAndStatus(movienightId: UUID, status: RequestStatus): List<JoinRequest>

    fun findByUserIdAndMovienightId(userId: UUID, movienightId: UUID): JoinRequest?

    fun findByMovienightId(movienightId: UUID): List<JoinRequest>
}
