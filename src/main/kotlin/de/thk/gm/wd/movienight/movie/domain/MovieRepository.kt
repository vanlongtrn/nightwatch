package de.thk.gm.wd.movienight.movie.domain

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface MovieRepository : CrudRepository<Movie, UUID> {
}
