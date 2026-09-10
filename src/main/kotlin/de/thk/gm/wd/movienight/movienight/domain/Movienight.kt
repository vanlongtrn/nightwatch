package de.thk.gm.wd.movienight.movienight.domain

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import de.thk.gm.wd.movienight.movie.domain.Movie
import de.thk.gm.wd.movienight.user.domain.User
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.ManyToMany
import jakarta.persistence.ManyToOne
import java.time.LocalDateTime
import java.util.UUID

@Entity
class Movienight {
    @Id
    var id: UUID = UUID.randomUUID()
    var name: String = ""
    var date: LocalDateTime = LocalDateTime.now()
    var location: String = ""
    var information: String = ""

    // Sichtbarkeit: privat = nur eingeladene/genehmigte Teilnehmer sehen den Filmabend.
    // Beitritt erfolgt dann ueber einen JoinRequest, den der Host akzeptiert.
    var isPrivate: Boolean = false

    // Referenz auf ein Video auf der lokalen PeerTube-Instanz.
    // Fuer die WatchParty spielt das Frontend die HLS-URL dieses Videos ab.
    var peerTubeVideoId: String? = null

    @ManyToOne
    var movie: Movie? = null

    @ManyToMany(fetch = FetchType.EAGER)
    var movieOptions: MutableSet<Movie> = mutableSetOf()

    // Ersteller = Host des Filmabends. Steuert die WatchParty und
    // akzeptiert/lehnt JoinRequests ab.
    @ManyToOne
    @JsonIgnore
    var host: User? = null

    val hostUsername: String?
        @JsonProperty("hostUsername")
        get() = host?.username

    override fun toString(): String {
        return "Movienights(id = $id,\n" +
                "name = $name,\n" +
                "date = $date, \n" +
                "location = $location, \n" +
                "information = $information \n"
    }
}
