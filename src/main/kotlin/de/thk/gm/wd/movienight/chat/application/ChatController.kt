package de.thk.gm.wd.movienight.chat.application

import de.thk.gm.wd.movienight.movienight.application.MovienightService
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.server.ResponseStatusException
import java.security.Principal
import java.util.UUID

@Controller
@RequestMapping(produces = [MediaType.TEXT_HTML_VALUE])
class ChatController(
    private val movienightService: MovienightService,
    private val chatMessageService: ChatMessageService,
) {
    // Chatraum eines Filmabends: zeigt den bisherigen Verlauf + oeffnet die WebSocket-Verbindung
    @GetMapping("/movienights/{id}/chat")
    fun showChat(@PathVariable("id") id: UUID, model: Model, principal: Principal?): String {
        val movienight = movienightService.getById(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        model.addAttribute("movienight", movienight)
        model.addAttribute("messages", chatMessageService.getByMovienight(id))
        // Benutzernamen vorbelegen, falls eingeloggt
        model.addAttribute("username", principal?.name ?: "")
        return "chat/chat"
    }
}
