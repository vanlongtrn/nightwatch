package de.thk.gm.wd.movienight.notification.domain

import com.fasterxml.jackson.annotation.JsonIgnore
import de.thk.gm.wd.movienight.movie.domain.Movie
import de.thk.gm.wd.movienight.user.domain.User
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import java.util.UUID

// Ein Nutzer moechte benachrichtigt werden, sobald DIESER Film gezeigt wird.
@Entity
class FilmSubscription {
    @Id
    val id: UUID = UUID.randomUUID()

    @ManyToOne
    @JsonIgnore
    var user: User? = null

    @ManyToOne
    var movie: Movie? = null
}
