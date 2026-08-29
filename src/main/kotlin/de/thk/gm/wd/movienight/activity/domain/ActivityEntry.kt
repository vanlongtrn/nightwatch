package de.thk.gm.wd.movienight.activity.domain

import de.thk.gm.wd.movienight.user.domain.User
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import java.time.LocalDateTime
import java.util.UUID

@Entity
class ActivityEntry {
    @Id
    var id: UUID = UUID.randomUUID()

    // Typ des Ereignisses, z.B. MOVIENIGHT_CREATED, PARTICIPANT_JOINED,
    // WATCHPARTY_STARTED, INVITATION_RECEIVED.
    var type: String = ""

    var message: String = ""

    var timestamp: LocalDateTime = LocalDateTime.now()

    // Wer hat das Ereignis ausgeloest
    @ManyToOne
    var user: User? = null
}
