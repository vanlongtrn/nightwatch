package de.thk.gm.wd.movienight.participant.domain

import com.fasterxml.jackson.annotation.JsonIgnore
import de.thk.gm.wd.movienight.movienight.domain.Movienight
import de.thk.gm.wd.movienight.user.domain.User
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import java.time.LocalDate
import java.util.UUID

@Entity
class Participant {
    @Id
    var id : UUID = UUID.randomUUID()
    var lastName : String = ""
    var firstName : String = ""
    var birthday : LocalDate = LocalDate.now()

    @ManyToOne
    var movienight : Movienight? = null

    @ManyToOne
    @JsonIgnore
    //Nutzer, der sich als Teilnehmer eingetragen hat
    var user : User? = null
}
