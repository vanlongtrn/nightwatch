package de.thk.gm.wd.movienight.activity.application

import de.thk.gm.wd.movienight.activity.domain.ActivityEntry
import de.thk.gm.wd.movienight.activity.domain.ActivityEntryRepository
import de.thk.gm.wd.movienight.user.domain.User
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Service

@Service
class ActivityService(
    private val repository: ActivityEntryRepository,
    private val messagingTemplate: SimpMessagingTemplate,
) {

    fun record(type: String, message: String, user: User?): ActivityEntry {
        val entry = ActivityEntry()
        entry.type = type
        entry.message = message
        entry.user = user
        val saved = repository.save(entry)
        messagingTemplate.convertAndSend("/topic/activity", saved)
        return saved
    }

    fun latest(): List<ActivityEntry> = repository.findTop50ByOrderByTimestampDesc()
}
