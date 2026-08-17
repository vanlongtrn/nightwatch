package de.thk.gm.wd.movienight.movienight.domain

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface MovienightRepository : CrudRepository<Movienight, UUID> {
}