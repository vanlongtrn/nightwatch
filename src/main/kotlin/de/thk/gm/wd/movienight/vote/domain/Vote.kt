package de.thk.gm.wd.movienight.vote.domain

import com.fasterxml.jackson.annotation.JsonIgnore
import de.thk.gm.wd.movienight.movie.domain.Movie
import de.thk.gm.wd.movienight.movienight.domain.Movienight
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import java.time.LocalDateTime
import java.util.UUID

// Eine einzelne, dauerhaft gespeicherte Stimme.
// Append-only: jeder Klick auf "Abstimmen" erzeugt eine neue Zeile.
@Entity
class Vote {
    @Id
    val id: UUID = UUID.randomUUID()

    @ManyToOne
    @JsonIgnore
    var movienight: Movienight? = null

    @ManyToOne
    var movie: Movie? = null

    var username: String = ""
    var createdAt: LocalDateTime = LocalDateTime.now()
}
