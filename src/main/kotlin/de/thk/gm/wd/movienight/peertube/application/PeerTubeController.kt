package de.thk.gm.wd.movienight.peertube.application

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

/**
 * Proxy zur lokalen PeerTube-Instanz.
 * Bindet den `PeerTubeClient` aus Schritt 12 an, hier erstmal nur Skeleton mit 501.
 */
@RestController
@RequestMapping("/api/v1/peertube")
class PeerTubeController {

    @GetMapping("/videos")
    fun videos(): Any = throw ResponseStatusException(
        HttpStatus.NOT_IMPLEMENTED,
        "Wird in Schritt 12 mit PeerTubeClient verbunden"
    )

    @GetMapping("/videos/{id}")
    fun video(@PathVariable id: String): Any = throw ResponseStatusException(
        HttpStatus.NOT_IMPLEMENTED,
        "Wird in Schritt 12 mit PeerTubeClient verbunden"
    )
}
