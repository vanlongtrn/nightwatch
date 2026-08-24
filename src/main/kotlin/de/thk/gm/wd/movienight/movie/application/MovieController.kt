package de.thk.gm.wd.movienight.movie.application

import org.springframework.http.MediaType
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping

@Controller
@RequestMapping(produces = [MediaType.TEXT_HTML_VALUE])
class MovieController(
    private val movieService: MovieService,
) {
    @GetMapping("/movies")
    fun listMovies(model: Model): String {
        model.addAttribute("movies", movieService.getAll())
        return "movies/showMovies"
    }
}
