package de.thk.gm.wd.movienight.chat.application

import de.thk.gm.wd.movienight.chat.domain.ChatMessage
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1/movienights/{id}/chat")
class ChatRestController(private val chatMessageService: ChatMessageService) {

    @GetMapping
    fun history(@PathVariable id: UUID): List<ChatMessage> = chatMessageService.getByMovienight(id)
}
