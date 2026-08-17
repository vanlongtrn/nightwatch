package de.thk.gm.wd.movienight.movie.application

import de.thk.gm.wd.movienight.movie.domain.Movie
import de.thk.gm.wd.movienight.movienight.domain.Movienight
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@RestController
@RequestMapping("/api/v1",produces = [MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE])
class MovieRestController(val movieService: MovieService) {

    // Movie erstellen
    @PostMapping("/movies")
    @ResponseStatus(HttpStatus.CREATED)
    fun createMovie(
        title: String,
        tmbdId: Int?,
        genres: String,
        thumbnailUrl: String,
        information: String,
    ): Movie {
        val movie = Movie()
        movie.title = title
        movie.tmdbId = tmbdId ?: 0
        movie.genres = genres.split(", ").toMutableList()
        movie.thumbnailUrl = thumbnailUrl
        movie.information = information
        return movieService.save(movie)
    }

    // Alle Movies abrufen
    @GetMapping("/movies")
    fun getMovies(): Iterable<Movie> {
        return movieService.getAll()
    }

    // Movie per ID abrufen
    @GetMapping("/movies/{id}")
    fun getMovieById(@PathVariable("id") id: UUID): Movie {
        return movieService.getById(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND) //404
    }

    // Movie vollständig aktualisieren
    @PutMapping("/movies/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun updateMovie(
        @PathVariable("id") id: UUID,
        title: String,
        tmbdId: Int?,
        genres: String,
        thumbnailUrl: String,
        information: String,
    ) {
        val updated = Movie()
        updated.title = title
        updated.tmdbId = tmbdId ?: 0
        updated.genres = genres.split(", ").toMutableList()
        updated.thumbnailUrl = thumbnailUrl
        updated.information = information
        movieService.update(id, updated) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
    }

    // Movie teilweise aktualisieren
    @PatchMapping("/movies/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun patchMovie(
        @PathVariable("id") id: UUID,
        title: String?,
        tmbdId: Int?,
        genres: String?,
        thumbnailUrl: String?,
        information: String?,
    ) {
        movieService.patch(
            id,
            title,
            tmbdId,
            genres?.split(", ")?.toMutableList(),
            thumbnailUrl,
            information,
        ) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
    }

    // Movie löschen
    @DeleteMapping("/movies/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteMovie(@PathVariable("id") id: UUID) {
        if (movieService.getById(id) == null) throw ResponseStatusException(HttpStatus.NOT_FOUND)
        movieService.delete(id)
    }

    // Film einer Movienight zuweisen
    @PutMapping("/movienights/{movienightId}/movie/{movieId}")
    @ResponseStatus(HttpStatus.OK)
    fun assignMovieToMovienight(
        @PathVariable("movienightId") movienightId: UUID,
        @PathVariable("movieId") movieId: UUID,
    ): Movienight {
        return movieService.addToMovienight(movienightId, movieId) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
    }

    // Film von einer Movienight entfernen
    @DeleteMapping("/movienights/{movienightId}/movie")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun removeMovieFromMovienight(
        @PathVariable("movienightId") movienightId: UUID,
    ) {
        movieService.removeFromMovienight(movienightId)
    }
}
