package de.thk.gm.wd.movienight.joinrequest.application

import de.thk.gm.wd.movienight.joinrequest.domain.JoinRequest
import de.thk.gm.wd.movienight.joinrequest.domain.RequestStatus
import de.thk.gm.wd.movienight.movienight.application.MovienightService
import de.thk.gm.wd.movienight.user.application.UserService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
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
    private val pushService: de.thk.gm.wd.movienight.push.PushService,
) {

    // User schickt Beitrittsanfrage fuer eine Movienight.
    @PostMapping("/movienights/{movienightId}/join-requests")
    @ResponseStatus(HttpStatus.CREATED)
    fun request(@PathVariable movienightId: UUID, principal: Principal): JoinRequest {
        val movienight = movienightService.getById(movienightId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        val user = userService.getByUsername(principal.name)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
        val jr = joinRequestService.request(movienight, user)
        movienight.host?.username?.let { pushService.notify(it, "${user.username} möchte \"${movienight.name}\" beitreten") }
        pushService.notify(user.username, "Anfrage für \"${movienight.name}\" gesendet")
        return jr
    }

    // Host sieht alle offenen (PENDING) Beitrittsanfragen fuer seine Movienight.
    @GetMapping("/movienights/{movienightId}/join-requests")
    fun list(@PathVariable movienightId: UUID, principal: Principal): List<JoinRequest> {
        val movienight = movienightService.getById(movienightId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        if (movienight.host?.username != principal.name && !userService.isAdmin(principal.name)) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Nur der Host darf offene Anfragen sehen")
        }
        return joinRequestService.pendingFor(movienightId)
    }

    // Eigener Anfrage-Status fuer diese Movienight (null, falls noch keine Anfrage).
    @GetMapping("/movienights/{movienightId}/join-requests/mine")
    fun mine(@PathVariable movienightId: UUID, principal: Principal): MyRequestStatus {
        val user = userService.getByUsername(principal.name)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
        val existing = joinRequestService.findMine(user.id, movienightId)
        return MyRequestStatus(existing?.status?.name)
    }

    data class MyRequestStatus(val status: String?)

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

    // Host entfernt einen Teilnehmer (setzt dessen Anfrage auf REJECTED -> nicht mehr Mitglied).
    @DeleteMapping("/movienights/{movienightId}/participants/{username}")
    fun removeParticipant(@PathVariable movienightId: UUID, @PathVariable username: String, principal: Principal) {
        val movienight = movienightService.getById(movienightId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        if (movienight.host?.username != principal.name && !userService.isAdmin(principal.name)) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Nur der Host darf Teilnehmer entfernen")
        }
        val user = userService.getByUsername(username) ?: return
        val request = joinRequestService.findMine(user.id, movienightId) ?: return
        joinRequestService.updateStatus(request, RequestStatus.REJECTED)
        pushService.notify(username, "Du wurdest aus \"${movienight.name}\" entfernt")
    }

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
        if (request.movienight?.host?.username != principal.name && !userService.isAdmin(principal.name)) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Nur der Host darf ueber Anfragen entscheiden")
        }
        val updated = joinRequestService.updateStatus(request, status)
        val movienightName = request.movienight?.name
        request.user?.username?.let { guest ->
            val text = if (status == RequestStatus.ACCEPTED)
                "Deine Anfrage für \"$movienightName\" wurde angenommen"
            else
                "Deine Anfrage für \"$movienightName\" wurde abgelehnt"
            pushService.notify(guest, text)
        }
        return updated
    }
}
