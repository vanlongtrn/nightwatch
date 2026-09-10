package de.thk.gm.wd.movienight.user.domain

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "app_user")
class User {
    @Id
    val id: UUID = UUID.randomUUID()

    // Benutzername muss eindeutig sein -> verhindert doppelte Nutzer
    // (z.B. wenn beide Instanzen beim Start gleichzeitig den Admin anlegen wollen)
    @Column(unique = true)
    var username: String = ""

    @JsonIgnore
    var password: String = ""

    var role: Role = Role.USER

    @JsonIgnore
    var email: String = ""
}
