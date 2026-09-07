package de.thk.gm.wd.movienight.watchparty.application

import de.thk.gm.wd.movienight.movienight.application.MovienightService
import org.springframework.messaging.handler.annotation.DestinationVariable
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.messaging.handler.annotation.SendTo
import org.springframework.messaging.simp.annotation.SendToUser
import org.springframework.stereotype.Controller
import java.security.Principal
import java.time.Instant
import java.util.UUID

@Controller
class WatchPartyStompController(private val movienightService: MovienightService) {

    @MessageMapping("/watchparty/{id}/play")
    @SendTo("/topic/watchparty/{id}")
    fun onPlay(
        @DestinationVariable id: UUID,
        @Payload payload: PlaybackPayload,
        principal: Principal?,
    ): PlaybackEvent {
        requireHost(id, principal)
        return PlaybackEvent("PLAY", payload.positionSeconds, principal?.name, Instant.now().toEpochMilli())
    }

    @MessageMapping("/watchparty/{id}/pause")
    @SendTo("/topic/watchparty/{id}")
    fun onPause(
        @DestinationVariable id: UUID,
        @Payload payload: PlaybackPayload,
        principal: Principal?,
    ): PlaybackEvent {
        requireHost(id, principal)
        return PlaybackEvent("PAUSE", payload.positionSeconds, principal?.name, Instant.now().toEpochMilli())
    }

    @MessageMapping("/watchparty/{id}/seek")
    @SendTo("/topic/watchparty/{id}")
    fun onSeek(
        @DestinationVariable id: UUID,
        @Payload payload: PlaybackPayload,
        principal: Principal?,
    ): PlaybackEvent {
        requireHost(id, principal)
        return PlaybackEvent("SEEK", payload.positionSeconds, principal?.name, Instant.now().toEpochMilli())
    }

    @MessageMapping("/watchparty/{id}/join")
    @SendTo("/topic/watchparty/{id}")
    fun onJoin(@DestinationVariable id: UUID, principal: Principal?): PlaybackEvent =
        PlaybackEvent("JOIN", null, principal?.name, Instant.now().toEpochMilli())

    @MessageMapping("/watchparty/{id}/leave")
    @SendTo("/topic/watchparty/{id}")
    fun onLeave(@DestinationVariable id: UUID, principal: Principal?): PlaybackEvent =
        PlaybackEvent("LEAVE", null, principal?.name, Instant.now().toEpochMilli())

    private fun requireHost(id: UUID, principal: Principal?) {
        val movienight = movienightService.getById(id) ?: throw IllegalArgumentException("Movienight nicht gefunden")
        if (movienight.host?.username != principal?.name) {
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
