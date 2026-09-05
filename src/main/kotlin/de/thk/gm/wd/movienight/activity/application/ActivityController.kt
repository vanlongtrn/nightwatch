package de.thk.gm.wd.movienight.activity.application

import de.thk.gm.wd.movienight.activity.domain.ActivityEntry
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/activity")
class ActivityController(private val activityService: ActivityService) {

    // Live-Feed: die letzten 50 Ereignisse, neuestes zuerst.
    // Der Feed wird zusaetzlich per STOMP live nachgeschoben (Schritt 13);
    // dieser Endpoint liefert den Initial-Load.
    @GetMapping
    fun feed(): List<ActivityEntry> = activityService.latest()
}
