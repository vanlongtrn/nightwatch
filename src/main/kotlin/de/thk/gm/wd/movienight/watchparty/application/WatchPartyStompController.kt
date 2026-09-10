package de.thk.gm.wd.movienight.watchparty.application

import de.thk.gm.wd.movienight.movienight.application.MovienightService
import org.slf4j.LoggerFactory
import org.springframework.messaging.handler.annotation.DestinationVariable
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Controller
import java.security.Principal
import java.time.Instant
import java.util.UUID

@Controller
class WatchPartyStompController(
    private val movienightService: MovienightService,
    private val messagingTemplate: SimpMessagingTemplate,
) {
    private val log = LoggerFactory.getLogger(WatchPartyStompController::class.java)

    @MessageMapping("/watchparty/{id}/play")
    fun onPlay(@DestinationVariable id: UUID, @Payload payload: PlaybackPayload, principal: Principal) {
        requireHost(id, principal)
        broadcast(id, "PLAY", payload.positionSeconds, principal)
    }

    @MessageMapping("/watchparty/{id}/pause")
    fun onPause(@DestinationVariable id: UUID, @Payload payload: PlaybackPayload, principal: Principal) {
        requireHost(id, principal)
        broadcast(id, "PAUSE", payload.positionSeconds, principal)
    }

    @MessageMapping("/watchparty/{id}/seek")
    fun onSeek(@DestinationVariable id: UUID, @Payload payload: PlaybackPayload, principal: Principal) {
        requireHost(id, principal)
        broadcast(id, "SEEK", payload.positionSeconds, principal)
    }

    @MessageMapping("/watchparty/{id}/join")
    fun onJoin(@DestinationVariable id: UUID, principal: Principal) =
        broadcast(id, "JOIN", null, principal)

    @MessageMapping("/watchparty/{id}/leave")
    fun onLeave(@DestinationVariable id: UUID, principal: Principal) =
        broadcast(id, "LEAVE", null, principal)

    private fun broadcast(id: UUID, type: String, positionSeconds: Double?, principal: Principal) {
        val event = PlaybackEvent(type, positionSeconds, principal.name, Instant.now().toEpochMilli())
        log.info("WatchParty broadcast: {} von {} an /topic/watchparty/{}", type, principal.name, id)
        messagingTemplate.convertAndSend("/topic/watchparty/$id", event)
    }

    private fun requireHost(id: UUID, principal: Principal) {
        val movienight = movienightService.getById(id) ?: throw IllegalArgumentException("Movienight nicht gefunden")
        if (movienight.host?.username != principal.name) {
            throw IllegalStateException("Nur der Host darf steuern")
        }
    }
}

data class PlaybackPayload(val positionSeconds: Double? = null)

data class PlaybackEvent(
    val type: String,
    val positionSeconds: Double?,
    val username: String?,
    val timestamp: Long,
)
