package de.thk.gm.wd.movienight.movienight.domain

import com.fasterxml.jackson.annotation.JsonIgnore
import de.thk.gm.wd.movienight.movie.domain.Movie
import de.thk.gm.wd.movienight.user.domain.User
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToMany
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import java.time.LocalDateTime
import java.util.UUID

@Entity
class Movienight {
    @Id
    var id : UUID = UUID.randomUUID()
    var name : String = ""
    var date : LocalDateTime = LocalDateTime.now()
    var location : String = ""
    var information : String = ""

    @ManyToOne
    //Pro Movienight kann nur ein Film geschaut werden -> Termin ist mit Uhrzeit (Wireframe)
    var movie : Movie? = null

    // Mehrere Filme, ueber die abgestimmt werden kann (Kandidaten des Votings).
    // EAGER, damit der WebSocket-Handler (ausserhalb einer Web-Anfrage) darauf zugreifen kann.
    @ManyToMany(fetch = FetchType.EAGER)
    var movieOptions : MutableSet<Movie> = mutableSetOf()

    @ManyToOne
    @JsonIgnore
    //Ersteller des Filmabends
    var user : User? = null

    override fun toString(): String {
        return "Movienights(id = $id,\n" +
                "name = $name,\n" +
                "date = $date, \n" +
                "location = $location, \n" +
                "information = $information \n"
    }
}
