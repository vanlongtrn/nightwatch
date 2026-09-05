package de.thk.gm.wd.movienight.activity.application

import de.thk.gm.wd.movienight.activity.domain.ActivityEntry
import de.thk.gm.wd.movienight.activity.domain.ActivityEntryRepository
import de.thk.gm.wd.movienight.user.domain.User
import org.springframework.stereotype.Service

@Service
class ActivityService(private val repository: ActivityEntryRepository) {

    fun record(type: String, message: String, user: User?): ActivityEntry {
        val entry = ActivityEntry()
        entry.type = type
        entry.message = message
        entry.user = user
        return repository.save(entry)
    }

    fun latest(): List<ActivityEntry> = repository.findTop50ByOrderByTimestampDesc()
}
