package de.thk.gm.wd.movienight.participant.application

import de.thk.gm.wd.movienight.config.ValidationErrors
import de.thk.gm.wd.movienight.participant.dtos.ParticipantDto
import de.thk.gm.wd.movienight.user.application.UserService
import jakarta.validation.Valid
import org.springframework.ui.Model
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Controller
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import org.springframework.web.server.ResponseStatusException
import java.security.Principal
import java.util.UUID

@Controller
@RequestMapping(produces = [MediaType.TEXT_HTML_VALUE])
class ParticipantController (
    private val participantRestController: ParticipantRestController,
    private val participantService: ParticipantService,
    private val userService: UserService,
    private val validationErrors: ValidationErrors,
) {

    @GetMapping("/movienights/{movienightId}/participants")
    fun showParticipants(@PathVariable movienightId: UUID, model: Model): String {
        val participants = participantRestController.getParticipantsForMovienight(movienightId)
        model.addAttribute("participants", participants)
        model.addAttribute("movienightId", movienightId)
        return "participants/showParticipants"
    }

    @GetMapping("/movienights/{movienightId}/participants/add")
    fun showAddParticipant(@PathVariable movienightId: UUID, model: Model): String {
        model.addAttribute("movienightId", movienightId)
        return "participants/addParticipants"
    }

    @PostMapping("/movienights/{movienightId}/participants/add")
    fun addParticipant(
        @PathVariable movienightId: UUID,
        @Valid participantDto: ParticipantDto,
        bindingResult: BindingResult,
        redirectAttributes: RedirectAttributes,
        principal: Principal,
    ): String {
        // Bei Eingabefehlern zurueck zum Formular, Fehler werden dort angezeigt
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errors", validationErrors.toMap(bindingResult))
            return "redirect:/movienights/$movienightId/participants/add"
        }
        val participant = participantRestController.createParticipantForMovienight(movienightId, participantDto)
        // Eingeloggten Nutzer als Teilnehmer hinterlegen
        participant.user = userService.getByUsername(principal.name)
        participantService.save(participant)
        return "redirect:/movienights/$movienightId/participants"
        //redirect auf URL und nicht Template
    }

    @PostMapping("/movienights/{movienightId}/participants/{participantId}/remove")
    fun removeParticipant(
        @PathVariable movienightId: UUID,
        @PathVariable participantId: UUID,
        principal: Principal,
    ): String {
        val participant = participantService.getByMovienightAndId(movienightId, participantId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        // Nur der Ersteller des Filmabends oder der Teilnehmer selbst darf entfernen
        val isCreator = participant.movienight?.user?.username == principal.name
        val isSelf = participant.user?.username == principal.name
        if (!isCreator && !isSelf) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Keine Berechtigung zum Entfernen")
        }
        participantService.delete(participantId)
        return "redirect:/movienights/$movienightId/participants"
    }
}
