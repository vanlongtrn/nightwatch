package de.thk.gm.wd.movienight.joinrequest.application

import de.thk.gm.wd.movienight.joinrequest.domain.JoinRequest
import de.thk.gm.wd.movienight.joinrequest.domain.RequestStatus
import de.thk.gm.wd.movienight.movienight.application.MovienightService
import de.thk.gm.wd.movienight.user.application.UserService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.security.Principal
import java.util.UUID

@RestController
@RequestMapping("/api/v1")
class JoinRequestController(
    private val joinRequestService: JoinRequestService,
    private val movienightService: MovienightService,
    private val userService: UserService,
) {

    // User schickt Beitrittsanfrage fuer eine Movienight.
    @PostMapping("/movienights/{movienightId}/join-requests")
    @ResponseStatus(HttpStatus.CREATED)
    fun request(@PathVariable movienightId: UUID, principal: Principal): JoinRequest {
        val movienight = movienightService.getById(movienightId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        val user = userService.getByUsername(principal.name)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
        return joinRequestService.request(movienight, user)
    }

    // Host sieht alle offenen (PENDING) Beitrittsanfragen fuer seine Movienight.
    @GetMapping("/movienights/{movienightId}/join-requests")
    fun list(@PathVariable movienightId: UUID, principal: Principal): List<JoinRequest> {
        val movienight = movienightService.getById(movienightId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        if (movienight.host?.username != principal.name) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Nur der Host darf offene Anfragen sehen")
        }
        return joinRequestService.pendingFor(movienightId)
    }

    // Alle Teilnehmer (Host + akzeptierte JoinRequests). Sichtbar fuer jeden Eingeloggten.
    @GetMapping("/movienights/{movienightId}/participants")
    fun participants(@PathVariable movienightId: UUID): List<Participant> {
        val movienight = movienightService.getById(movienightId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        val host = movienight.host?.username?.let { Participant(it, true) }
        val accepted = joinRequestService.acceptedFor(movienightId)
            .mapNotNull { it.user?.username?.let { name -> Participant(name, false) } }
        return listOfNotNull(host) + accepted
    }

    data class Participant(val username: String, val isHost: Boolean)

    // Host akzeptiert eine Anfrage.
    @PutMapping("/join-requests/{id}/accept")
    fun accept(@PathVariable id: UUID, principal: Principal): JoinRequest =
        transition(id, principal, RequestStatus.ACCEPTED)

    // Host lehnt eine Anfrage ab.
    @PutMapping("/join-requests/{id}/reject")
    fun reject(@PathVariable id: UUID, principal: Principal): JoinRequest =
        transition(id, principal, RequestStatus.REJECTED)

    private fun transition(id: UUID, principal: Principal, status: RequestStatus): JoinRequest {
        val request = joinRequestService.getById(id)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        if (request.movienight?.host?.username != principal.name) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Nur der Host darf ueber Anfragen entscheiden")
        }
        return joinRequestService.updateStatus(request, status)
    }
}
