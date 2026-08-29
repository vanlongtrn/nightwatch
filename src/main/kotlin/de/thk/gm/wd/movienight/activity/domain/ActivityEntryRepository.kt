package de.thk.gm.wd.movienight.activity.domain

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ActivityEntryRepository : JpaRepository<ActivityEntry, UUID> {

    fun findTop50ByOrderByTimestampDesc(): List<ActivityEntry>
}
