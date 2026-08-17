package de.thk.gm.wd.movienight.vote.domain

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface VoteRepository : CrudRepository<Vote, UUID> {
    // Zaehlt alle Stimmen fuer einen Film in einem bestimmten Filmabend (fuer die Auswertung)
    fun countByMovienightIdAndMovieId(movienightId: UUID, movieId: UUID): Long
}
