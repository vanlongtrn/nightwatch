package de.thk.gm.wd.movienight.joinrequest.domain

import de.thk.gm.wd.movienight.movienight.domain.Movienight
import de.thk.gm.wd.movienight.user.domain.User
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import java.time.LocalDateTime
import java.util.UUID

@Entity
class JoinRequest {
    @Id
    var id: UUID = UUID.randomUUID()

    @ManyToOne
    var movienight: Movienight? = null

    // Wer moechte beitreten
    @ManyToOne
    var user: User? = null

    @Enumerated(EnumType.STRING)
    var status: RequestStatus = RequestStatus.PENDING

    var createdAt: LocalDateTime = LocalDateTime.now()
}
