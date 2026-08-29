package de.thk.gm.wd.movienight.movienight.application

import de.thk.gm.wd.movienight.config.ValidationErrors
import de.thk.gm.wd.movienight.movie.application.MovieRestController
import de.thk.gm.wd.movienight.movienight.domain.Movienight
import de.thk.gm.wd.movienight.movienight.dtos.MovienightDto
import de.thk.gm.wd.movienight.user.application.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.ui.Model
import org.springframework.stereotype.Controller
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import java.security.Principal
import java.time.format.DateTimeFormatter
import java.util.UUID

@Controller
@RequestMapping(produces = [MediaType.TEXT_HTML_VALUE])
class MovienightController (
    private val movienightRestController: MovienightRestController,
    private val movieRestController: MovieRestController,
    private val movienightService: MovienightService,
    private val userService: UserService,
    private val validationErrors: ValidationErrors,
){
    @GetMapping("/")
    fun showMovienights(model: Model): String {
        val movienight = movienightRestController.getMovienights()
        model.addAttribute("movienights", movienight)
        return "movienights/showMovienights"
        //Gibt den Template-Pfad zurück -> Man bleibt auf der Seite
    }

    @GetMapping("/movienights/add")
    fun showAddMovienight(model: Model): String {
        model.addAttribute("movies", movieRestController.getMovies())
        return "movienights/addMovienight"
    }

    @PostMapping("/movienights/add")
    fun saveMovienights(
        @Valid movienightDto: MovienightDto,
        bindingResult: BindingResult,
        redirectAttributes: RedirectAttributes,
        principal: Principal,
    ): String {
        // Bei Eingabefehlern zurueck zum Formular, Fehler werden dort angezeigt
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errors", validationErrors.toMap(bindingResult))
            return "redirect:/movienights/add"
        }
        val movienight = movienightRestController.createMovienight(movienightDto)
        // Eingeloggten Nutzer als Ersteller setzen
        movienight.host = userService.getByUsername(principal.name)
        movienightService.save(movienight)
        if (movienightDto.movieId != null) {
            movieRestController.assignMovieToMovienight(movienight.id, movienightDto.movieId!!)
        }
        return "redirect:/"
    }

    @GetMapping("/movienights/{id}")
    fun showMovienightDetails(@PathVariable("id") id: UUID, model: Model): String {
        val movienight = movienightRestController.getMovienightById(id)
        model.addAttribute("movienight", movienight)
        return "movienights/showMovienightDetails"
    }

    @GetMapping("/movienights/{id}/edit")
    fun editMovienight(@PathVariable("id") id: UUID, model: Model, principal: Principal): String {
        val movienight = movienightRestController.getMovienightById(id)
        checkOwner(movienight, principal)
        model.addAttribute("movienight", movienight)
        model.addAttribute("formattedDate", movienight.date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")))
        model.addAttribute("movies", movieRestController.getMovies())
        return "movienights/editMovienight"
    }

    //Updaten über Post
    @PostMapping("/movienights/{id}/edit")
    fun updateMovienight(
        @PathVariable("id") id: UUID,
        @Valid movienightDto: MovienightDto,
        bindingResult: BindingResult,
        redirectAttributes: RedirectAttributes,
        principal: Principal,
    ): String {
        checkOwner(movienightRestController.getMovienightById(id), principal)
        // Bei Eingabefehlern zurueck zum Bearbeiten-Formular
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errors", validationErrors.toMap(bindingResult))
            return "redirect:/movienights/$id/edit"
        }
        movienightRestController.updateMovienight(id, movienightDto, principal)
        if (movienightDto.movieId != null) {
            movieRestController.assignMovieToMovienight(id, movienightDto.movieId!!)
        }
        return "redirect:/movienights/$id"
    }

    @PostMapping("/movienights/{id}")
    fun deleteMovienightById(@PathVariable("id") id: UUID, principal: Principal): String {
        checkOwner(movienightRestController.getMovienightById(id), principal)
        movienightRestController.deleteMovienight(id, principal)
        return "redirect:/"
    }

    // Nur der Ersteller darf bearbeiten/löschen -> sonst 403
    private fun checkOwner(movienight: Movienight, principal: Principal) {
        if (movienight.host?.username != principal.name) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Nur der Ersteller darf diesen Filmabend bearbeiten")
        }
    }
}
