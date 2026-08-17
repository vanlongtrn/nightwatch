package de.thk.gm.wd.movienight.chat.domain

import com.fasterxml.jackson.annotation.JsonIgnore
import de.thk.gm.wd.movienight.movienight.domain.Movienight
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import java.time.LocalDateTime
import java.util.UUID

@Entity
class ChatMessage {
    @Id
    val id: UUID = UUID.randomUUID()

    var username: String = ""
    var text: String = ""
    var createdAt: LocalDateTime = LocalDateTime.now()

    // Jede Nachricht gehoert zu genau einem Filmabend (= Chatraum).
    // Dadurch werden Nachrichten verschiedener Filmabende getrennt gehalten.
    @ManyToOne
    @JsonIgnore
    var movienight: Movienight? = null
}
