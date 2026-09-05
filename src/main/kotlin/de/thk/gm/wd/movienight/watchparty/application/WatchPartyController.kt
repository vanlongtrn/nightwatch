package de.thk.gm.wd.movienight.watchparty.application

import de.thk.gm.wd.movienight.movienight.application.MovienightService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.security.Principal
import java.util.UUID

@RestController
@RequestMapping("/api/v1/movienights/{movienightId}/watchparty")
class WatchPartyController(
    private val watchPartyService: WatchPartyService,
    private val movienightService: MovienightService,
) {

    // Host startet den WatchParty-Raum. Nur der Host darf das.
    @PostMapping("/start")
    fun start(@PathVariable movienightId: UUID, principal: Principal): WatchPartyStatus {
        val movienight = movienightService.getById(movienightId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        if (movienight.host?.username != principal.name) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Nur der Host darf die WatchParty starten")
        }
        watchPartyService.start(movienightId)
        return WatchPartyStatus(movienightId, active = true)
    }

    // Status abfragen: laeuft der Raum gerade?
    @GetMapping("/status")
    fun status(@PathVariable movienightId: UUID): WatchPartyStatus {
        return WatchPartyStatus(movienightId, active = watchPartyService.isActive(movienightId))
    }
}

data class WatchPartyStatus(val movienightId: UUID, val active: Boolean)
