package de.thk.gm.wd.movienight.watchparty.application

import org.springframework.context.event.EventListener
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Component
import org.springframework.web.socket.messaging.SessionDisconnectEvent

@Component
class WatchPartyDisconnectListener(
    private val watchPartyService: WatchPartyService,
    private val messagingTemplate: SimpMessagingTemplate,
) {
    @EventListener
    fun onDisconnect(event: SessionDisconnectEvent) {
        val result = watchPartyService.leave(event.sessionId) ?: return
        messagingTemplate.convertAndSend("/topic/watchparty/${result.first}/members", result.second)
    }
}
