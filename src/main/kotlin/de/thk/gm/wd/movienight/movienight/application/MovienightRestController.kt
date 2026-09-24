package de.thk.gm.wd.movienight.movienight.application

import de.thk.gm.wd.movienight.movienight.domain.Movienight
import de.thk.gm.wd.movienight.movienight.dtos.MovienightDto
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.security.Principal
import java.util.UUID


@RestController
@RequestMapping("/api/v1",produces = [MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE])
class MovienightRestController(
    val movienightService: MovienightService,
    val userService: de.thk.gm.wd.movienight.user.application.UserService,
    val pushService: de.thk.gm.wd.movienight.push.PushService,
) {

    // Movienight erstellen. Der Host wird aus dem JWT-Principal gelesen.
    @PostMapping("/movienights")
    @ResponseStatus(HttpStatus.CREATED)
    fun createMovienight(
        @Valid @RequestBody movienightDto: MovienightDto,
        principal: Principal,
    ): Movienight {
        val host = userService.getByUsername(principal.name)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
        val movienight = Movienight()
        movienight.name = movienightDto.name
        movienight.date = movienightDto.date!!
        movienight.location = movienightDto.location
        movienight.information = movienightDto.information
        movienight.isPrivate = movienightDto.isPrivate
        movienight.peerTubeVideoId = movienightDto.peerTubeVideoId
        movienight.host = host
        val saved = movienightService.save(movienight)
        pushService.notify(host.username, "Du hast den Filmabend \"${saved.name}\" erstellt")
        return saved
    }

    // Alle Movienights abrufen
    @GetMapping("/movienights")
    fun getMovienights(): Iterable<Movienight> {
        return movienightService.getAll()
    }

    // Movienight per ID abrufen
    @GetMapping("/movienights/{id}")
    fun getMovienightById(@PathVariable("id") id: UUID): Movienight {
        return movienightService.getById(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND) //404
    }

    // Movienight aktualisieren. @RequestBody -> nimmt JSON entgegen (per Ajax gesendet).
    @PutMapping("/movienights/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun updateMovienight(
        @PathVariable("id") id: UUID,
        @Valid @RequestBody movienightDto: MovienightDto,
        principal: Principal,
    ) {
        val existing = movienightService.getById(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        checkOwner(existing, principal)
        val updated = Movienight()
        updated.name = movienightDto.name
        updated.date = movienightDto.date!!
        updated.location = movienightDto.location
        updated.information = movienightDto.information
        updated.isPrivate = movienightDto.isPrivate
        updated.peerTubeVideoId = movienightDto.peerTubeVideoId
        movienightService.update(id, updated)
    }

    // Movienight löschen
    @DeleteMapping("/movienights/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteMovienight(@PathVariable("id") id: UUID, principal: Principal) {
        val existing = movienightService.getById(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        checkOwner(existing, principal)
        movienightService.delete(id)
    }

    // Nur der Ersteller ODER ein Admin darf bearbeiten/loeschen -> sonst 403
    private fun checkOwner(movienight: Movienight, principal: Principal) {
        if (movienight.host?.username != principal.name && !userService.isAdmin(principal.name)) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Nur der Ersteller oder ein Admin darf diesen Filmabend ändern")
        }
    }
}