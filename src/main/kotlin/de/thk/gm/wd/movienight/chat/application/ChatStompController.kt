package de.thk.gm.wd.movienight.chat.application

import org.springframework.messaging.handler.annotation.DestinationVariable
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Controller
import java.security.Principal
import java.util.UUID

@Controller
class ChatStompController(
    private val chatMessageService: ChatMessageService,
    private val messagingTemplate: SimpMessagingTemplate,
) {
    @MessageMapping("/chat/{id}")
    fun onChat(@DestinationVariable id: UUID, @Payload payload: ChatPayload, principal: Principal) {
        if (payload.text.isBlank()) return
        val saved = chatMessageService.saveMessage(id, principal.name, payload.text.trim()) ?: return
        messagingTemplate.convertAndSend("/topic/chat/$id", saved)
    }
}

data class ChatPayload(val text: String = "")
