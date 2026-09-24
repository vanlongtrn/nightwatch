package de.thk.gm.wd.movienight.watchparty.application

import de.thk.gm.wd.movienight.movienight.application.MovienightService
import org.springframework.messaging.handler.annotation.DestinationVariable
import org.springframework.messaging.handler.annotation.Header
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
    private val watchPartyService: WatchPartyService,
    private val messagingTemplate: SimpMessagingTemplate,
) {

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
    fun onJoin(@DestinationVariable id: UUID, principal: Principal, @Header("simpSessionId") sessionId: String) {
        val members = watchPartyService.join(sessionId, id, principal.name)
        messagingTemplate.convertAndSend("/topic/watchparty/$id/members", members)
    }

    @MessageMapping("/watchparty/{id}/leave")
    fun onLeave(@Header("simpSessionId") sessionId: String) {
        val result = watchPartyService.leave(sessionId) ?: return
        messagingTemplate.convertAndSend("/topic/watchparty/${result.first}/members", result.second)
    }

    @MessageMapping("/watchparty/{id}/kick")
    fun onKick(@DestinationVariable id: UUID, @Payload payload: KickPayload, principal: Principal) {
        val movienight = movienightService.getById(id) ?: return
        if (movienight.host?.username != principal.name) return
        messagingTemplate.convertAndSend("/topic/watchparty/$id/kicked", payload.username)
    }

    private fun broadcast(id: UUID, type: String, positionSeconds: Double?, principal: Principal) {
        val event = PlaybackEvent(type, positionSeconds, principal.name, Instant.now().toEpochMilli())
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

data class KickPayload(val username: String = "")

data class PlaybackEvent(
    val type: String,
    val positionSeconds: Double?,
    val username: String?,
    val timestamp: Long,
)
