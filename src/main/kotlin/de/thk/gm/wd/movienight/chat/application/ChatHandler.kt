package de.thk.gm.wd.movienight.chat.application

import org.json.JSONObject
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketSession
import org.springframework.web.socket.handler.TextWebSocketHandler
import org.springframework.web.util.UriComponentsBuilder
import java.util.UUID

class ChatHandler(private val chatMessageService: ChatMessageService) : TextWebSocketHandler() {

    // Pro Filmabend (Raum-ID) eine Liste offener Verbindungen.
    // Dadurch bekommen nur Sessions DESSELBEN Raums eine Nachricht.
    private val sessionsByRoom: HashMap<String, ArrayList<WebSocketSession>> = HashMap()

    override fun afterConnectionEstablished(session: WebSocketSession) {
        val roomId = roomId(session) ?: return
        val sessions = sessionsByRoom.getOrPut(roomId) { ArrayList() }
        sessions.add(session)
    }

    override fun handleTextMessage(session: WebSocketSession, message: TextMessage) {
        val roomId = roomId(session) ?: return
        val json = JSONObject(message.payload)

        // 1. Nachricht persistent speichern (mit dem Filmabend verknuepft)
        chatMessageService.saveMessage(
            UUID.fromString(roomId),
            json.getString("username"),
            json.getString("text"),
        )

        // 2. Nachricht nur an die Teilnehmer DESSELBEN Raums senden
        sessionsByRoom[roomId]?.forEach { it.sendMessage(message) }
    }

    override fun afterConnectionClosed(session: WebSocketSession, status: CloseStatus) {
        val roomId = roomId(session) ?: return
        sessionsByRoom[roomId]?.remove(session)
    }

    // Liest die Raum-ID aus der WebSocket-URL (z.B. /rooms?id=<filmabend-id>)
    private fun roomId(session: WebSocketSession): String? {
        return UriComponentsBuilder.fromUri(session.uri!!).build().queryParams.getFirst("id")
    }
}
