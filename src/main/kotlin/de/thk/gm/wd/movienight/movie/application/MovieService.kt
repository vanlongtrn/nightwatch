package de.thk.gm.wd.movienight.movie.application

import de.thk.gm.wd.movienight.movie.domain.Movie
import de.thk.gm.wd.movienight.movie.domain.MovieRepository
import de.thk.gm.wd.movienight.movienight.domain.Movienight
import de.thk.gm.wd.movienight.movienight.domain.MovienightRepository
import de.thk.gm.wd.movienight.notification.application.NotificationService
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class MovieService(
    val movieRepository: MovieRepository,
    val movienightRepository: MovienightRepository,
    val notificationService: NotificationService,
) {
    fun getAll(): List<Movie> {
        return movieRepository.findAll().toList()
    }

    fun getById(id: UUID): Movie? {
        return movieRepository.findById(id).orElse(null)
    }

    fun save(movie: Movie): Movie {
        return movieRepository.save(movie)
    }

    fun update(id: UUID, updated: Movie): Movie? {
        val existing = movieRepository.findById(id).orElse(null) ?: return null
        existing.title = updated.title
        existing.tmdbId = updated.tmdbId
        existing.genres = updated.genres
        existing.thumbnailUrl = updated.thumbnailUrl
        existing.information = updated.information
        return movieRepository.save(existing)
    }

    fun patch(id: UUID, title: String?, tmbdId: Int?, genres: MutableList<String>?, thumbnailUrl: String?, information: String?): Movie? {
        val existing = movieRepository.findById(id).orElse(null) ?: return null
        if (title != null) existing.title = title
        if (tmbdId != null) existing.tmdbId = tmbdId
        if (genres != null) existing.genres = genres
        if (thumbnailUrl != null) existing.thumbnailUrl = thumbnailUrl
        if (information != null) existing.information = information
        return movieRepository.save(existing)
    }

    fun delete(id: UUID) {
        movieRepository.deleteById(id)
    }

    // Film einer Movienight zuweisen
    fun addToMovienight(movienightId: UUID, movieId: UUID): Movienight? {
        val movienight = movienightRepository.findById(movienightId).orElse(null) ?: return null
        val movie = movieRepository.findById(movieId).orElse(null) ?: return null
        movienight.movie = movie
        val saved = movienightRepository.save(movienight)
        // Abonnenten dieses Films benachrichtigen (der Film wird jetzt gezeigt)
        notificationService.notifyFilmShown(movie, saved)
        return saved
    }

    // Film von einer Movienight entfernen
    fun removeFromMovienight(movienightId: UUID): Boolean {
        val movienight = movienightRepository.findById(movienightId).orElse(null) ?: return false
        movienight.movie = null
        movienightRepository.save(movienight)
        return true
    }
}
