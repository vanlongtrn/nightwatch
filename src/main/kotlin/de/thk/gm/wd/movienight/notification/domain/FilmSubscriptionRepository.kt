package de.thk.gm.wd.movienight.notification.domain

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface FilmSubscriptionRepository : CrudRepository<FilmSubscription, UUID> {
    // Alle Abonnenten eines bestimmten Films (fuer den Versand der Benachrichtigungen)
    fun findByMovieId(movieId: UUID): List<FilmSubscription>

    // Damit man denselben Film nicht doppelt abonniert
    fun existsByUserIdAndMovieId(userId: UUID, movieId: UUID): Boolean
}
