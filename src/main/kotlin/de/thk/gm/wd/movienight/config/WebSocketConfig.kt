package de.thk.gm.wd.movienight.config

import de.thk.gm.wd.movienight.chat.application.ChatHandler
import de.thk.gm.wd.movienight.chat.application.ChatMessageService
import de.thk.gm.wd.movienight.vote.application.VoteHandler
import de.thk.gm.wd.movienight.vote.application.VoteService
import org.springframework.context.annotation.Configuration
import org.springframework.web.socket.config.annotation.EnableWebSocket
import org.springframework.web.socket.config.annotation.WebSocketConfigurer
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry

@Configuration
@EnableWebSocket
class WebSocketConfig(
    private val chatMessageService: ChatMessageService,
    private val voteService: VoteService,
) : WebSocketConfigurer {
    override fun registerWebSocketHandlers(registry: WebSocketHandlerRegistry) {
        // Chat: pro Filmabend ein Raum (?id=...)
        registry.addHandler(ChatHandler(chatMessageService), "/rooms").setAllowedOrigins("*")
        // Voting: pro Filmabend ein Raum (?id=...)
        registry.addHandler(VoteHandler(voteService), "/vote").setAllowedOrigins("*")
    }
}
