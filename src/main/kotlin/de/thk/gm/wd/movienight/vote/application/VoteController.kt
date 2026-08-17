package de.thk.gm.wd.movienight.vote.application

import de.thk.gm.wd.movienight.movie.application.MovieService
import de.thk.gm.wd.movienight.movienight.application.MovienightService
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.server.ResponseStatusException
import java.security.Principal
import java.util.UUID

@Controller
@RequestMapping(produces = [MediaType.TEXT_HTML_VALUE])
class VoteController(
    private val movienightService: MovienightService,
    private val voteService: VoteService,
    private val movieService: MovieService,
) {
    // Abstimmungsseite: Kandidaten mit aktuellem Stand + Formular zum Hinzufuegen
    @GetMapping("/movienights/{id}/vote")
    fun showVote(@PathVariable("id") id: UUID, model: Model, principal: Principal?): String {
        val movienight = movienightService.getById(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        model.addAttribute("movienight", movienight)
        model.addAttribute("tally", voteService.getTally(id))
        model.addAttribute("movies", movieService.getAll())
        model.addAttribute("username", principal?.name ?: "Gast")
        model.addAttribute("loggedIn", principal != null)
        return "vote/vote"
    }

    // Einen Film als Abstimmungs-Kandidat hinzufuegen
    @PostMapping("/movienights/{id}/movie-options")
    fun addOption(@PathVariable("id") id: UUID, movieId: UUID): String {
        voteService.addOption(id, movieId)
        return "redirect:/movienights/$id/vote"
    }
}
