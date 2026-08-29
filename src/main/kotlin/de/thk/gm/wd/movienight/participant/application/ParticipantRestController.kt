package de.thk.gm.wd.movienight.participant.application

import de.thk.gm.wd.movienight.participant.domain.Participant
import de.thk.gm.wd.movienight.participant.dtos.ParticipantDto
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

@RestController
@RequestMapping("api/v1/", produces = [MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE])
class ParticipantRestController(val participantService: ParticipantService) {

    private val dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    // -------- CRUD auf Participants --------

    // @Valid prüft die Eingaben -> bei Fehlern 400 über den ValidationExceptionHandler
    @PostMapping("/participants")
    @ResponseStatus(HttpStatus.CREATED)
    fun createParticipant(@Valid participantDto: ParticipantDto): Participant {
        val participant = Participant()
        participant.firstName = participantDto.firstName
        participant.lastName = participantDto.lastName
        participant.birthday = participantDto.birthday!!
        return participantService.save(participant)
    }

    @GetMapping("/participants")
    fun getParticipants(): Iterable<Participant> {
        return participantService.getAll()
    }

    @GetMapping("/participants/{id}")
    fun getParticipantById(@PathVariable("id") id: UUID): Participant {
        return participantService.getById(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND) //404
    }

    @PutMapping("/participants/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun updateParticipant(
        @PathVariable("id") id: UUID,
        firstName: String,
        lastName: String,
        birthday: String,
    ) {
        val updated = Participant()
        updated.firstName = firstName
        updated.lastName = lastName
        updated.birthday = LocalDate.parse(birthday, dateFormat)
        participantService.update(id, updated) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
    }

    @DeleteMapping("/participants/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteParticipant(@PathVariable("id") id: UUID) {
        if (participantService.getById(id) == null) throw ResponseStatusException(HttpStatus.NOT_FOUND)
        participantService.delete(id)
    }

    // -------- Participants movienight zuweisen --------

    @GetMapping("/movienights/{movienightId}/participants")
    fun getParticipantsForMovienight(
        @PathVariable("movienightId") movienightId: UUID,
    ): List<Participant> {
        return participantService.getAllByMovienight(movienightId)
    }

    @GetMapping("/movienights/{movienightId}/participants/{id}")
    fun getParticipantForMovienight(
        @PathVariable("movienightId") movienightId: UUID,
        @PathVariable("id") id: UUID,
    ): Participant {
        return participantService.getByMovienightAndId(movienightId, id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
    }

    @PostMapping("/movienights/{movienightId}/participants")
    @ResponseStatus(HttpStatus.CREATED)
    fun createParticipantForMovienight(
        @PathVariable("movienightId") movienightId: UUID,
        @Valid participantDto: ParticipantDto,
    ): Participant {
        val participant = Participant()
        participant.firstName = participantDto.firstName
        participant.lastName = participantDto.lastName
        participant.birthday = participantDto.birthday!!
        return participantService.saveForMovienight(movienightId, participant) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
    }

    // Existierenden Participant einer Movienight zuweisen
    @PutMapping("/movienights/{movienightId}/participants/{participantId}")
    @ResponseStatus(HttpStatus.OK)
    fun addParticipantToMovienight(
        @PathVariable("movienightId") movienightId: UUID,
        @PathVariable("participantId") participantId: UUID,
    ): Participant {
        return participantService.addToMovienight(movienightId, participantId) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
    }

    // Teilnehmer entfernen. Nur der Ersteller des Filmabends oder der Teilnehmer selbst darf das.
    @DeleteMapping("/movienights/{movienightId}/participants/{participantId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun removeParticipantFromMovienight(
        @PathVariable("movienightId") movienightId: UUID,
        @PathVariable("participantId") participantId: UUID,
        principal: Principal,
    ) {
        val participant = participantService.getByMovienightAndId(movienightId, participantId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        val isCreator = participant.movienight?.host?.username == principal.name
        val isSelf = participant.user?.username == principal.name
        if (!isCreator && !isSelf) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Keine Berechtigung zum Entfernen")
        }
        participantService.delete(participantId)
    }
}
