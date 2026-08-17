package de.thk.gm.wd.movienight.movie.domain

import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import java.util.UUID

@Entity
class Movie {
    @Id
    var id : UUID = UUID.randomUUID()
    var title : String = ""
    var tmdbId : Int = 0

    @ElementCollection(fetch = FetchType.EAGER) //Legt eigene Tabelle an
    var genres : MutableList<String> = mutableListOf()

    var thumbnailUrl: String = ""      // URL als String ist einfacher für JSON
    var information: String = ""

    override fun toString(): String {
        return "Movie(id= $id,\n" +
                "title= $title,\n" +
                "tmbdId= $tmdbId,\n" +
                "genres= $genres,\n" +
                "thumbnailUrl= $thumbnailUrl,\n" +
                "information= $information) \n"
    }
}
