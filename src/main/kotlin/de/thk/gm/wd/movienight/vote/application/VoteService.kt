package de.thk.gm.wd.movienight.vote.application

import de.thk.gm.wd.movienight.movie.domain.MovieRepository
import de.thk.gm.wd.movienight.movienight.domain.Movienight
import de.thk.gm.wd.movienight.movienight.domain.MovienightRepository
import de.thk.gm.wd.movienight.vote.domain.Vote
import de.thk.gm.wd.movienight.vote.domain.VoteRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

// Ergebniszeile fuer die Auswertung: ein Film mit seiner aktuellen Stimmenzahl
data class VoteCount(val movieId: UUID, val title: String, val votes: Long)

@Service
class VoteService(
    private val voteRepository: VoteRepository,
    private val movienightRepository: MovienightRepository,
    private val movieRepository: MovieRepository,
) {
    // Einen Film als Abstimmungs-Kandidat zum Filmabend hinzufuegen
    fun addOption(movienightId: UUID, movieId: UUID): Movienight? {
        val movienight = movienightRepository.findById(movienightId).orElse(null) ?: return null
        val movie = movieRepository.findById(movieId).orElse(null) ?: return null
        movienight.movieOptions.add(movie)
        return movienightRepository.save(movienight)
    }

    // Eine Stimme dauerhaft speichern (append-only)
    fun saveVote(movienightId: UUID, movieId: UUID, username: String): Vote? {
        val movienight = movienightRepository.findById(movienightId).orElse(null) ?: return null
        val movie = movieRepository.findById(movieId).orElse(null) ?: return null
        val vote = Vote()
        vote.movienight = movienight
        vote.movie = movie
        vote.username = username
        return voteRepository.save(vote)
    }

    // Aktuelle Auswertung: fuer jeden Kandidaten des Filmabends die Stimmenzahl
    @Transactional(readOnly = true)
    fun getTally(movienightId: UUID): List<VoteCount> {
        val movienight = movienightRepository.findById(movienightId).orElse(null) ?: return emptyList()
        return movienight.movieOptions.map { movie ->
            VoteCount(movie.id, movie.title, voteRepository.countByMovienightIdAndMovieId(movienightId, movie.id))
        }
    }
}
