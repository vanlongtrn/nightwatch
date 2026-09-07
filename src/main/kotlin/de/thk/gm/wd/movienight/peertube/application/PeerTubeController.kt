package de.thk.gm.wd.movienight.peertube.application

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/v1/peertube")
class PeerTubeController(private val peerTubeClient: PeerTubeClient) {

    @GetMapping("/videos")
    fun videos(): List<VideoSummary> = peerTubeClient.listVideos()

    @GetMapping("/videos/{idOrUuid}")
    fun video(@PathVariable idOrUuid: String): VideoSummary {
        return peerTubeClient.getVideo(idOrUuid)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Video nicht gefunden")
    }
}
