package de.thk.gm.wd.movienight.joinrequest.application

import de.thk.gm.wd.movienight.joinrequest.domain.JoinRequest
import de.thk.gm.wd.movienight.joinrequest.domain.JoinRequestRepository
import de.thk.gm.wd.movienight.joinrequest.domain.RequestStatus
import de.thk.gm.wd.movienight.movienight.domain.Movienight
import de.thk.gm.wd.movienight.user.domain.User
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class JoinRequestService(private val repository: JoinRequestRepository) {

    fun request(movienight: Movienight, user: User): JoinRequest {
        val existing = repository.findByUserIdAndMovienightId(user.id, movienight.id)
        if (existing != null) {
            // Nach Ablehnung darf neu angefragt werden -> zurueck auf PENDING.
            if (existing.status == RequestStatus.REJECTED) {
                existing.status = RequestStatus.PENDING
                return repository.save(existing)
            }
            return existing
        }
        val jr = JoinRequest()
        jr.movienight = movienight
        jr.user = user
        return repository.save(jr)
    }

    fun findMine(userId: UUID, movienightId: UUID): JoinRequest? =
        repository.findByUserIdAndMovienightId(userId, movienightId)

    fun getById(id: UUID): JoinRequest? = repository.findById(id).orElse(null)

    fun pendingFor(movienightId: UUID): List<JoinRequest> =
        repository.findByMovienightIdAndStatus(movienightId, RequestStatus.PENDING)

    fun acceptedFor(movienightId: UUID): List<JoinRequest> =
        repository.findByMovienightIdAndStatus(movienightId, RequestStatus.ACCEPTED)

    fun updateStatus(request: JoinRequest, status: RequestStatus): JoinRequest {
        request.status = status
        return repository.save(request)
    }
}
