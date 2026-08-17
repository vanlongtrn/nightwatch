package de.thk.gm.wd.movienight.movie.application

import org.springframework.http.MediaType
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping

@Controller
@RequestMapping(produces = [MediaType.TEXT_HTML_VALUE])
class MovieController(
    private val kinoCheckService: KinoCheckService,
    private val movieService: MovieService,
) {
    @GetMapping("/movies")
    fun listMovies(model: Model): String {
        model.addAttribute("movies", movieService.getAll())
        return "movies/showMovies"
    }

    @GetMapping("/movies/search")
    fun showSearch(): String {
        return "movies/searchMovie"
    }

    @PostMapping("/movies/search")
    fun searchAndSave(tmdbId: Int, model: Model): String {
        val movie = kinoCheckService.fetchByTmdbId(tmdbId)
        if (movie != null) {
            movieService.save(movie)
            model.addAttribute("movie", movie)
            return "movies/searchMovie"
        }
        model.addAttribute("error", "Film nicht gefunden")
        return "movies/searchMovie"
    }
}
