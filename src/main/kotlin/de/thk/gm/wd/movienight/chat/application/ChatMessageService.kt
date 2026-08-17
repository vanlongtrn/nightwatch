package de.thk.gm.wd.movienight.chat.application

import de.thk.gm.wd.movienight.chat.domain.ChatMessage
import de.thk.gm.wd.movienight.chat.domain.ChatMessageRepository
import de.thk.gm.wd.movienight.movienight.domain.MovienightRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class ChatMessageService(
    private val chatMessageRepository: ChatMessageRepository,
    private val movienightRepository: MovienightRepository,
) {
    // Verlauf eines Filmabends (Chatraums)
    fun getByMovienight(movienightId: UUID): List<ChatMessage> {
        return chatMessageRepository.findByMovienightIdOrderByCreatedAt(movienightId)
    }

    // Speichert eine Nachricht persistent und verknuepft sie mit dem Filmabend
    fun saveMessage(movienightId: UUID, username: String, text: String): ChatMessage? {
        val movienight = movienightRepository.findById(movienightId).orElse(null) ?: return null
        val message = ChatMessage()
        message.movienight = movienight
        message.username = username
        message.text = text
        return chatMessageRepository.save(message)
    }
}
